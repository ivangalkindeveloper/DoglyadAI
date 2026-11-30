figma.showUI(__html__, { width: 210, height: 110 });
const layoutVersion = 'mobile-pairs-v16';
let stage = null;
let manifest = null;
let received = new Set();
let target = null;
let previous = [];
let imageCards = new Map();
let androidPairs = [];

function frame(parent, name, direction, spacing) {
  const node = figma.createFrame();
  parent.appendChild(node);
  node.name = name;
  node.layoutMode = direction;
  node.primaryAxisSizingMode = 'AUTO';
  node.counterAxisSizingMode = 'AUTO';
  node.itemSpacing = spacing;
  node.fills = [];
  node.clipsContent = false;
  return node;
}

const iphone17Outline = 'M 952.014 0 C 968.0447 0 984.0706 0.048 1000.1 0.641 C 1018.459 1.321 1036.611 2.714 1054.731 6.09 C 1091.305 12.908 1124.57 27.704 1151.434 54.568 C 1178.301 81.434 1193.097 114.704 1199.912 151.282 C 1203.286 169.388 1204.678 187.528 1205.359 205.874 C 1205.948 221.75 1206 237.623 1206 253.5 L 1206 2368.5 C 1206 2384.377 1205.948 2400.2496 1205.359 2416.1255 C 1204.678 2434.4718 1203.286 2452.6118 1199.912 2470.718 C 1193.097 2507.2957 1178.301 2540.56555 1151.434 2567.43188 C 1124.57 2594.29595 1091.305 2609.09221 1054.731 2615.90938 C 1036.611 2619.285844 1018.459 2620.678804 1000.1 2621.358379 C 984.0706 2621.952022 968.0447 2622 952.014 2622 L 253.986 2622 C 237.9553 2622 221.9294 2621.952022 205.9001 2621.358379 C 187.5414 2620.678804 169.3889 2619.285844 151.2692 2615.90938 C 114.695 2609.09221 81.42958 2594.29595 54.56551 2567.43188 C 27.69918 2540.56555 12.90292 2507.2957 6.088003 2470.718 C 2.713793 2452.6118 1.32196 2434.4718 0.641258 2416.1255 C 0.051842 2400.2496 0 2384.377 0 2368.5 L 0 253.5 C 0 237.623 0.051842 221.75 0.641258 205.874 C 1.32196 187.528 2.713793 169.388 6.088003 151.282 C 12.90292 114.704 27.69918 81.434 54.56551 54.568 C 81.42958 27.704 114.695 12.908 151.2692 6.09 C 169.3889 2.714 187.5414 1.321 205.9001 0.641 C 221.9294 0.048 237.9553 0 253.986 0 L 952.014 0 Z';

function screenImage(name, width, height, fills) {
  const scale = width / 1206;
  let coordinate = 0;
  const data = iphone17Outline.replace(/-?\d+(?:\.\d+)?/g, value => {
    const number = Number(value);
    const scaled = coordinate++ % 2 === 0 ? number * scale
      : number < 1311 ? number * scale : height - (2622 - number) * scale;
    return String(scaled);
  });
  const node = figma.createVector();
  node.name = name;
  node.vectorPaths = [{ windingRule: 'NONZERO', data }];
  node.resize(width, height);
  node.fills = fills;
  node.strokes = [];
  node.setPluginData('doglyadScreenShape', 'iphone17');
  node.setPluginData('doglyadPlatform', 'ios');
  node.name = name.replace(/ · iOS$/, '') + ' · iOS';
  return node;
}

const pixel7Outline = 'M 48.621 0.000 L 1031.379 0.000 L 1031.379 0.500 L 1040.571 2.500 L 1048.203 5.500 L 1056.664 10.500 L 1063.766 16.500 L 1069.653 23.500 L 1074.906 32.500 L 1077.883 40.500 L 1080.000 49.500 L 1080.000 2350.500 L 1077.883 2359.500 L 1074.906 2367.500 L 1069.653 2376.500 L 1063.766 2383.500 L 1056.676 2389.500 L 1048.220 2394.500 L 1040.583 2397.500 L 1031.438 2399.500 L 1031.438 2400.000 L 48.562 2400.000 L 48.562 2399.500 L 39.417 2397.500 L 31.782 2394.500 L 23.336 2389.500 L 16.234 2383.500 L 10.347 2376.500 L 5.094 2367.500 L 2.120 2359.500 L 0.000 2350.500 L 0.000 49.500 L 2.120 40.500 L 5.097 32.500 L 10.347 23.500 L 16.234 16.500 L 23.336 10.500 L 31.797 5.500 L 39.429 2.500 L 48.621 0.500 Z';

function androidImage(name, width, height, fills) {
  const scale = width / 1080;
  const data = pixel7Outline.replace(/-?\d+(?:\.\d+)?/g, value => String(Number(value) * scale));
  const node = figma.createVector();
  node.name = name;
  node.vectorPaths = [{ windingRule: 'NONZERO', data }];
  node.resize(width, height);
  node.fills = fills;
  node.strokes = [];
  node.setPluginData('doglyadPlatform', 'android');
  node.setPluginData('doglyadScreenShape', 'pixel7');
  return node;
}

function pairKey(kind, module, state) {
  return JSON.stringify([kind, module, state.replace(/^\d+\s+/, '')]);
}

function isAndroidImport(scope) {
  return scope === 'android' || scope === 'android-e2e';
}

function prepareAndroidPairs(value) {
  if (value.isPreviewOnly && value.images.some(image => image.kind !== 'render')) {
    throw new Error('An Android Preview refresh cannot replace regression screenshots.');
  }
  if (value.environment?.deviceProfile !== 'pixel_7'
      || value.images.some(image => image.width !== 1080 || image.height !== 2400)) {
    throw new Error('Android screen outline requires a verified Pixel 7 capture at 1080 x 2400.');
  }
  if (value.scope === 'android-e2e' && value.images.some(image => image.kind !== 'functional' || !image.iosAnchor?.caseId)) {
    throw new Error('Each Android E2E capture requires the same functional case and checkpoint on iOS.');
  }
  const anchors = new Map();
  for (const owner of target.children.filter(node => node !== stage && node.getPluginData('complete') === '1')) {
    for (const section of owner.children) {
      const sectionType = section.getPluginData('doglyadSection');
      const kind = sectionType === 'previews' || ['Preview', 'Макеты'].includes(section.name) ? 'render'
        : sectionType === 'regression' || section.name === 'Регресс' ? 'functional' : null;
      if (!kind) continue;
      for (const group of section.children.filter(node => node.type === 'FRAME')) {
        const module = group.name.replace(/^Регресс \/ /, '');
        for (const row of group.children.filter(node => node.layoutMode === 'HORIZONTAL')) {
          for (const card of row.children) {
            const screens = (card.children || []).filter(node => node.getPluginData('doglyadPlatform') !== 'android'
              && Array.isArray(node.fills) && node.fills.some(fill => fill.type === 'IMAGE'));
            if (screens.length !== 1) continue;
            const state = kind === 'render' ? card.name : card.name.replace(`Регресс · ${module} · `, '');
            const key = pairKey(kind, module, state);
            const matches = anchors.get(key) || [];
            matches.push({ card, ios: screens[0], owner });
            anchors.set(key, matches);
          }
        }
      }
    }
  }
  const used = new Map();
  for (const image of value.images) {
    const anchor = image.iosAnchor;
    if (image.platform !== 'android' || !anchor || !['render', 'functional'].includes(image.kind)
        || anchor.kind !== image.kind || !anchor.module || !anchor.state) {
      throw new Error('Every Android capture requires an explicit semantic iOS anchor.');
    }
    const key = pairKey(anchor.kind, anchor.module, anchor.state);
    const variants = used.get(key);
    const variant = image.platformVariant;
    if (variant !== undefined) {
      if (image.kind !== 'render' || typeof variant !== 'string' || !variant.trim()
          || !variants || variants.has(variant)) {
        throw new Error('An Android Preview variant requires an earlier base pair and a unique name.');
      }
      variants.add(variant);
    } else {
      if (variants) throw new Error(`Duplicate Android pair: ${anchor.module} / ${anchor.state}`);
      used.set(key, new Set(['']));
    }
    const matches = anchors.get(key) || [];
    if (matches.length !== 1) throw new Error(`${matches.length ? 'Ambiguous' : 'Missing'} iOS frame: ${anchor.module} / ${anchor.state}`);
    const match = matches[0];
    const previousCase = match.card.getPluginData('doglyadIOSCase');
    if (anchor.caseId && previousCase && previousCase !== anchor.caseId) {
      throw new Error('The registered case differs from the iOS frame.');
    }
    if (value.scope === 'android-e2e' && (match.owner.id !== value.iosCollectionId
        || match.owner.getPluginData('doglyadRegressionRun') !== value.iosRunId)) {
      throw new Error('The published iOS collection differs from the verified E2E case inventory.');
    }
    if (match.card.layoutMode !== 'VERTICAL') throw new Error('The iOS card must use vertical layout.');
    const pending = frame(stage, `${image.state} · Android`, 'VERTICAL', 20);
    imageCards.set(image.id, pending);
    androidPairs.push({ ...match, pending, id: image.id, variant });
  }
}

function commitAndroidPairs(value) {
  for (const pair of androidPairs) {
    if (pair.card.removed || pair.ios.removed || pair.ios.parent !== pair.card
        || pair.pending.children.length !== 1) throw new Error('The iOS collection changed during transfer.');
  }
  const placements = [];
  const destinations = new Map();
  for (const pair of androidPairs) {
    if (!destinations.has(pair.card)) destinations.set(pair.card, {
      old: pair.card.children.filter(node => node.getPluginData('doglyadPlatform') === 'android'),
      spacing: pair.card.itemSpacing,
      previous: pair.ios,
      previousCard: pair.card,
      oldVariants: pair.card.parent.children.filter(node => node.getPluginData('doglyadAndroidVariantAnchor') === pair.card.id),
    });
  }
  const replaced = [...destinations.values()].flatMap(({ old, oldVariants }) => [...old, ...oldVariants])
    .map(node => ({ node, parent: node.parent, index: node.parent.children.indexOf(node) }));
  const pairs = [];
  try {
    for (const pair of androidPairs) {
      const screen = pair.pending.children[0];
      const destination = destinations.get(pair.card);
      const previous = destination.previous;
      placements.push({ pair, screen, variantCard: null, previous, previousCard: destination.previousCard });
      screen.setPluginData('doglyadAndroidImage', pair.id);
      screen.setPluginData('doglyadAndroidRun', value.runId);
      screen.setPluginData('doglyadAndroidScope', value.scope);
      screen.setPluginData('suiteHash', value.suiteHash);
      screen.setPluginData('doglyadAndroidVariant', pair.variant || '');
      pair.card.itemSpacing = 20;
      const iosBottom = pair.ios.y + pair.ios.height;
      let card = pair.card;
      if (pair.variant) {
        card = frame(stage, screen.name, 'VERTICAL', 20);
        placements[placements.length - 1].variantCard = card;
        card.paddingTop = iosBottom + 20;
        card.setPluginData('doglyadAndroidVariantAnchor', pair.card.id);
        card.appendChild(screen);
        const row = pair.card.parent;
        row.insertChild(row.children.indexOf(destination.previousCard) + 1, card);
      } else {
        pair.card.insertChild(pair.card.children.indexOf(pair.ios) + 1, screen);
      }
      destination.previous = screen;
      destination.previousCard = card;
    }
    for (const { node } of replaced) stage.appendChild(node);
    for (const { pair, screen, variantCard, previous, previousCard } of placements) {
      const card = variantCard || pair.card;
      const iosBottom = pair.ios.y + pair.ios.height;
      const previousBottom = previous.y + previous.height;
      const androidTop = screen.y;
      const androidBottom = screen.y + screen.height;
      const androidLeft = card.x + screen.x;
      const androidRight = androidLeft + screen.width;
      const previousRight = previousCard.x + previous.x + previous.width;
      const axis = pair.variant ? 'horizontal' : 'vertical';
      const gap = Math.round((pair.variant ? androidLeft - previousRight : androidTop - iosBottom) * 1000) / 1000;
      if (gap !== 20 || Math.abs(androidTop - iosBottom - 20) > 0.0005) {
        throw new Error(`The measured gap for ${pair.id} is ${gap} px.`);
      }
      pairs.push({ imageId: pair.id, iosNodeId: pair.ios.id, androidNodeId: screen.id,
        previousNodeId: previous.id, iosBottom, previousBottom, androidTop, androidBottom,
        androidLeft, androidRight, previousRight, axis, gap });
    }
  } catch (error) {
    for (const { pair, screen, variantCard } of placements.reverse()) {
      pair.pending.appendChild(screen);
      if (variantCard) variantCard.remove();
    }
    for (const { node, parent, index } of replaced.slice().sort((a, b) => a.index - b.index)) {
      parent.insertChild(index, node);
    }
    for (const [card, destination] of destinations) card.itemSpacing = destination.spacing;
    throw error;
  }
  for (const { old, oldVariants } of destinations.values()) {
    for (const node of [...old, ...oldVariants]) node.remove();
  }
  const owner = androidPairs[0].owner;
  const owners = [...new Set(androidPairs.map(pair => pair.owner))];
  for (const collection of owners) removeTechnicalNotes(collection);
  stage.remove();
  positionCollection(owner);
  focusCollection(owner);
  return { type: 'done', runId: value.runId, fileKey: figma.fileKey, nodeId: owner.id,
    imageCount: pairs.length, visibleImageCount: pairs.length, scope: value.scope,
    collectionBounds: positionCollection(owner),
    layoutVersion, screenShape: 'pixel7', placementMeasurement: 'figma-node-bounds', preservedIOS: true, pairs };
}

function removeTechnicalNotes(collection) {
  for (const node of [...collection.children]) {
    if (node.getPluginData('doglyadAndroidCoverage') === '1'
        || node.getPluginData('doglyadAndroidE2ECoverage') === '1') node.remove();
  }
}

function updateRetainedRegressionScreens(owner, staging) {
  const replacements = [];
  for (const section of owner.children.filter(node => node.getPluginData('doglyadSection') === 'regression'
      || node.name === 'Регресс')) {
    for (const group of section.children.filter(node => node.type === 'FRAME')) {
      for (const row of group.children.filter(node => node.layoutMode === 'HORIZONTAL')) {
        for (const card of row.children) {
          for (const image of [...(card.children || [])]) {
            if (image.getPluginData('doglyadPlatform') === 'android' || image.type !== 'RECTANGLE' || !Array.isArray(image.fills)
                || !image.fills.some(fill => fill.type === 'IMAGE')) continue;
            const rounded = screenImage(image.name, image.width, image.height, image.fills);
            staging.appendChild(rounded);
            rounded.x = image.x;
            rounded.y = image.y;
            rounded.rotation = image.rotation;
            rounded.opacity = image.opacity;
            rounded.visible = image.visible;
            rounded.locked = image.locked;
            replacements.push({ card, image, rounded });
          }
        }
      }
    }
  }
  for (const { card, image, rounded } of replacements) {
    card.insertChild(card.children.indexOf(image), rounded);
    image.remove();
  }
}

function roundedImageCount(node) {
  return (node.getPluginData('doglyadScreenShape') === 'iphone17' ? 1 : 0)
    + (node.children || []).reduce((count, child) => count + roundedImageCount(child), 0);
}

function text(parent, value, size, width = 1200) {
  const label = figma.createText();
  label.fontName = { family: 'Inter', style: 'Regular' };
  label.characters = value;
  label.fontSize = size;
  label.fills = [{ type: 'SOLID', color: { r: 1, g: 1, b: 1 } }];
  label.resize(width, size * 2);
  label.textAutoResize = 'HEIGHT';
  parent.appendChild(label);
}

function imageGroup(image) {
  const kind = image.kind === 'render' || (image.caseId || image.id).startsWith('atlas-')
    ? 'Preview' : 'Регресс';
  const shot = image.id.includes('--') ? image.id.split('--')[1] : '';
  const match = shot.match(/^(?:\d+-)?([A-Za-z][A-Za-z0-9_]+)-/);
  const module = image.module || (match && match[1]) || image.screen;
  return { kind, module, shot };
}

function visibleImage(image) {
  return imageGroup(image).kind !== 'Preview'
    || (image.locale !== 'en' && !/^\d+ (?:Pro · )?English$/.test(image.state));
}

function prepareRows(value) {
  const order = ['ApplicationSplash', ...((value.coverage || {}).modules || []).map(m => m.module)];
  for (const kind of ['Preview', 'Регресс']) {
    const images = value.images.filter(image => visibleImage(image) && imageGroup(image).kind === kind);
    if (!images.length) continue;
    const section = frame(stage, kind === 'Preview' ? 'Макеты' : kind, 'VERTICAL', 40);
    section.setPluginData('doglyadSection', kind === 'Preview' ? 'previews' : 'regression');
    text(section, `${kind === 'Preview' ? 'Макеты' : kind} · ${images.length} снимков`
      + (value.scope === 'previews' ? ` · ${value.runId}` : ''), 40);
    const modules = [...new Set(images.map(image => imageGroup(image).module))];
    modules.sort((a, b) => {
      const rank = name => order.includes(name) ? order.indexOf(name) : order.length;
      return rank(a) - rank(b);
    });
    for (const module of modules) {
      const group = frame(section, kind === 'Preview' ? module : `${kind} / ${module}`, 'VERTICAL', 32);
      text(group, module, 28);
      const row = frame(group, `${module} · экраны`, 'HORIZONTAL', 20);
      const ordered = images.filter(item => imageGroup(item).module === module);
      const rank = image => {
        if (Number.isInteger(image.displayOrder)) return image.displayOrder;
        const number = kind === 'Preview' && image.state.match(/^(\d+) /);
        return number ? Number(number[1]) : value.images.indexOf(image);
      };
      ordered.sort((a, b) => rank(a) - rank(b));
      for (const [index, image] of ordered.entries()) {
        const group = imageGroup(image);
        const title = kind === 'Preview'
          ? image.state.replace(/^\d+ /, `${String(index + 1).padStart(2, '0')} `)
          : group.shot || image.state;
        const card = frame(row, kind === 'Preview' ? title : `${kind} · ${module} · ${title}`, 'VERTICAL', 16);

        if (kind === 'Регресс') card.setPluginData('doglyadIOSCase', image.caseId || image.id.split('--')[0]);
        imageCards.set(image.id, card);
      }
    }
  }
}

function rollback() {
  if (stage && !stage.removed) stage.remove();
  stage = null;
  manifest = null;
  received = new Set();
  imageCards = new Map();
  androidPairs = [];
}

function positionCollection(collection) {
  const bounds = { x: -60000, y: -120000, width: collection.width, height: collection.height };
  if (!Number.isFinite(bounds.width) || !Number.isFinite(bounds.height)
      || bounds.x + bounds.width > 125000 || bounds.y + bounds.height > 125000) {
    throw new Error('The collection exceeds the navigable canvas bounds.');
  }
  collection.x = bounds.x;
  collection.y = bounds.y;
  return bounds;
}

function focusCollection(collection) {
  const section = ['Макеты', 'Preview', 'Регресс'].includes(collection.name)
    ? collection : collection.children[0];
  const firstModule = section && section.children && section.children[1];
  figma.viewport.scrollAndZoomIntoView([firstModule || section || collection]);
}

function previewOwner() {
  return target.children.find(node => node.getPluginData('complete') === '1'
    && (node.getPluginData('doglyadRegressionRun') || node.getPluginData('doglyadPreviewRun')));
}

function previewSection(owner) {
  return owner && owner.children.find(node => node.getPluginData('doglyadSection') === 'previews' || node.name === 'Preview');
}

function receipt(value, collection) {
  return { type: 'done', runId: value.runId, fileKey: figma.fileKey,
    nodeId: collection.id, imageCount: value.images.length,
    visibleImageCount: value.images.filter(visibleImage).length,
    scope: value.scope || 'regression', layoutVersion, screenShape: 'iphone17',
    collectionBounds: positionCollection(value.scope === 'previews' ? collection.parent : collection),
    roundedImageCount: roundedImageCount(value.scope === 'previews' ? collection.parent : collection) };
}

function supplementIOS(value) {
  const owner = previewOwner();
  const stagedSection = previewSection(stage);
  if (!stagedSection) throw new Error('Missing staged iOS Preview section.');
  const section = previewSection(owner);
  const additions = [];
  let retained = 0;
  if (owner && section) {
    for (const group of stagedSection.children.filter(node => node.type === 'FRAME')) {
      const matches = section.children.filter(node => node.type === 'FRAME' && node.name === group.name);
      if (matches.length > 1) throw new Error(`Ambiguous iOS module: ${group.name}`);
      if (!matches.length) { additions.push({ parent: section, node: group }); continue; }
      const rows = matches[0].children.filter(node => node.layoutMode === 'HORIZONTAL');
      if (rows.length !== 1) throw new Error(`Ambiguous iOS row: ${group.name}`);
      const row = rows[0];
      for (const card of group.children.filter(node => node.layoutMode === 'HORIZONTAL').flatMap(node => node.children)) {
        const key = pairKey('render', group.name, card.name);
        const old = row.children.filter(node => pairKey('render', group.name, node.name) === key);
        if (old.length > 1) throw new Error(`Ambiguous iOS state: ${card.name}`);
        if (old.length) retained++;
        else additions.push({ parent: row, node: card });
      }
    }
    for (const addition of additions) addition.parent.appendChild(addition.node);
    stage.remove();
  } else if (owner) {
    owner.insertChild(0, stagedSection);
    additions.push({ node: stagedSection });
    stage.remove();
  } else {
    stage.visible = true;
    stage.setPluginData('complete', '1');
    additions.push({ node: stage });
  }
  const collection = owner || stage;
  collection.setPluginData('doglyadIOSSupplementRun', value.runId);
  positionCollection(collection);
  focusCollection(collection);
  return { ...receipt(value, collection), preservedIOS: true, retainedImageCount: retained,
    addedNodeIds: additions.map(item => item.node.id) };
}

async function handle(message) {
  if (message.type === 'begin') {
    rollback();
    const value = message.manifest;
    if (value.scope && !['regression', 'previews', 'ios-supplement', 'android', 'android-e2e'].includes(value.scope)) {
      throw new Error('Unsupported publication scope.');
    }
    if (value.status !== 'passed' || !value.images.length || value.images.length !== value.expectedScreenshots
        || value.expectedCases.length !== value.results.length || value.results.some(r => r.exitCode !== 0)
        || value.results.some((r, i) => r.id !== value.expectedCases[i])) {
      throw new Error('The complete regression suite must pass before import.');
    }
    if (['previews', 'ios-supplement'].includes(value.scope) && (value.expectedCases.some(id => !id.startsWith('atlas-'))
        || value.images.some(image => imageGroup(image).kind !== 'Preview'))) {
      throw new Error('A Preview refresh can contain only the complete Preview collection.');
    }
    if (!figma.fileKey || figma.fileKey !== value.figmaFileKey) {
      throw new Error('Open the Figma file configured in test/secrets/config.local.json.');
    }
    await figma.loadAllPagesAsync();
    target = figma.root.children.find(p => p.getPluginData('doglyadRegression') === '1')
      || figma.currentPage;
    previous = target.children.filter(n => n.getPluginData('doglyadRegressionRun') && n.getPluginData('complete') === '1');
    if (isAndroidImport(value.scope)) {
      await figma.loadFontAsync({ family: 'Inter', style: 'Regular' });
      manifest = value;
      stage = frame(target, `Android · ${value.runId}`, 'VERTICAL', 20);
      stage.visible = false;
      prepareAndroidPairs(value);
      figma.ui.postMessage({ type: 'ready' });
      return;
    }
    const existingPreview = previewSection(previewOwner());
    const existing = value.scope === 'ios-supplement' ? null : value.scope === 'previews'
      ? existingPreview && existingPreview.getPluginData('doglyadPreviewRun') === value.runId
        && existingPreview.getPluginData('suiteHash') === value.suiteHash
        && existingPreview.getPluginData('layoutVersion') === layoutVersion && existingPreview
      : previous.find(n => n.getPluginData('doglyadRegressionRun') === value.runId
      && n.getPluginData('suiteHash') === value.suiteHash
      && n.getPluginData('layoutVersion') === layoutVersion);
    if (existing) {
      await figma.setCurrentPageAsync(target);
      positionCollection(value.scope === 'previews' ? existing.parent : existing);
      focusCollection(existing);
      figma.ui.postMessage(receipt(value, existing));
      return;
    }
    manifest = value;
    stage = frame(target, '', 'VERTICAL', 1920);
    stage.x = -60000;
    stage.y = -120000;
    const gaps = value.coverage && value.coverage.missingExecution
      ? value.coverage.missingExecution.length : 0;
    const runTitle = value.runId.replace(/^(\d{8}T\d{6}Z)-[0-9a-f]{8}$/, '$1');
    stage.name = `${['previews', 'ios-supplement'].includes(value.scope) ? 'Макеты' : value.figmaPageName || 'DoglyadAI Regression'} · ${runTitle}`
      + (gaps ? ` · ${gaps} сценариев требуют автоматизации` : '');
    stage.visible = false;
    stage.setPluginData(['previews', 'ios-supplement'].includes(value.scope) ? 'doglyadPreviewRun' : 'doglyadRegressionRun', value.runId);
    stage.setPluginData('suiteHash', value.suiteHash);
    stage.setPluginData('layoutVersion', layoutVersion);
    await figma.loadFontAsync({ family: 'Inter', style: 'Regular' });
    prepareRows(value);
    figma.ui.postMessage({ type: 'ready' });
  } else if (message.type === 'image') {
    if (!stage || !manifest) throw new Error('No pending run.');
    const expected = manifest.images[received.size];
    if (!expected || expected.id !== message.id || received.has(message.id)) throw new Error('Wrong image order.');
    if (!imageCards.has(expected.id)) {
      received.add(message.id);
      figma.ui.postMessage({ type: 'received', id: message.id });
      return;
    }
    const image = figma.createImage(new Uint8Array(message.bytes));
    const row = imageCards.get(expected.id);
    const width = isAndroidImport(manifest.scope) ? androidPairs.find(pair => pair.id === expected.id).ios.width : 390;
    const makeImage = isAndroidImport(manifest.scope) ? androidImage : screenImage;
    const screen = makeImage(row.name, width, expected.height * width / expected.width,
      [{ type: 'IMAGE', scaleMode: 'FIT', imageHash: image.hash }]);
    row.appendChild(screen);
    received.add(message.id);
    figma.ui.postMessage({ type: 'received', id: message.id });
  } else if (message.type === 'commit') {
    if (!manifest || !stage || received.size !== manifest.images.length) throw new Error('Some images are missing.');
    await figma.setCurrentPageAsync(target);
    if (isAndroidImport(manifest.scope)) {
      const done = commitAndroidPairs(manifest);
      stage = null;
      manifest = null;
      androidPairs = [];
      figma.ui.postMessage(done);
      return;
    }
    if (manifest.scope === 'ios-supplement') {
      const done = supplementIOS(manifest);
      stage = null;
      manifest = null;
      target.setPluginData('doglyadRegression', '1');
      figma.ui.postMessage(done);
      return;
    }
    if (manifest.scope === 'previews') {
      const owner = previewOwner();
      const section = previewSection(stage);
      if (!section) throw new Error('Missing staged Preview section.');
      section.setPluginData('doglyadPreviewRun', manifest.runId);
      section.setPluginData('suiteHash', manifest.suiteHash);
      section.setPluginData('layoutVersion', layoutVersion);
      section.setPluginData('complete', '1');
      if (owner) {
        updateRetainedRegressionScreens(owner, stage);
        removeTechnicalNotes(owner);
        const old = previewSection(owner);
        owner.insertChild(old ? owner.children.indexOf(old) : 0, section);
        if (old) old.remove();
        owner.setPluginData('doglyadPreviewRun', manifest.runId);
        if (!owner.getPluginData('doglyadRegressionRun')) owner.name = stage.name;
        stage.remove();
      } else {
        stage.visible = true;
        stage.setPluginData('complete', '1');
      }
      positionCollection(owner || stage);
      focusCollection(owner || stage);
      const done = receipt(manifest, section);
      stage = null;
      manifest = null;
      target.setPluginData('doglyadRegression', '1');
      figma.ui.postMessage(done);
      return;
    }
    positionCollection(stage);
    for (const node of [...target.children]) if (node !== stage) node.remove();
    stage.visible = true;
    focusCollection(stage);
    stage.setPluginData('complete', '1');
    target.setPluginData('doglyadRegression', '1');
    const done = receipt(manifest, stage);
    stage = null;
    manifest = null;
    figma.ui.postMessage(done);
  } else if (message.type === 'abort') {
    rollback();
  }
}

figma.ui.onmessage = async message => {
  try { await handle(message); }
  catch (error) { rollback(); figma.ui.postMessage({ type: 'error', message: String(error.message || error) }); }
};
figma.on('close', rollback);
