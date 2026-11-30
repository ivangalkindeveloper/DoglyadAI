const assert = require('node:assert/strict');
const test = require('node:test');
const { environment } = require('./figma-fixture.cjs');

async function setup() {
  const e = environment();
  e.manifest.images = [
    { id: 'atlas-scan--01', kind: 'render', module: 'Scan', state: '01 ScanInitialState EditableForm' },
    { id: 'form--012-Scan-completed', kind: 'functional', module: 'Scan', state: 'Completed' },
  ].map(image => ({ ...image, width: 390, height: 844 }));
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.manifest });
  for (const image of e.manifest.images) await e.figma.ui.onmessage({ type: 'image', id: image.id, bytes: [1] });
  await e.figma.ui.onmessage({ type: 'commit' });
  assert.equal(e.messages.at(-1).type, 'done');
  e.owner = e.page.children[0];
  e.cards = e.owner.children.map(section => section.children[1].children[1].children[0]);
  e.ios = e.cards.map(card => card.children[0]);
  e.manualNote = e.figma.createText();
  e.manualNote.characters = 'Keep this note';
  e.page.appendChild(e.manualNote);
  e.android = { ...e.manifest, scope: 'android', environment: { deviceProfile: 'pixel_7' }, runId: 'android-1', images: [
    { id: 'android-preview', kind: 'render', module: 'Scan', state: '11 ScanInitialState EditableForm',
      iosAnchor: { kind: 'render', module: 'Scan', state: 'ScanInitialState EditableForm' } },
    { id: 'android-functional', kind: 'functional', module: 'Scan', state: 'Completed',
      iosAnchor: { kind: 'functional', module: 'Scan', state: '012-Scan-completed' } },
  ].map(image => ({ ...image, platform: 'android', width: 1080, height: 2400 })) };
  return e;
}

async function transfer(e) {
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
  assert.equal(e.messages.at(-1).type, 'ready');
  for (const image of e.android.images) await e.figma.ui.onmessage({ type: 'image', id: image.id, bytes: [2] });
  await e.figma.ui.onmessage({ type: 'commit' });
}

test('Android pairs preserve iOS nodes and notes, with 20px spacing and native aspect ratio', async () => {
  const e = await setup();
  const iosFills = e.ios.map(node => JSON.stringify(node.fills));
  await transfer(e);
  const receipt = e.messages.at(-1);
  assert.equal(receipt.type, 'done');
  assert.equal(receipt.preservedIOS, true);
  assert.equal(receipt.scope, 'android');
  assert.equal(receipt.screenShape, 'pixel7');
  assert.equal(receipt.placementMeasurement, 'figma-node-bounds');
  assert.equal(receipt.collectionBounds.x, -60000);
  assert.equal(receipt.collectionBounds.y, -120000);
  assert.equal(receipt.collectionBounds.height, e.owner.height);
  assert.ok(receipt.collectionBounds.y + receipt.collectionBounds.height < 125000);
  for (const pair of receipt.pairs) assert.equal(pair.androidTop - pair.iosBottom, 20);
  assert.equal(receipt.pairs.length, 2);
  assert.equal(e.owner.removed, false);
  assert.equal(e.manualNote.removed, false);
  const note = e.owner.children.find(node => node.getPluginData('doglyadAndroidCoverage') === '1');
  assert.equal(note, undefined);
  for (const [i, card] of e.cards.entries()) {
    assert.equal(card.children[0], e.ios[i]);
    assert.equal(JSON.stringify(e.ios[i].fills), iosFills[i]);
    assert.equal(card.itemSpacing, 20);
    assert.equal(card.children.length, 2);
    const android = card.children[1];
    assert.equal(android.type, 'VECTOR');
    assert.match(android.vectorPaths[0].data, /^M /);
    assert.notEqual(android.vectorPaths[0].data, e.ios[i].vectorPaths[0].data);
    const firstX = Number(android.vectorPaths[0].data.split(' ')[1]);
    assert.ok(firstX > 15 && firstX < 20, 'Pixel 7 outer corner must scale with the screen width');
    assert.equal(android.width, e.ios[i].width);
    assert.equal(android.height, 2400 * android.width / 1080);
    assert.equal(android.getPluginData('doglyadPlatform'), 'android');
    assert.equal(android.getPluginData('doglyadScreenShape'), 'pixel7');
    assert.equal(receipt.pairs[i].iosNodeId, e.ios[i].id);
    assert.equal(receipt.pairs[i].androidNodeId, android.id);
  }
});

test('repeated Android import replaces only the previous Android image', async () => {
  const e = await setup();
  await transfer(e);
  const previous = e.cards.map(card => card.children[1]);
  e.android.runId = 'android-2';
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'done');
  assert.ok(previous.every(node => node.removed));
  assert.ok(e.cards.every((card, i) => card.children.length === 2 && card.children[0] === e.ios[i]));
  assert.equal(e.owner.children.filter(node => node.getPluginData('doglyadAndroidCoverage') === '1').length, 0);
});

test('incomplete Android transfer preserves both existing platforms', async () => {
  const e = await setup();
  await transfer(e);
  const previous = e.cards.map(card => [...card.children]);
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
  await e.figma.ui.onmessage({ type: 'image', id: 'android-preview', bytes: [2] });
  await e.figma.ui.onmessage({ type: 'commit' });
  assert.equal(e.messages.at(-1).type, 'error');
  e.cards.forEach((card, i) => assert.deepEqual(card.children, previous[i]));
});

test('missing or duplicate semantic anchors fail before changing existing nodes', async () => {
  for (const mode of ['missing', 'duplicate', 'wrong-platform', 'wrong-profile', 'wrong-size']) {
    const e = await setup();
    if (mode === 'wrong-profile') e.android.environment.deviceProfile = 'unknown';
    if (mode === 'wrong-size') e.android.images[1].height = 2424;
    if (mode === 'missing') e.android.images[1].iosAnchor.state = 'Unknown';
    if (mode === 'duplicate') e.android.images[1] = { ...e.android.images[0], id: 'duplicate' };
    if (mode === 'wrong-platform') e.android.images[1].platform = 'ios';
    await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
    assert.equal(e.messages.at(-1).type, 'error');
    assert.ok(e.cards.every((card, i) => card.children.length === 1 && card.children[0] === e.ios[i]));
    assert.equal(e.manualNote.removed, false);
  }
});

test('a changed iOS destination aborts before attaching any Android capture', async () => {
  const e = await setup();
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
  for (const image of e.android.images) await e.figma.ui.onmessage({ type: 'image', id: image.id, bytes: [2] });
  e.ios[1].remove();
  await e.figma.ui.onmessage({ type: 'commit' });
  assert.equal(e.messages.at(-1).type, 'error');
  assert.equal(e.cards[0].children.length, 1);
  assert.equal(e.cards[0].children[0], e.ios[0]);
});

test('E2E import pairs only registered functional checkpoints and keeps technical coverage in reports', async () => {
  const e = await setup();
  await transfer(e);
  const previews = [...e.cards[0].children];
  const native = e.cards[1].children[1];
  const ios = e.cards[1].children[0];
  e.android.scope = 'android-e2e';
  e.android.runId = 'shared-live';
  e.android.iosRunId = e.manifest.runId;
  e.android.iosCollectionId = e.owner.id;
  e.android.images = [e.android.images[1]];
  e.android.images[0].iosAnchor.caseId = 'form';
  e.android.expectedScreenshots = 1;
  await transfer(e);
  assert.equal(e.messages.at(-1).scope, 'android-e2e');
  assert.deepEqual(e.cards[0].children, previews);
  assert.equal(e.cards[1].children[0], ios);
  assert.equal(e.cards[1].children[1].getPluginData('doglyadAndroidScope'), 'android-e2e');
  assert.equal(e.cards[1].itemSpacing, 20);
  assert.ok(native.removed);
  assert.equal(e.owner.children.filter(node => node.getPluginData('doglyadAndroidCoverage') === '1').length, 0);
  assert.equal(e.owner.children.find(node => node.getPluginData('doglyadAndroidE2ECoverage') === '1'), undefined);
});

test('unknown imports and E2E frames with missing case or wrong type preserve every existing node', async () => {
  for (const kind of ['unrecognized', 'missing-case', 'render']) {
    const e = await setup();
    e.android.scope = kind === 'unrecognized' ? 'unknown' : 'android-e2e';
    e.android.images = [e.android.images[kind === 'render' ? 0 : 1]];
    if (kind === 'render') e.android.images[0].iosAnchor.caseId = 'atlas-scan';
    e.android.expectedScreenshots = 1;
    await e.figma.ui.onmessage({type: 'begin', manifest: e.android});
    assert.equal(e.messages.at(-1).type, 'error');
    assert.ok(e.cards.every((card, i) => card.children.length === 1 && card.children[0] === e.ios[i]));
    assert.equal(e.manualNote.removed, false);
  }
});

test('shared captures reject a different iOS collection or run before changing the page', async () => {
  for (const field of ['iosCollectionId', 'iosRunId']) {
    const e = await setup();
    e.android.scope = 'android-e2e';
    e.android.iosRunId = e.manifest.runId;
    e.android.iosCollectionId = e.owner.id;
    e.android[field] = 'other';
    e.android.images = [e.android.images[1]];
    e.android.images[0].iosAnchor.caseId = 'form';
    e.android.expectedScreenshots = 1;
    await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
    assert.equal(e.messages.at(-1).type, 'error');
    assert.deepEqual(e.cards[1].children, [e.ios[1]]);
  }
});


test('an incorrect measured distance preserves every previous pair', async () => {
  const e = await setup();
  await transfer(e);
  const previous = e.cards.map(card => card.children[1]);
  const create = e.figma.createVector;
  let count = 0;
  e.figma.createVector = () => {
    const candidate = create();
    if (++count === 2) Object.defineProperty(candidate, 'y', { get() { return 12; } });
    return candidate;
  };
  e.android.runId = 'invalid-measured-layout';
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'error');
  assert.match(e.messages.at(-1).message, /measured gap/);
  for (const [i, card] of e.cards.entries()) {
    assert.deepEqual(card.children, [e.ios[i], previous[i]]);
    assert.equal(previous[i].removed, false);
  }
});

function addPreviewVariant(e) {
  e.android.images.push({ ...e.android.images[0], id: 'unknown-store',
    state: '02 ScanInitialState UnknownStore', platformVariant: 'unknownStore' });
  e.android.expectedScreenshots = e.android.images.length;
}

test('Preview variants follow their base horizontally with measured 20px gaps', async () => {
  const e = await setup();
  addPreviewVariant(e);
  const iosFills = JSON.stringify(e.ios[0].fills);
  await transfer(e);
  const receipt = e.messages.at(-1);
  assert.equal(receipt.type, 'done');
  const [base, , variant] = receipt.pairs;
  assert.equal(base.previousNodeId, e.ios[0].id);
  assert.equal(variant.iosNodeId, e.ios[0].id);
  assert.equal(variant.previousNodeId, base.androidNodeId);
  assert.equal(variant.previousBottom, base.androidBottom);
  for (const pair of receipt.pairs) assert.equal(pair.androidTop - pair.iosBottom, 20);
  assert.equal(variant.axis, 'horizontal');
  assert.equal(variant.androidLeft - base.androidRight, 20);
  assert.equal(variant.androidTop, base.androidTop);
  assert.deepEqual(e.cards[0].children.map(n => n.id), [e.ios[0].id, base.androidNodeId]);
  assert.equal(JSON.stringify(e.ios[0].fills), iosFills);
  assert.equal(e.cards[0].parent.children[1].children[0].getPluginData('doglyadAndroidVariant'), 'unknownStore');
  const previous = [...e.cards[0].children.slice(1), e.cards[0].parent.children[1]];
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'done');
  assert.ok(previous.every(n => n.removed));
  assert.equal(e.cards[0].children.length, 2);
  assert.equal(e.cards[0].parent.children.length, 2);
  const removedVariant = e.cards[0].parent.children[1];
  e.android.images.pop();
  e.android.expectedScreenshots = 2;
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'done');
  assert.equal(e.cards[0].children.length, 2);
  assert.ok(removedVariant.removed);
  assert.equal(e.cards[0].children[0], e.ios[0]);
});

test('receipt measures all neighboring anchors after variant insertion and replacement', async () => {
  const e = await setup();
  const row = e.cards[0].parent;
  const card = e.figma.createFrame();
  card.name = '02 ScanInitialState EditableForm ScrollEnd';
  card.layoutMode = 'VERTICAL';
  const ios = e.figma.createVector();
  ios.resize(e.ios[0].width, e.ios[0].height);
  ios.fills = e.ios[0].fills;
  ios.setPluginData('doglyadPlatform', 'ios');
  card.appendChild(ios);
  row.appendChild(card);
  e.android.images.push({ ...e.android.images[0], id: 'scroll-end', state: card.name,
    iosAnchor: { ...e.android.images[0].iosAnchor, state: 'ScanInitialState EditableForm ScrollEnd' } });
  addPreviewVariant(e);
  e.android.images.push({ ...e.android.images[2], id: 'scroll-end-variant', platformVariant: 'alternative' });
  e.android.expectedScreenshots = e.android.images.length;
  for (let pass = 0; pass < 2; pass++) {
    await transfer(e);
    const receipt = e.messages.at(-1);
    assert.equal(receipt.type, 'done');
    for (const pair of receipt.pairs) {
      const screen = row.children.flatMap(n => n.children).find(n => n.id === pair.androidNodeId);
      if (!screen) continue;
      assert.equal(pair.androidLeft, screen.parent.x + screen.x);
      assert.equal(pair.androidRight, screen.parent.x + screen.x + screen.width);
      if (pair.axis === 'horizontal') {
        const previous = receipt.pairs.find(p => p.androidNodeId === pair.previousNodeId);
        assert.equal(pair.previousRight, previous.androidRight);
        assert.equal(pair.androidLeft - previous.androidRight, 20);
      }
    }
    assert.equal(row.children.length, 4);
  }
});

test('duplicate, orphan and functional variants cannot bypass anchor validation', async () => {
  for (const mode of ['duplicate', 'orphan', 'functional', 'blank']) {
    const e = await setup();
    addPreviewVariant(e);
    if (mode === 'duplicate') e.android.images.push({ ...e.android.images[2], id: 'duplicate-variant' });
    if (mode === 'orphan') e.android.images.reverse();
    if (mode === 'functional') e.android.images[2] = { ...e.android.images[1], id: 'variant', platformVariant: 'alternative' };
    if (mode === 'blank') e.android.images[2].platformVariant = ' ';
    e.android.expectedScreenshots = e.android.images.length;
    await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
    assert.equal(e.messages.at(-1).type, 'error', mode);
    e.cards.forEach((card, i) => assert.deepEqual(card.children, [e.ios[i]]));
  }
});

test('a failed variant placement restores both previous variants and original spacing', async () => {
  const e = await setup();
  addPreviewVariant(e);
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'done');
  const previous = e.cards.map(card => [...card.children]);
  const previousRow = [...e.cards[0].parent.children];
  e.cards[0].itemSpacing = 33;
  const create = e.figma.createVector;
  let count = 0;
  e.figma.createVector = () => {
    const candidate = create();
    if (++count === 3) Object.defineProperty(candidate, 'y', { get() { return 12; } });
    return candidate;
  };
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'error');
  e.cards.forEach((card, i) => {
    assert.deepEqual(card.children, previous[i]);
    assert.ok(card.children.every(n => !n.removed));
  });
  assert.equal(e.cards[0].itemSpacing, 33);
  assert.equal(e.cards[1].itemSpacing, 20);
  assert.deepEqual(e.cards[0].parent.children, previousRow);
  assert.ok(previousRow.every(node => !node.removed));
});

test('Android Preview refresh preserves native regression and rejects functional replacements', async () => {
  const e = await setup();
  await transfer(e);
  const regression = [...e.cards[1].children];
  e.android.isPreviewOnly = true;
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.android });
  assert.equal(e.messages.at(-1).type, 'error');
  assert.deepEqual(e.cards[1].children, regression);
  e.android.images = [e.android.images[0]];
  addPreviewVariant(e);
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'done');
  assert.deepEqual(e.cards[1].children, regression);
  assert.ok(regression.every(n => !n.removed));
  assert.equal(e.cards[0].children.length, 2);
  assert.equal(e.cards[0].parent.children.length, 2);
  assert.equal(e.owner.children.find(n => n.getPluginData('doglyadAndroidCoverage') === '1'), undefined);
});


test('refresh removes old technical notes and preserves unrelated content', async () => {
  const e = await setup();
  const notes = ['doglyadAndroidCoverage', 'doglyadAndroidE2ECoverage'].map(key => {
    const note = e.figma.createText();
    note.characters = 'Old run details';
    note.setPluginData(key, '1');
    e.owner.appendChild(note);
    return note;
  });
  await transfer(e);
  assert.equal(e.messages.at(-1).type, 'done');
  assert.ok(notes.every(note => note.removed));
  assert.equal(e.manualNote.removed, false);
  assert.ok(e.cards.every((card, i) => card.children[0] === e.ios[i]));
});
