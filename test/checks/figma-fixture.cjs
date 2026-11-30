const fs = require('node:fs');
const vm = require('node:vm');

function environment({ managed = true, pageLimit = false } = {}) {
  let serial = 0;
  function node() {
    return { id: String(++serial), children: [], removed: false, data: {}, storedX: 0, storedY: 0,
      get width() { return this.storedWidth ?? Math.max(0, ...this.children.map(n => n.width || 0)); },
      set width(value) { this.storedWidth = value; },
      get height() {
        if (this.storedHeight !== undefined) return this.storedHeight;
        const children = this.children.filter(n => n.visible !== false);
        return (this.paddingTop || 0) + (this.paddingBottom || 0) + (this.layoutMode === 'VERTICAL'
          ? children.reduce((total, n) => total + n.height, 0) + Math.max(0, children.length - 1) * (this.itemSpacing || 0)
          : Math.max(0, ...children.map(n => n.height)));
      },
      set height(value) { this.storedHeight = value; },
      get x() {
        if (this.parent?.layoutMode !== 'HORIZONTAL') return this.storedX;
        return this.parent.children.slice(0, this.parent.children.indexOf(this))
          .filter(n => n.visible !== false)
          .reduce((total, n) => total + (n.width || 0) + (this.parent.itemSpacing || 0), this.parent.paddingTop || 0);
      },
      set x(value) { this.storedX = value; },
      get y() {
        if (this.parent?.layoutMode !== 'VERTICAL') return this.storedY;
        const siblings = this.parent.children;
        return siblings.slice(0, siblings.indexOf(this)).filter(n => n.visible !== false)
          .reduce((total, n) => total + (n.height || 0) + (this.parent.itemSpacing || 0), this.parent.paddingTop || 0);
      },
      set y(value) { this.storedY = value; },
      getPluginData(key) { return this.data[key] || ''; },
      setPluginData(key, value) { this.data[key] = value; },
      appendChild(child) {
        if (child.parent) child.parent.children = child.parent.children.filter(n => n !== child);
        this.children.push(child); child.parent = this;
      },
      insertChild(index, child) {
        if (child.parent) child.parent.children = child.parent.children.filter(n => n !== child);
        this.children.splice(index, 0, child); child.parent = this;
      },
      resize(width, height) { this.width = width; this.height = height; }, remove() {
        this.removed = true;
        if (this.parent) this.parent.children = this.parent.children.filter(n => n !== this);
      }
    };
  }
  const page = node(); page.name = 'User designs';
  if (managed) page.setPluginData('doglyadRegression', '1');
  const old = node(); old.setPluginData('doglyadRegressionRun', 'old'); old.setPluginData('complete', '1');
  old.x = 1200; old.y = 80;
  const manual = node();
  manual.absoluteBoundingBox = { x: 100, y: -40, width: 800, height: 600 };
  if (managed) page.appendChild(old);
  page.appendChild(manual);
  const messages = [];
  const pages = pageLimit ? [node(), page, node()] : [page];
  const figma = { fileKey: 'file', root: { children: pages }, currentPage: page, showUI() {},
    ui: { postMessage: value => messages.push(value) }, loadAllPagesAsync: async () => {},
    loadFontAsync: async () => {}, setCurrentPageAsync: async () => {},
    createPage() { throw new Error('The Starter plan only comes with 3 pages.'); },
    createFrame: () => Object.assign(node(), { type: 'FRAME' }),
    createText: () => Object.assign(node(), { type: 'TEXT' }),
    createRectangle: () => Object.assign(node(), { type: 'RECTANGLE' }),
    createVector: () => Object.assign(node(), { type: 'VECTOR' }),
    createImage: () => ({ hash: 'image' }), on() {}, viewport: { scrollAndZoomIntoView() {} } };
  vm.runInNewContext(fs.readFileSync('test/figma/code.js', 'utf8'), { figma, __html__: '', Uint8Array });
  const manifest = { runId: 'new', suiteHash: 'suite', status: 'passed', expectedScreenshots: 2,
    expectedCases: ['case'], results: [{ id: 'case', exitCode: 0 }], figmaFileKey: 'file', figmaPageName: 'Regression',
    images: ['one', 'two'].map(id => ({ id, screen: 'screen', state: id, width: 390, height: 844 })) };
  return { figma, page, old, manual, messages, manifest };
}

module.exports = { environment };
