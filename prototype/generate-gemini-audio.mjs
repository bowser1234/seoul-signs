import { readFile, writeFile, mkdir } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

async function main() {
const here = path.dirname(fileURLToPath(import.meta.url));
const config = JSON.parse(await readFile(path.join(here, 'gemini-tts.config.json'), 'utf8'));
const source = JSON.parse(await readFile(path.join(here, 'assets/audio/manifest.json'), 'utf8'));
const apiKey = (process.env.GEMINI_API_KEY || process.env.GOOGLE_API_KEY)?.trim();
if (!apiKey) throw new Error('Set GEMINI_API_KEY in your local environment before generating audio. Never put it in the HTML or config.');
const args = process.argv.slice(2);
const selected = args.filter(arg => !arg.startsWith('--'));
for (const id of selected) if (!Object.hasOwn(source.files, id)) throw new Error(`Unknown card: ${id}`);
const out = path.join(here, 'assets/audio/gemini');
await mkdir(out, { recursive: true });
let previous;
try { previous = JSON.parse(await readFile(path.join(out, 'manifest.json'), 'utf8')); }
catch (error) { if (error.code !== 'ENOENT') throw error; }
const sameConfig = previous?.model === config.model && previous?.voice_name === config.voice && previous?.style === config.style;
const manifest = { provider: 'Gemini', model: config.model, voice_name: config.voice, style: config.style, language: config.language, files: sameConfig ? previous.files : {} };
let lastRequestAt = 0;
const entries = Object.entries(source.files).filter(([id]) => !selected.length || selected.includes(id));
for (const [id, item] of entries) {
  const destination = path.join(out, `${id}.wav`);
  if (!args.includes('--force') && manifest.files[id]?.text === item.text) {
    try {
      const bytes = await readFile(destination);
      if (isWav(bytes)) { console.log(`Already downloaded: ${id}`); continue; }
    } catch (error) { if (error.code !== 'ENOENT') throw error; }
  }
  console.log(`Generating ${id}: ${item.text}`);
  const result = await requestAudio('https://generativelanguage.googleapis.com/v1beta/interactions', {
    method: 'POST',
    headers: { 'x-goog-api-key': apiKey, 'Content-Type': 'application/json' },
    body: JSON.stringify({
      model: config.model,
      input: [{ type: 'user_input', content: [{ type: 'text', text: item.text,
        ...(config.style ? { annotations: [{ type: 'speech_metadata', style: config.style }] } : {}) }] }],
      response_format: { type: 'audio', mime_type: 'audio/wav' },
      generation_config: { speech_config: [{ voice: config.voice }] },
      stream: false,
    }),
  });

  const audio = result.steps?.filter(step => step.type === 'model_output')
    .flatMap(step => step.content || []).filter(block => block.type === 'audio').at(-1);
  if (!audio?.data) throw new Error(`No audio returned for ${id}; no existing file was replaced.`);
  const bytes = Buffer.from(audio.data, 'base64');
  if (!isWav(bytes)) throw new Error(`Expected complete WAV audio for ${id}; no existing file was replaced.`);
  await writeFile(destination, bytes);
  manifest.files[id] = { text: item.text, file: `${id}.wav`, mime_type: 'audio/wav' };
  manifest.generated_at = new Date().toISOString();
  await writeFile(path.join(out, 'manifest.json'), JSON.stringify(manifest, null, 2) + '\n');
  await updateCatalog();
}
// The small static catalog also works when the HTML is opened directly without a server.
await updateCatalog();

async function updateCatalog() {
const readyIds = [];
for (const [id, item] of Object.entries(manifest.files)) {
  if (item.text !== source.files[id]?.text) continue;
  try { if (isWav(await readFile(path.join(out, `${id}.wav`)))) readyIds.push(id); }
  catch (error) { if (error.code !== 'ENOENT') throw error; }
}
await writeFile(path.join(out, 'catalog.js'), `window.SIGNSWIPE_GEMINI = ${JSON.stringify({ voice: config.voice, ids: readyIds })};\n`);
console.log(`Gemini audio ready: ${readyIds.length}/${Object.keys(source.files).length}. Reload SignSwipe to use the downloaded files.`);
}

function isWav(bytes) {
  return bytes.length > 44 && bytes.toString('ascii', 0, 4) === 'RIFF' && bytes.toString('ascii', 8, 12) === 'WAVE';
}

async function requestAudio(url, options) {
  const retries = 4;
  for (let attempt = 0; ; attempt++) {
    const spacing = Math.max(0, 15000 - (Date.now() - lastRequestAt));
    if (spacing) await wait(spacing);
    lastRequestAt = Date.now();
    const controller = new AbortController();
    const requestTimer = setTimeout(() => controller.abort(), 180000);
    let response, errorBody = {};
    try {
      response = await fetch(url, { ...options, signal: controller.signal });
      if (response.ok) return await response.json();
      try { errorBody = await response.json(); } catch {}
    } finally {
      clearTimeout(requestTimer);
    }
    const details = errorBody.error?.details || [];
    const dailyLimit = details.some(detail => (detail.violations || []).some(v => /perday|daily/i.test([v.quotaId, v.quotaMetric].join(' '))));
    const retryable = [429, 500, 502, 503, 504].includes(response.status) && !dailyLimit;
    if (!retryable || attempt >= retries) {
      throw new Error(`Gemini HTTP ${response.status}. ${dailyLimit ? 'Daily quota reached; check AI Studio quota or wait for reset.' : 'Retry attempts exhausted or request rejected; check AI Studio model access, billing and quota.'} Downloaded files are retained; rerun to resume.`);
    }
    const header = response.headers?.get('retry-after');
    const headerMs = header ? (/^\d+(\.\d+)?$/.test(header) ? Number(header) * 1000 : Date.parse(header) - Date.now()) : 0;
    const retryInfo = details.find(detail => detail['@type']?.endsWith('RetryInfo'));
    const infoMs = typeof retryInfo?.retryDelay === 'string' && /^\d+(\.\d+)?s$/.test(retryInfo.retryDelay) ? parseFloat(retryInfo.retryDelay) * 1000 : 0;
    const delay = Math.max(30000 * 2 ** attempt, Number.isFinite(headerMs) ? headerMs : 0, infoMs);
    if (delay > 86400000) throw new Error('Gemini requests a wait longer than 24 hours. Downloaded files are retained; rerun later after checking your quota.');
    console.log(`Gemini HTTP ${response.status}; waiting ${Math.ceil(delay / 1000)} seconds before retry ${attempt + 1}/${retries}.`);
    let remaining = delay;
    while (remaining > 0) {
      const chunk = Math.min(60000, remaining);
      await wait(chunk);
      remaining -= chunk;
      if (remaining > 0) console.log(`Waiting for Gemini quota: ${Math.ceil(remaining / 1000)} seconds remaining. Ctrl+C stops safely; rerun to resume.`);
    }
  }
}
function wait(ms) { return new Promise(resolve => setTimeout(resolve, ms)); }

}

main().catch(error => {
  console.error(`Audio generation stopped: ${error.message}`);
  process.exitCode = 1;
});
