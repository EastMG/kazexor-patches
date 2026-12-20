import { appendFileSync } from 'node:fs';
import release, { getLogger, resolveConfig, resolveEnvCi } from '@semantic-release/core';
import { SupersededRelease, verifyReleaseHead } from './release-bundle.mjs';

export function requireReleaseJob(env) {
  if (env.GITHUB_ACTIONS !== 'true' || !['push', 'workflow_dispatch'].includes(env.GITHUB_EVENT_NAME)
      || !['refs/heads/main', 'refs/heads/dev'].includes(env.GITHUB_REF)
      || !env.GITHUB_REPOSITORY || !env.GITHUB_OUTPUT || !env.GITHUB_TOKEN) {
    throw new Error('Releases require the authorized main or dev workflow');
  }
}

export async function loadRelease(context, overrides = {}) {
  const logger = getLogger(context);
  const { options, plugins } = await resolveConfig({ ...context, logger }, overrides, { buildPlugins: true });
  return { context: { ...context, logger, options }, plugins };
}

// semantic-release wraps a Git dry-run timeout and a real denial in the same error.
// Keep only a boolean from the diagnostic. Never store or replay the remote URL.
export async function runRelease(load, checkHead, invoke = release) {
  const config = await load();
  const { logger } = config.context;
  let timedOut = false;
  const observed = Object.create(logger);
  Object.defineProperty(observed, 'error', { value(message, ...args) {
    if (typeof message === 'string' && message.includes('git push --dry-run ')
        && /Connection timed out after [0-9]+ milliseconds/i.test(message)) timedOut = true;
    return logger.error(message, ...args);
  } });
  try {
    return await invoke({ ...config, context: { ...config.context, logger: observed } });
  } catch (error) {
    if (!timedOut || error.code !== 'EGITNOPERMISSION') throw error;
    await checkHead();
    return invoke(await load());
  }
}

if (import.meta.main) {
  const { env, stdout, stderr } = process;
  requireReleaseJob(env);
  const cwd = process.cwd();
  const envCi = resolveEnvCi({ cwd, env });
  if (envCi.isPr || 'refs/heads/' + envCi.branch !== env.GITHUB_REF) {
    throw new Error('Release branch does not match the workflow ref');
  }
  await runRelease(
    () => loadRelease({ cwd, env, stdout, stderr, envCi }),
    () => verifyReleaseHead({ cwd, env, branch: { name: envCi.branch } }),
  ).catch(error => {
    if (!(error instanceof SupersededRelease)) throw error;
    stdout.write('::notice::' + error.message + '\n');
    appendFileSync(env.GITHUB_OUTPUT, 'superseded=true\n');
  });
}
