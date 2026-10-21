const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const { hashSource, hashMedia, validateVisualTrace } = require('./baseline-contract');

const projectRoot = path.resolve(__dirname, '..');
const baselineRoot = path.join(projectRoot, 'docs', 'baseline');
const baseline = JSON.parse(fs.readFileSync(path.join(baselineRoot, 'phase-1.json'), 'utf8'));
const html = fs.readFileSync(path.join(__dirname, 'signswipe.html'), 'utf8');
const css = fs.readFileSync(path.join(__dirname, 'pastel-theme.css'), 'utf8');
const script = html.split('<script>')[1]?.split('</script>')[0];
assert(script, 'prototype inline script must exist');

function sourceArray(name, nextLine) {
  const expression = new RegExp(`const ${name} = (\\[[\\s\\S]*?\\]);\\r?\\n\\s*${nextLine}`);
  const match = script.match(expression);
  assert(match, `${name} source array must remain inspectable`);
  return JSON.parse(JSON.stringify(vm.runInNewContext(match[1])));
}

assert.equal(baseline.source.htmlSha256, hashSource(html), 'HTML changed: review and recapture the baseline');
assert.equal(baseline.source.cssSha256, hashSource(css), 'theme changed: review and recapture the baseline');
assert(html.includes('<span class="guide-key">←</span> Reveal the answer'), 'desktop guide must match the first left swipe');
assert(html.includes('<span class="guide-key">←</span> Swipe left again to practice'), 'desktop guide must explain the second left swipe');

const cardFields = ['id', 'ko', 'en', 'roman', 'context', 'cat', 'safety'];
const cards = sourceArray('cards', 'for \\(const card of cards\\)');
const normalizedCards = cards.map(card => Object.fromEntries(cardFields.filter(key => card[key] !== undefined).map(key => [key, card[key]])));
assert.deepEqual(normalizedCards, baseline.cards, 'card IDs, copy, category, and safety flags are frozen');
assert.equal(new Set(cards.map(card => card.id)).size, 22, 'card IDs must be unique');
assert.equal(cards.length, 22);
const streetPhotoIds = sourceArray('streetPhotoIds', 'for \\(const id of streetPhotoIds\\)');
assert.deepEqual(streetPhotoIds, cards.map(card => card.id), 'every card must use its own embedded-sign street photo');

const decks = sourceArray('decks', 'const deckById');
const normalizedDecks = decks.map(({ id, title, description, ids }) => ({ id, title, description, ids }));
assert.deepEqual(normalizedDecks, baseline.decks, 'deck titles, copy, membership, and order are frozen');
assert.equal(new Set(decks.map(deck => deck.id)).size, 8, 'deck IDs must be unique');
for (const deck of decks) {
  assert.equal(new Set(deck.ids).size, deck.ids.length, `${deck.id} repeats a card`);
  for (const id of deck.ids) assert(cards.some(card => card.id === id), `${deck.id} references unknown ${id}`);
}

const actionSource = script.match(/const onClick=e=>[\s\S]*?const back=/)?.[0];
assert(actionSource, 'action dispatcher must exist');
const actions = [...actionSource.matchAll(/case'([^']+)'/g)].map(match => match[1]).sort();
assert.deepEqual(actions, baseline.actions, 'HTML action inventory changed');
const screenSource = script.match(/const render=\(\)=>[\s\S]*?const tab=/)?.[0];
assert(screenSource, 'screen dispatcher must exist');
const screens = [...screenSource.matchAll(/case'([^']+)'/g)].map(match => match[1]).sort();
assert.deepEqual(screens, baseline.screens, 'HTML screen inventory changed');
const demoShortcuts = [...html.matchAll(/data-demo="([^"]+)"/g)].map(match => match[1]).sort();
assert.deepEqual(demoShortcuts, baseline.demoShortcuts, 'desktop QA shortcuts changed');

for (const id of cards.map(card => card.id)) {
  const image = fs.readFileSync(path.join(__dirname, 'assets', 'street-signs', `${id}.png`));
  assert.equal(image.subarray(0, 8).toString('hex'), '89504e470d0a1a0a', `${id} photo is not PNG`);
  assert(image.readUInt32BE(16) > 0 && image.readUInt32BE(20) > 0, `${id} photo dimensions are invalid`);
}
const typecastCode = fs.readFileSync(path.join(__dirname, 'assets', 'audio', 'typecast-catalog.js'), 'utf8');
const typecastContext = { window: {} };
vm.runInNewContext(typecastCode, typecastContext);
const typecastIds = [...typecastContext.window.SIGNSWIPE_TYPECAST.ids];
assert.equal(typecastIds.length, baseline.audio.typecastCount);
assert.deepEqual(cards.map(card => card.id).filter(id => !typecastIds.includes(id)), baseline.audio.typecastUnready);
for (const id of typecastIds) assert(fs.existsSync(path.join(__dirname, 'assets', 'audio', `${id}.mp3`)), `${id} Typecast audio missing`);
const geminiCode = fs.readFileSync(path.join(__dirname, 'assets', 'audio', 'gemini', 'catalog.js'), 'utf8');
const geminiContext = { window: {} };
vm.runInNewContext(geminiCode, geminiContext);
const ready = [...geminiContext.window.SIGNSWIPE_GEMINI.ids].sort();
assert.deepEqual(ready, baseline.audio.geminiReady, 'Gemini inventory changed');
const missing = typecastIds.filter(id => !ready.includes(id)).sort();
assert.deepEqual(missing, baseline.audio.geminiFallback, 'fallback inventory changed');
for (const id of ready) assert(fs.existsSync(path.join(__dirname, 'assets', 'audio', 'gemini', `${id}.wav`)), `${id} Gemini audio missing`);
const mediaPaths = [
  ...cards.map(card => `assets/street-signs/${card.id}.png`),
  ...typecastIds.map(id => `assets/audio/${id}.mp3`),
  ...ready.map(id => `assets/audio/gemini/${id}.wav`),
];
assert.equal(
  hashMedia(mediaPaths, relativePath => fs.readFileSync(path.join(__dirname, relativePath))),
  baseline.source.mediaSha256,
  'A bundled image or pronunciation file changed: review and recapture the baseline',
);

const trace = fs.readFileSync(path.join(baselineRoot, 'phase-1-traceability.md'), 'utf8');
for (const screen of screens) assert(trace.includes(`| ${screen} |`), `${screen} missing from traceability`);
for (const action of actions) assert(trace.includes(`\`${action}\``), `${action} missing from traceability`);
for (const id of ['OB-01','OB-02','H-01','E-01','D-01','L-01','L-02','X-01','R-01','M-01','C-01','S-01','A-01','A-02','F-01','P-01']) {
  assert(trace.includes(id), `${id} SRS screen missing from traceability`);
}
for (let number = 1; number <= 16; number++) {
  assert(trace.includes(`AC-${String(number).padStart(2, '0')}`), `AC-${number} missing from traceability`);
}

assert(baseline.captureStates.length >= 12, 'track all major visual states');
assert.equal(new Set(baseline.captureStates.map(state => state.id)).size, baseline.captureStates.length, 'capture IDs must be unique');
assert.equal(new Set(baseline.captureStates.map(state => state.testId)).size, baseline.captureStates.length, 'visual test IDs must be unique');
for (const state of baseline.captureStates) {
  assert.match(state.testId, /^V\d{2}$/, `${state.id} needs a visual test ID`);
}
assert.deepEqual(validateVisualTrace(baseline.captureStates, trace), [], 'visual test ID, capture ID and screen route must match');
assert(['captured', 'blocked'].includes(baseline.visualEvidence.status));
if (baseline.visualEvidence.status === 'captured') {
  for (const state of baseline.captureStates) {
    const image = fs.readFileSync(path.join(baselineRoot, 'screens', `${state.id}.png`));
    assert.equal(image.subarray(0, 8).toString('hex'), '89504e470d0a1a0a', `${state.id} is not PNG`);
    assert.equal(image.readUInt32BE(16), 390, `${state.id} must use 390px width`);
    assert.equal(image.readUInt32BE(20), 844, `${state.id} must use 844px height`);
  }
  const flow = fs.readFileSync(path.join(baselineRoot, 'phase-1-flow.webm'));
  assert(flow.length > 1024, 'baseline interaction recording must not be empty');
  assert.equal(flow.subarray(0, 4).toString('hex'), '1a45dfa3', 'interaction recording must be WebM');
} else {
  assert(baseline.visualEvidence.reason, 'blocked visual evidence requires a reason');
  console.warn(`Visual capture pending: ${baseline.visualEvidence.reason}`);
  if (process.argv.includes('--require-visual')) assert.fail('Phase 1 cannot be completed without visual captures and an interaction recording');
}

console.log(`Phase 1 source baseline verified: ${cards.length} cards, ${decks.length} decks, ${screens.length} screens, ${actions.length} actions; ${baseline.captureStates.length} visual states planned.`);
