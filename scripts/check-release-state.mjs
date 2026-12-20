import { execFileSync } from 'node:child_process';
import { readFileSync } from 'node:fs';

export function checkPublishedState(state, manifest, stable, dev, resolveCommit) {
  for (const [release, entry, prerelease] of [
    [stable, state.latest_stable_release, false], [dev, state.latest_dev_release, true],
  ]) {
    const tag = release.tag_name;
    if (!/^v\d+\.\d+\.\d+(-dev\.\d+)?$/.test(tag) || release.draft
        || tag.includes('-dev.') !== prerelease || release.prerelease !== prerelease
        || entry.tag !== tag || entry.version !== tag || entry.published_utc !== release.published_at
        || entry.url !== release.html_url || !/^[0-9a-f]{40}$/.test(entry.commit_sha)
        || entry.commit_sha !== resolveCommit(tag)) {
      throw new Error('Published release metadata differs from ' + tag);
    }
    const name = 'patches-' + tag.slice(1) + '.mpp';
    const files = release.assets.filter(asset => asset.name === name);
    if (files.length !== 1 || entry.asset_name !== name || !Number.isSafeInteger(entry.asset_size_bytes)
        || entry.asset_size_bytes <= 0 || entry.asset_size_bytes !== files[0].size
        || !/^[a-f0-9]{64}$/.test(entry.asset_sha256) || files[0].digest !== 'sha256:' + entry.asset_sha256) {
      throw new Error('Published asset mismatch for ' + tag);
    }
  }
  const current = state.active_dev_cycle.status === 'PROMOTED' ? stable : dev;
  const name = 'patches-' + manifest.version + '.mpp';
  if ('v' + manifest.version !== current.tag_name ||
      manifest.download_url !== current.assets.find(asset => asset.name === name)?.browser_download_url) {
    throw new Error('Bundle pointer differs from the active release channel');
  }
}

if (import.meta.main) {
  const read = path => JSON.parse(readFileSync(path, 'utf8'));
  const repo = process.env.GITHUB_REPOSITORY;
  if (!repo) throw new Error('Missing repository');
  const api = path => JSON.parse(execFileSync('gh', ['api', 'repos/' + repo + '/' + path],
    { encoding: 'utf8', timeout: 30000, maxBuffer: 4194304 }));
  const state = read('engineering/RELEASE_STATE.json');
  checkPublishedState(state, read('patches-bundle.json'), api('releases/latest'),
    api('releases/tags/' + encodeURIComponent(state.latest_dev_release.tag)),
    tag => api('commits/' + tag).sha);
}
