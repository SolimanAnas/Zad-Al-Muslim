const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const root = path.join(__dirname, '..');
const native = path.join(root, 'android/app/src/main');
const res = path.join(native, 'res');
const audio = fs.readFileSync(path.join(res, 'raw/azan.mp3'));
assert.deepEqual(audio, fs.readFileSync(path.join(root, 'www/assets/azan.mp3')),
  'native adhan must match the complete web recording');
assert.ok(audio.length > 4_000_000, 'expected the full-length bundled recording');

const manifest = fs.readFileSync(path.join(native, 'AndroidManifest.xml'), 'utf8');
for (const permission of ['RECORD_AUDIO', 'POST_NOTIFICATIONS', 'SCHEDULE_EXACT_ALARM']) {
  assert.match(manifest, new RegExp('android:name="android\\.permission\\.' + permission + '"'));
}
for (const [density, size] of Object.entries({mdpi:48, hdpi:72, xhdpi:96, xxhdpi:144, xxxhdpi:192})) {
  for (const icon of ['ic_launcher', 'ic_launcher_round', 'ic_launcher_foreground']) {
    const png = fs.readFileSync(path.join(res, 'mipmap-' + density, icon + '.png'));
    assert.equal(png.subarray(0, 8).toString('hex'), '89504e470d0a1a0a');
    const expected = icon.endsWith('_foreground') ? size * 2.25 : size;
    assert.equal(png.readUInt32BE(16), expected);
    assert.equal(png.readUInt32BE(20), expected);
  }
}
console.log('Full adhan, notification/microphone permissions and 15 launcher PNGs passed.');
