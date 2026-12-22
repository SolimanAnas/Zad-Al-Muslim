const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const root = path.join(__dirname, '../android/app/src/main');
const read = name => fs.readFileSync(path.join(root, name), 'utf8');
const { morning, night } = require('../www/assets/azkar.json');
const sleeping = require('../www/assets/sleeping-zikr.json');
const provider = name => read('java/com/solimananas/zad/Zad' + name + 'Widget.java');

for (const [group, lists] of [['DAILY', [morning, night]], ['BEDTIME', [sleeping]]]) {
  const entries = provider('Adhkar').split('Entry[] ' + group + ' = {')[1].split('};')[0];
  const matches = [...entries.matchAll(/new Entry\("([^"]+)", (\d+)\)/g)];
  assert.ok(matches.length >= 2);
  for (const [, text, target] of matches) {
    for (const list of lists) {
      assert.ok(list.some(row => row.arabic === text && Number(row.count) === Number(target)), text);
    }
  }
}

for (const name of ['Tasbih', 'Adhkar']) {
  const layout = read('res/layout/zad_' + name.toLowerCase() + '_widget.xml');
  for (const [, id] of provider(name).matchAll(/R\.id\.(\w+)/g)) {
    assert.ok(layout.includes('@+id/' + id + '"'), id);
  }
}
console.log('Widget controls and complete Arabic texts with repetition targets match the bundled lists.');
