const assert = require('node:assert/strict');
const test = require('node:test');
const { environment } = require('./figma-fixture.cjs');

async function publish(e, value) {
  await e.figma.ui.onmessage({ type: 'begin', manifest: value });
  assert.equal(e.messages.at(-1).type, 'ready');
  for (const image of value.images) await e.figma.ui.onmessage({ type: 'image', id: image.id, bytes: [1] });
  await e.figma.ui.onmessage({ type: 'commit' });
  assert.equal(e.messages.at(-1).type, 'done');
}

async function setup() {
  const e = environment();
  const image = { id: 'atlas-scan', kind: 'render', module: 'Scan', state: '01 ScanInitialState Form', width: 390, height: 844 };
  e.value = { ...e.manifest, scope: 'previews', images: [image], expectedScreenshots: 1,
    expectedCases: ['atlas-scan'], results: [{ id: 'atlas-scan', exitCode: 0 }] };
  await publish(e, e.value);
  e.owner = e.page.children.find(node => node.getPluginData('complete') === '1');
  e.row = e.owner.children[0].children[1].children[1];
  e.card = e.row.children[0];
  e.ios = e.card.children[0];
  e.android = e.figma.createRectangle();
  e.android.setPluginData('doglyadPlatform', 'android');
  e.card.appendChild(e.android);
  e.note = e.figma.createText();
  e.page.appendChild(e.note);
  e.supplement = { ...e.value, scope: 'ios-supplement', runId: 'new',
    images: [image, { ...image, id: 'atlas-scan-error', state: '02 ScanErrorState Failed' }],
    expectedScreenshots: 2, expectedCases: ['atlas-scan', 'atlas-scan-error'],
    results: [{ id: 'atlas-scan', exitCode: 0 }, { id: 'atlas-scan-error', exitCode: 0 }] };
  return e;
}

test('iOS supplement adds missing states and preserves existing iOS, Android and manual nodes', async () => {
  const e = await setup();
  const fills = JSON.stringify(e.ios.fills);
  await publish(e, e.supplement);
  assert.equal(e.row.children.length, 2);
  assert.equal(e.row.children[0], e.card);
  assert.deepEqual(e.card.children, [e.ios, e.android]);
  assert.equal(e.note.removed, false);
  assert.equal(JSON.stringify(e.ios.fills), fills);
  assert.equal(e.messages.at(-1).preservedIOS, true);
  assert.equal(e.messages.at(-1).retainedImageCount, 1);
  await publish(e, e.supplement);
  assert.equal(e.row.children.length, 2);
  assert.equal(e.messages.at(-1).addedNodeIds.length, 0);
  assert.equal(e.messages.at(-1).retainedImageCount, 2);
});

test('incomplete iOS supplement does not append any states', async () => {
  const e = await setup();
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.supplement });
  await e.figma.ui.onmessage({ type: 'image', id: 'atlas-scan', bytes: [1] });
  await e.figma.ui.onmessage({ type: 'commit' });
  assert.equal(e.messages.at(-1).type, 'error');
  assert.equal(e.row.children.length, 1);
  assert.deepEqual(e.card.children, [e.ios, e.android]);
});

test('iOS supplement rejects functional images and duplicate destinations', async () => {
  const e = await setup();
  await e.figma.ui.onmessage({ type: 'begin', manifest: { ...e.supplement,
    images: e.supplement.images.map(image => ({ ...image, kind: 'functional', id: 'functional' })) } });
  assert.equal(e.messages.at(-1).type, 'error');
  const duplicate = e.figma.createFrame();
  duplicate.name = e.card.name;
  e.row.appendChild(duplicate);
  await e.figma.ui.onmessage({ type: 'begin', manifest: e.supplement });
  for (const image of e.supplement.images) await e.figma.ui.onmessage({ type: 'image', id: image.id, bytes: [1] });
  await e.figma.ui.onmessage({ type: 'commit' });
  assert.equal(e.messages.at(-1).type, 'error');
  assert.equal(e.row.children.length, 2);
  assert.deepEqual(e.card.children, [e.ios, e.android]);
});
