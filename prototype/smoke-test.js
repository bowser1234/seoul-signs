const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const assert = require('node:assert/strict');

const html = fs.readFileSync(path.join(__dirname, 'signswipe.html'), 'utf8');
const script = html.split('<script>')[1]?.split('</script>')[0];
assert(script, 'inline script exists');
assert(html.includes('href="pastel-theme.css"'), 'pastel stylesheet is linked');
assert(fs.existsSync(path.join(__dirname, 'pastel-theme.css')), 'pastel stylesheet exists');
assert(html.includes('contain:paint'), 'mobile frame clips animated content');
assert(script.includes("card.closest('.phone')"), 'swipe uses the mobile frame boundary');
assert(script.includes('releasePointerCapture'), 'swipe releases capture at the device edge');
new vm.Script(script);
for (const name of ['metro', 'pharmacy', 'cafe', 'restaurant', 'public', 'hotel', 'shop', 'hospital']) {
  assert(fs.existsSync(path.join(__dirname, 'assets', `${name}.png`)), `${name} photo exists`);
}
assert(fs.existsSync(path.join(__dirname, 'assets', 'convenience-evening.png')), 'new convenience store photo exists');
const streetPhotoIds = ['exit','transfer','platform','entrance','restaurant','takeout','menu','cafe','order','open','sale','checkout','restroom','information','nosmoking','danger','pharmacy','hospital','emergency','checkin','rooms'];
for (const id of streetPhotoIds) {
  assert(fs.existsSync(path.join(__dirname, 'assets', 'street-signs', `${id}.png`)), `${id} street sign photo exists`);
  const audio = fs.readFileSync(path.join(__dirname, 'assets', 'audio', `${id}.mp3`));
  assert.equal(audio.subarray(0, 3).toString('ascii'), 'ID3', `${id} Typecast audio is MP3 data`);
}
const audioManifest = JSON.parse(fs.readFileSync(path.join(__dirname, 'assets', 'audio', 'manifest.json'), 'utf8'));
assert.equal(audioManifest.source, 'api-page');
assert.equal(audioManifest.generated_by, 'codex');
assert.equal(Object.keys(audioManifest.files).length, 21);
const geminiCatalogSource = fs.readFileSync(path.join(__dirname, 'assets', 'audio', 'gemini', 'catalog.js'), 'utf8');
const geminiContext = { window: {} };
vm.runInNewContext(geminiCatalogSource, geminiContext);
for (const id of geminiContext.window.SIGNSWIPE_GEMINI.ids) {
  const audio = fs.readFileSync(path.join(__dirname, 'assets', 'audio', 'gemini', `${id}.wav`));
  assert.equal(audio.subarray(0, 4).toString('ascii'), 'RIFF', `${id} Gemini audio is WAV data`);
}
assert(script.includes('stack-back-${i+1}'), 'next photo is stacked behind the current card');
assert(script.includes('learn-answer-sheet'), 'answer appears as a popup sheet');

const listeners = {};
const memory = new Map();
const app = {
  innerHTML: '',
  addEventListener(name, fn) { (listeners[name] ??= []).push(fn); },
  querySelector() { return null; },
};
const document = {
  getElementById(id) { return id === 'app' ? app : null; },
  addEventListener() {},
};
const localStorage = {
  getItem(key) { return memory.get(key) ?? null; },
  setItem(key, value) { memory.set(key, value); },
  removeItem(key) { memory.delete(key); },
};
const playedAudio = [];
class AudioStub {
  constructor(url) { this.url=url; this.events={}; playedAudio.push(this); }
  addEventListener(name, fn) { this.events[name]=fn; }
  play() { return Promise.resolve(); }
  pause() { this.paused=true; }
}
vm.runInNewContext(script, { Audio: AudioStub, document, localStorage, window: { SIGNSWIPE_GEMINI: { voice: 'Kore', ids: ['exit'] } }, setTimeout, clearTimeout, Date, console, location: { reload() {} } });

function action(name, dataset = {}) {
  const element = { dataset: { action: name, ...dataset }, classList: { contains() { return false; } } };
  let stopped = false;
  const event = { target: { closest(selector) { return selector === '[data-action]' || selector === `[data-action="${name}"]` ? element : null; } }, stopImmediatePropagation() { stopped = true; } };
  for (const listener of listeners.click) { if (!stopped) listener(event); }
}
function includes(text) { assert(app.innerHTML.includes(text), `Expected visible text: ${text}`); }

includes('Read the signs.');
action('skip-purpose');
includes('How it works');
action('start-first');
includes('What does this sign mean?');
includes('stack-back-1');
assert(!app.innerHTML.includes('Used for an exit'), 'answer stays hidden before a left choice');
action('answer', { answer: 'review' });
includes('Used for an exit');
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).progress.exit, undefined, 'showing answer does not advance yet');
action('bookmark', { card: 'exit' });
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).bookmarks[0], 'exit');
action('answer', { answer: 'review' });
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).progress.exit.lastAction, 'review');
action('undo');
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).progress.exit, undefined);
action('answer', { answer: 'review' });
action('exit-prompt');
includes('End this session?');
action('end-session');
includes('Session paused');
includes('Review 1 signs');
action('start-review');
includes('Review');
action('reveal');
action('exit-prompt');
action('end-session');
action('tab', { tab: 'my' });
includes('My cards');
includes('출구');
action('card-detail', { card: 'exit' });
assert(app.innerHTML.includes('data-action="report" data-card="exit"'), 'Report is reachable from the detail screen');
action('report', { card: 'exit' });
includes('Report an issue');
action('report-reason', { reason: 'translation' });
action('submit-report');
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).reports.length, 1);
action('back');
action('bookmark', { card: 'exit' });
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).bookmarks.length, 0);
action('undo');
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).bookmarks[0], 'exit');
action('tab', { tab: 'today' });
action('settings');
includes('Make it yours.');
includes('Typecast · 은경');
includes('Gemini Flash · Kore');
includes('1 / 21 signs ready');
action('speak', {card:'exit'});
assert.equal(playedAudio.at(-1).url,'assets/audio/exit.mp3');
action('voice-preview', {provider:'gemini'});
assert.equal(playedAudio.at(-1).url,'assets/audio/gemini/exit.wav');
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).voiceProvider,'typecast','preview does not change the preference');
action('voice-provider', {provider:'gemini'});
assert.equal(playedAudio.at(-1).paused,true,'switching provider stops previous audio');
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).voiceProvider,'gemini');
assert(app.innerHTML.includes('aria-checked="true" data-action="voice-provider" data-provider="gemini"'));
action('speak', {card:'exit'});
assert.equal(playedAudio.at(-1).url,'assets/audio/gemini/exit.wav');
action('speak', {card:'hospital'});
assert.equal(playedAudio.at(-1).url,'assets/audio/hospital.mp3','missing Gemini file falls back to Typecast');
assert(script.includes('playing Typecast instead.'), 'fallback is disclosed during playback');
action('voice-provider', {provider:'invalid'});
assert.equal(JSON.parse(memory.get('signswipe-prototype-v1')).voiceProvider,'gemini');
action('voice-provider', {provider:'typecast'});

action('signin');
includes('Keep every sign');
action('demo-social', { provider: 'Apple' });
includes('Apple demo account');
action('tab', { tab: 'explore' });
includes('Choose where you’ll use Korean.');
includes('금연');
includes('할인');
includes('병원');
action('card-detail', { card: 'hospital' });
includes('A place to see a doctor');
action('back');
includes('Choose where you’ll use Korean.');
action('deck', { deck: 'shops' });
includes('Recognize store and checkout signs.');
action('start-deck', { deck: 'shops' });
includes('What does this sign mean?');
console.log('Prototype smoke flow passed.');
