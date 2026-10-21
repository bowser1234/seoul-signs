const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const css = fs.readFileSync(path.join(__dirname, 'pastel-theme.css'), 'utf8');
const html = fs.readFileSync(path.join(__dirname, 'signswipe.html'), 'utf8');

const requiredTokens = {
  '--paper': '#FAF7EE',
  '--white': '#FFFDF8',
  '--ink': '#1E2026',
  '--blue': '#9B6BFF',
  '--coral': '#FF5E62',
  '--green': '#4EBA87',
  '--lemon': '#FEF9DE',
};
for (const [name, value] of Object.entries(requiredTokens)) {
  assert(css.includes(`${name}: ${value};`), `${name} must match the supplied light reference palette`);
}

for (const selector of [
  '.button.primary', '.button.danger', '.tabbar button.active',
  '.learn-screen .learn-head', '.learn-screen .card-stack > .swipe-card',
  '.learn-screen .learn-action.review span', '.learn-screen .learn-action.bookmark span',
  '.learn-screen .learn-action.known span', '.learn-screen .learn-answer-sheet',
  '.learn-screen:has(.learn-answer-sheet) .learn-middle',
]) {
  assert(css.includes(selector), `${selector} is missing its themed state`);
}

assert(html.includes('What does this sign mean?'), 'the question remains visible before the answer');
assert(html.includes('ui.revealed?'), 'the answer remains conditional on reveal state');
assert(!html.includes('Swipe or Tap to flip'), 'the UI must not advertise tap-to-reveal');
assert(html.includes('--photo-image:url('), 'each photo must expose its own image for the uncropped backdrop');
assert(css.includes('.learn-screen .card-stack > .swipe-card .photo-scene img') && css.includes('object-fit: contain;'), 'learning photos must fit without cropping sign text');
assert(css.includes('.detail-photo .photo-scene img'), 'detail photos must also protect sign text from cropping');
console.log('Light reference theme tokens and learning states verified.');
