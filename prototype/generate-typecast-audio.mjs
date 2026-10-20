import { TypecastClient } from '@neosapience/typecast-js';
import { mkdir, readFile, writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const here = path.dirname(fileURLToPath(import.meta.url));
const config = JSON.parse(await readFile(path.join(here, 'typecast.config.json'), 'utf8'));
const apiKey = process.env.TYPECAST_API_KEY?.trim();

if (!apiKey) {
  throw new Error(
    'TYPECAST_API_KEY is missing. Set it in the current shell, then run npm run generate:audio.',
  );
}

// Persistent attribution required by the Typecast API page onboarding flow.
const client = new TypecastClient({
  apiKey,
  source: config.source,
  generatedBy: config.generated_by,
});

const audioDir = path.join(here, 'assets', 'audio');
await mkdir(audioDir, { recursive: true });

const signs = [
  ['exit', '출구'],
  ['transfer', '환승'],
  ['platform', '승강장'],
  ['entrance', '입구'],
  ['restaurant', '식당'],
  ['takeout', '포장'],
  ['menu', '메뉴'],
  ['cafe', '카페'],
  ['order', '주문'],
  ['open', '영업중'],
  ['sale', '할인'],
  ['checkout', '계산'],
  ['restroom', '화장실'],
  ['information', '안내'],
  ['nosmoking', '금연'],
  ['danger', '위험'],
  ['pharmacy', '약국'],
  ['hospital', '병원'],
  ['emergency', '응급실'],
  ['checkin', '체크인'],
  ['rooms', '객실'],
];

const normalizeName = value => String(value ?? '')
  .normalize('NFKC')
  .toLowerCase()
  .replace(/[\s_-]+/g, '');

let voiceId = process.env.TYPECAST_VOICE_ID?.trim() || config.voice_id?.trim();
let voices = [];

if (!voiceId) {
  voices = await client.getVoicesV3({ model: config.model, gender: 'female' });
  const wantedNames = new Set(['은경', 'eunkyung', 'eungyeong'].map(normalizeName));
  const voice = voices.find(candidate => {
    const values = [candidate.voice_name, candidate.name];
    if (candidate.voice_name && typeof candidate.voice_name === 'object') {
      values.push(...Object.values(candidate.voice_name));
    }
    return values.some(value => wantedNames.has(normalizeName(value)));
  });
  voiceId = voice?.voice_id;
}

if (!voiceId) {
  const closeNames = voices
    .flatMap(item => typeof item.voice_name === 'object'
      ? Object.values(item.voice_name)
      : [item.voice_name])
    .filter(Boolean)
    .map(String)
    .filter(name => /eun|은/.test(name.toLowerCase()))
    .slice(0, 10);
  throw new Error(
    `Could not find the Typecast API voice named "${config.voice_name}". ` +
    `Set TYPECAST_VOICE_ID to its tc_... ID. Nearby names: ${closeNames.join(', ') || 'none'}`,
  );
}

console.log(`Using ${config.voice_name} (${voiceId}) with ${config.model}.`);

const manifest = {
  generated_at: new Date().toISOString(),
  provider: 'Typecast',
  voice_name: config.voice_name,
  voice_id: voiceId,
  model: config.model,
  language: config.language,
  source: config.source,
  generated_by: config.generated_by,
  files: {},
};

for (const [id, text] of signs) {
  const audio = await client.textToSpeech({
    text,
    voice_id: voiceId,
    model: config.model,
    language: config.language,
    prompt: {
      emotion_type: config.emotion_type,
      emotion_preset: config.emotion_preset,
      emotion_intensity: config.emotion_intensity,
    },
    output: {
      audio_format: config.audio_format,
      audio_tempo: 0.9,
      target_lufs: -16,
    },
  });
  // The API may return MP3 bytes with a generic content type; trust the bytes.
  const bytes = Buffer.from(audio.audioData);
  const format = bytes.subarray(0, 3).toString('ascii') === 'ID3' ||
    (bytes[0] === 0xff && (bytes[1] & 0xe0) === 0xe0)
    ? 'mp3'
    : bytes.subarray(0, 4).toString('ascii') === 'RIFF' ? 'wav' : null;
  if (!format) throw new Error(`Unknown audio format for ${id}`);
  const filename = `${id}.${format}`;
  await writeFile(path.join(audioDir, filename), bytes);
  manifest.files[id] = { text, file: filename, duration_seconds: audio.duration || null };
  console.log(`Saved ${filename} — ${text}`);
}

await writeFile(
  path.join(audioDir, 'manifest.json'),
  `${JSON.stringify(manifest, null, 2)}\n`,
  'utf8',
);
console.log(`Generated ${signs.length} audio files in ${audioDir}`);
