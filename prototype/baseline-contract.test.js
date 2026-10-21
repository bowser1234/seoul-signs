const assert = require('node:assert/strict');
const { hashSource, hashMedia, validateVisualTrace } = require('./baseline-contract');

assert.equal(hashSource('first\nsecond\n'), hashSource('first\r\nsecond\r\n'), 'platform line endings must not change a source baseline');
assert.notEqual(hashSource('first\nsecond\n'), hashSource('first\nchanged\n'));

const assets = new Map([
  ['assets/street-signs/exit.png', Buffer.from('photo one')],
  ['assets/audio/exit.mp3', Buffer.from('voice one')],
]);
const readAsset = path => assets.get(path);
const paths = [...assets.keys()];
const original = hashMedia(paths, readAsset);
assert.match(original, /^[a-f0-9]{64}$/);
assert.equal(hashMedia(paths, readAsset), original, 'same files and order produce the same digest');
assert.notEqual(hashMedia([...paths].reverse(), readAsset), original, 'asset order is part of the contract');
assets.set('assets/audio/exit.mp3', Buffer.from('voice two'));
assert.notEqual(hashMedia(paths, readAsset), original, 'changed audio changes the digest');
assert.throws(() => hashMedia([...paths, 'missing.png'], readAsset), /missing.png/);

const states = [
  { id: 'learning-hidden', route: 'L-01', testId: 'V06' },
  { id: 'learning-answer', route: 'L-02', testId: 'V07' },
];
const validTrace = [
  '## 1. 화면 경로·기능 추적',
  '| HTML screen | SRS 화면 | 핵심 상태 | AC/규칙 | 구현 Phase | 검증 ID / capture ID |',
  '| --- | --- | --- | --- | ---: | --- |',
  '| learning | L-01, L-02 | Answer hidden then shown | AC-02 | 13 | `V06` learning-hidden, `V07` learning-answer |',
  '## 2. Other actions',
].join('\n');
assert.deepEqual(validateVisualTrace(states, validTrace), []);
assert.match(validateVisualTrace(states, validTrace.replace('`V06` learning-hidden', '`V06` learning-answer')).join(' '), /V06/);
assert.match(validateVisualTrace(states, validTrace.replace('L-01, L-02', 'L-02')).join(' '), /L-01/);
console.log('Phase 1 media digest and visual trace contract verified.');
