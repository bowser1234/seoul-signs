import { mkdtemp, mkdir, copyFile, writeFile, readFile, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { spawnSync } from 'node:child_process';
import assert from 'node:assert/strict';

// Run the real generator in an isolated fixture with a mocked API; no credentials or paid calls.
const dir = await mkdtemp(path.join(tmpdir(), 'signswipe-gemini-test-'));
try {
  await mkdir(path.join(dir, 'assets/audio'), { recursive: true });
  await copyFile(new URL('./generate-gemini-audio.mjs', import.meta.url), path.join(dir, 'generate.mjs'));
  await copyFile(new URL('./gemini-tts.config.json', import.meta.url), path.join(dir, 'gemini-tts.config.json'));
  await writeFile(path.join(dir, 'assets/audio/manifest.json'), JSON.stringify({ files: { exit: {text:'출구'}, hospital: {text:'병원'} } }));
  await writeFile(path.join(dir, 'mock.mjs'), `
import assert from 'node:assert/strict';
globalThis.setTimeout = (fn, ms) => { if(ms !== 180000) queueMicrotask(fn); return 0; };
let requests=0;
globalThis.fetch=async (url, options)=>{
  const body=JSON.parse(options.body);
  assert.equal(body.stream,false);
  assert.equal(body.response_format.mime_type,'audio/wav');
  assert.equal(body.generation_config.speech_config[0].voice,'Kore');
  assert.equal(options.headers['x-goog-api-key'],'test-only');
  requests++;
  if(process.env.MOCK_FAIL || (process.env.MOCK_RETRY && requests===1)) return {ok:false,status:429,headers:{get:()=>process.env.MOCK_LONG_WAIT?'360':null},json:async()=>({error:{details:[]}})};
  const bytes=Buffer.alloc(48);bytes.write('RIFF');bytes.write('WAVE',8);
  return {ok:true,json:async()=>({steps:[{type:'model_output',content:[{type:'audio',data:bytes.toString('base64')}]}]})};
};
`);
  const run = (args=[], extra={}) => spawnSync(process.execPath, ['--import', './mock.mjs', './generate.mjs', ...args], { cwd: dir, encoding:'utf8', env:{...process.env, GEMINI_API_KEY:'test-only', ...extra} });
  let result=run(['exit']);
  assert.equal(result.status,0,result.stderr);
  let catalog=await readFile(path.join(dir,'assets/audio/gemini/catalog.js'),'utf8');
  assert(catalog.includes('exit')&&!catalog.includes('hospital'));
  result=run(['exit'],{MOCK_FAIL:'1'});
  assert.equal(result.status,0,'matching downloaded audio skips API');
  result=run(['hospital'],{MOCK_FAIL:'1'});
  assert.notEqual(result.status,0,'API failures stop generation');
  assert(result.stderr.includes('Audio generation stopped:'),'errors are handled cleanly');
  assert(!result.stderr.includes('at requestAudio'),'handled errors omit stack trace');
  assert.equal(await readFile(path.join(dir,'assets/audio/gemini/catalog.js'),'utf8'),catalog,'failed generation preserves ready recordings');
  result=run([],{MOCK_RETRY:'1',MOCK_LONG_WAIT:'1'});
  assert(result.stdout.includes('360 seconds'),'server wait longer than five minutes is honored');
  assert(result.stdout.includes('seconds remaining'),'long waits show progress');
  assert(result.stdout.includes('retry 1/4'),'429 is retried before success');
  assert.equal(result.status,0,result.stderr);
  const manifest=JSON.parse(await readFile(path.join(dir,'assets/audio/gemini/manifest.json'),'utf8'));
  assert.equal(Object.keys(manifest.files).length,2);
  assert.equal(manifest.files.exit.text,'출구');
  assert(!(await readFile(path.join(dir,'assets/audio/gemini/manifest.json'),'utf8')).includes('test-only'));
  result=run(['unknown']);
  assert.notEqual(result.status,0,'unknown IDs fail before API');
  console.log('Gemini download, resume, failure and catalog tests passed.');
} finally {
  await rm(dir, {recursive:true,force:true});
}
