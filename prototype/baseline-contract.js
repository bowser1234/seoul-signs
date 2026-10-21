const crypto = require('node:crypto');

// Pure baseline rules. The caller injects file reading so the contract can be
// tested without a browser, filesystem, or Android runtime.
function hashSource(text) {
  return crypto.createHash('sha256').update(text.replace(/\r\n?/g, '\n'), 'utf8').digest('hex');
}

function hashMedia(paths, readAsset) {
  const seen = new Set();
  const digest = crypto.createHash('sha256');
  for (const relativePath of paths) {
    if (seen.has(relativePath)) throw new Error(`Duplicate media path: ${relativePath}`);
    seen.add(relativePath);
    const bytes = readAsset(relativePath);
    if (!Buffer.isBuffer(bytes)) throw new Error(`Missing or invalid media: ${relativePath}`);
    digest.update(relativePath, 'utf8');
    digest.update('\0');
    digest.update(String(bytes.length), 'utf8');
    digest.update('\0');
    digest.update(bytes);
    digest.update('\0');
  }
  return digest.digest('hex');
}

function validateVisualTrace(states, markdown) {
  const screenSection = markdown.split('## 1. 화면 경로·기능 추적')[1]?.split('## 2.')[0] || '';
  const rows = screenSection.split(/\r?\n/)
    .filter(line => line.startsWith('| '))
    .map(line => line.split('|').slice(1, -1).map(cell => cell.trim()))
    .filter(cells => cells.length >= 6);
  const errors = [];
  for (const state of states) {
    const token = `\`${state.testId}\` ${state.id}`;
    const matches = rows.filter(cells => cells.at(-1).split(/,\s*/).includes(token));
    if (matches.length !== 1) {
      errors.push(`${state.testId} must map to ${state.id} in exactly one screen row`);
      continue;
    }
    if (!matches[0][1].split(/,\s*/).includes(state.route)) {
      errors.push(`${state.testId} / ${state.id} must map to route ${state.route}`);
    }
  }
  return errors;
}

module.exports = { hashSource, hashMedia, validateVisualTrace };
