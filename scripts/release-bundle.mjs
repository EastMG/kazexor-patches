import { execFileSync } from 'node:child_process';
import { appendFileSync, existsSync, readFileSync, statSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

export class SupersededRelease extends Error {}

export function verifyReleaseHead({ cwd, env, branch }) {
  const ref = 'refs/heads/' + branch.name;
  if (env.GITHUB_REF !== ref || !/^[a-f0-9]{40}$/.test(env.GITHUB_SHA ?? '')) {
    throw new Error('Missing or mismatched release ref and SHA');
  }
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  if (git('rev-parse', 'HEAD') !== env.GITHUB_SHA) {
    throw new Error('The checkout differs from the tested commit');
  }
  const [remote, remoteRef] = git('ls-remote', '--exit-code', '--refs', 'origin', ref).split('\t');
  if (remoteRef !== ref || !/^[a-f0-9]{40}$/.test(remote)) {
    throw new Error('Invalid response from the release remote');
  }
  if (remote !== env.GITHUB_SHA) {
    throw new SupersededRelease(`Skipping ${env.GITHUB_SHA}. ${ref} now points to ${remote}.`);
  }
}

export function prepare(_, { cwd, env, nextRelease: { version }, branch }) {
  const propertiesPath = join(cwd, 'gradle.properties');
  const properties = readFileSync(propertiesPath, 'utf8');
  const versionLine = /^version[ \t]*=.*$/gm;
  if (properties.match(versionLine)?.length !== 1) {
    throw new Error('Expected a single version in gradle.properties');
  }
  writeFileSync(propertiesPath, properties.replace(versionLine, 'version = ' + version));
  const opts = { cwd, env, stdio: 'inherit' };
  execFileSync('./gradlew', ['generatePatchesList'], opts);
  const file = join(cwd, 'patches-list.json');
  const catalog = JSON.parse(readFileSync(file, 'utf8'));
  catalog.version = version;
  writeFileSync(file, JSON.stringify(catalog, null, 2) + '\n');
  execFileSync('python3', ['.github/scripts/generate_patches_readme.py', env.GITHUB_REPOSITORY, branch.name], opts);
  execFileSync('python3', ['scripts/check_docs.py'], opts);
  const bundle = statSync(join(cwd, 'patches/build/libs', 'patches-' + version + '.mpp'));
  if (!bundle.isFile() || !bundle.size) throw new Error('Missing or empty release bundle');
  // Check again after Gradle, immediately before the git plugin commits release files.
  verifyReleaseHead({ cwd, env, branch });
}

export function publish(_, { cwd, env }) {
  execFileSync('./gradlew', ['publish', '-q'], { cwd, env, stdio: 'inherit' });
}

// Keep the public download pointer on the previous version until GitHub has published the asset.
export function success(_, { cwd, env, nextRelease, branch }) {
  const { version, gitTag, notes } = nextRelease;
  if (gitTag !== 'v' + version || !/^\d+\.\d+\.\d+(?:-[\w.-]+)?$/.test(version)) {
    throw new Error('Incomplete bundle metadata');
  }
  // All publish plugins succeeded. A later metadata failure must not skip provenance.
  if (env.GITHUB_OUTPUT) {
    appendFileSync(env.GITHUB_OUTPUT,
      'new_release_published=true\nnew_release_git_tag=' + gitTag + '\nversion=' + version + '\n');
  }
  const manifest = {
    created_at: new Date().toISOString().slice(0, 19),
    description: notes.trim(),
    download_url: 'https://github.com/' + env.GITHUB_REPOSITORY + '/releases/download/' +
      gitTag + '/patches-' + version + '.mpp',
    signature_download_url: '',
    version,
  };
  const key = join(cwd, 'morphe-signing.pub');
  if (existsSync(key)) manifest.public_key = readFileSync(key, 'utf8').trim();
  writeFileSync(join(cwd, 'patches-bundle.json'), JSON.stringify(manifest, null, 2) + '\n');
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  git('add', '--', 'patches-bundle.json');
  if (git('diff', '--cached', '--name-only', '--', 'patches-bundle.json')) {
    git('commit', '-m', 'chore: Publish ' + gitTag + ' in patches-bundle.json [skip ci]', '--', 'patches-bundle.json');
    // Gradle may leave tracked build outputs dirty. Keep them out of the manifest commit.
    git('pull', '--rebase', '--autostash', 'origin', branch.name);
    git('push', 'origin', 'HEAD:refs/heads/' + branch.name);
  }
  if (branch.name === 'main') {
    // Preserve any new dev commits. A concurrent push must fail safely, never rewrite dev.
    const published = git('rev-parse', 'HEAD');
    git('fetch', 'origin', 'dev');
    const dev = git('rev-parse', 'FETCH_HEAD');
    // Merge committed trees only. Never switch a dirty release checkout to dev.
    const tree = git('merge-tree', '--write-tree', dev, published);
    const merged = git('commit-tree', tree, '-p', dev, '-p', published,
      '-m', 'chore: sync ' + gitTag + ' to dev [skip ci]');
    git('push', 'origin', merged + ':refs/heads/dev');
  }
}
