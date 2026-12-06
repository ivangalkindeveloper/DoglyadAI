import assert from "node:assert/strict";
import { readFileSync, existsSync, readdirSync } from "node:fs";
import { relative } from "node:path";
import { fileURLToPath } from "node:url";
import { test } from "node:test";
import { content } from "../src/data/content.js";
import { storeLinks, legalDocuments } from "../src/config.js";
import { getPageTarget, resolveLanguage, createWheelGesture } from "../src/shared/navigation.js";
import { legalContent } from "../src/data/legal-content.js";

const webRoot = new URL("../", import.meta.url);
const html = readFileSync(new URL("index.html", webRoot), "utf8");

test("one page step advances and returns without skipping a section", () => {
  const sections = [{ top: 0, bottom: 800 }, { top: 800, bottom: 1600 }, { top: 1600, bottom: 2400 }];
  assert.equal(getPageTarget(sections, 0, 800, 1), 800);
  assert.equal(getPageTarget(sections, 800, 800, 1), 1600);
  assert.equal(getPageTarget(sections, 800, 800, -1), 0);
});

test("a tall section remains readable before the next section", () => {
  const sections = [{ top: 0, bottom: 800 }, { top: 800, bottom: 2800 }, { top: 2800, bottom: 3600 }];
  let position = 800;
  const visited = [];
  while (position < 2800) {
    const next = getPageTarget(sections, position, 800, 1);
    assert.ok(next > position);
    assert.ok(next - position <= 800);
    visited.push(next);
    position = next;
  }
  assert.ok(visited.includes(2000));
  assert.equal(getPageTarget(sections, 2800, 800, -1), 2000);
  assert.ok(getPageTarget(sections, 2000, 800, -1) >= 800);
});

test("page steps stay within the first and last viewport", () => {
  const sections = [{ top: 0, bottom: 800 }, { top: 800, bottom: 2000 }];
  assert.equal(getPageTarget(sections, 0, 800, -1), 0);
  assert.equal(getPageTarget(sections, 1200, 800, 1), 1200);
  assert.equal(getPageTarget([], 0, 800, 1), 0);
});

test("the final section is reachable from a slightly taller penultimate section", () => {
  const sections = [{ top: 0, bottom: 800 }, { top: 800, bottom: 1680 }, { top: 1680, bottom: 2480 }];
  const endOfModels = getPageTarget(sections, 800, 800, 1);
  assert.equal(endOfModels, 880);
  assert.equal(getPageTarget(sections, endOfModels, 800, 1), 1680);
  assert.equal(getPageTarget(sections, 1680, 800, -1), 880);
});

test("a trackpad gesture advances once and does not advance on its inertia tail", () => {
  const step = createWheelGesture();
  assert.equal(step(6, 0, false), 0);
  assert.equal(step(14, 16, false), 1);
  for (let time = 32; time < 1000; time += 16) {
    assert.equal(step(Math.max(1, 25 - time / 32), time, time < 700), 0);
  }
  assert.equal(step(60, 1300, false), 1);
});

test("repeated mouse-wheel notches cannot leave paging permanently locked", () => {
  const step = createWheelGesture();
  const directions = [];
  for (let time = 0; time <= 1600; time += 80) directions.push(step(100, time, false));
  assert.equal(directions.filter(Boolean).length, 3);
  assert.equal(step(-100, 1700, false), -1);
});

test("wheel input cannot replace an unfinished page transition", () => {
  const step = createWheelGesture();
  assert.equal(step(100, 0, false), 1);
  assert.equal(step(100, 300, true), 0);
  assert.equal(step(100, 700, false), 1);
});

test("an explicit supported language wins over the saved preference", () => {
  assert.equal(resolveLanguage("en", "ru"), "en");
  assert.equal(resolveLanguage("ru", "en"), "ru");
  assert.equal(resolveLanguage(null, "en"), "en");
  assert.equal(resolveLanguage("de", "en"), "en");
  assert.equal(resolveLanguage("<script>", null), "ru");
});

test("every visible copy and accessible label has RU and EN translations", () => {
  assert.deepEqual(Object.keys(content.ru).sort(), Object.keys(content.en).sort());
  const keys = [...html.matchAll(/data-(?:copy|label|alt)="([^"]+)"/g)].map((match) => match[1]);
  for (const language of ["ru", "en"]) {
    for (const key of keys) assert.ok(content[language][key]?.trim(), `${language}: ${key}`);
  }
  for (const [, key, value] of html.matchAll(/data-copy="([^"]+)"[^>]*>([^<]*)<\//g)) {
    assert.equal(value, content.ru[key], key);
  }
});

test("the landing groups available production models by their subscription entitlement", () => {
  const configured = JSON.parse(readFileSync(new URL("../../backend/main/config/production/ultrasound_examination_neural_models.json", import.meta.url), "utf8"));
  const actual = [...html.matchAll(/data-model="([^"]+)"/g)].map((match) => match[1]);
  assert.deepEqual(actual.toSorted(), configured.filter((model) => model.accessibility === "available").map((model) => model.id).toSorted());
  for (const tier of ["base", "pro"]) {
    const panel = html.match(new RegExp(`data-model-panel="${tier}"[\\s\\S]*?(?=\\n            </div>)`));
    assert.ok(panel, tier);
    const models = [...panel[0].matchAll(/data-model="([^"]+)"/g)].map((match) => match[1]);
    assert.deepEqual(models, configured.filter((model) => model.accessibility === "available" && model.entitlement === tier).map((model) => model.id));
  }
  const sources = readFileSync(new URL("docs/content.md", webRoot), "utf8");
  for (const id of actual) assert.ok(sources.includes(`https://huggingface.co/${id}`));
});

test("store links are HTTPS and each store appears in both download blocks", () => {
  for (const [store, url] of Object.entries(storeLinks)) {
    assert.equal(new URL(url).protocol, "https:");
    assert.equal([...html.matchAll(new RegExp(`data-store="${store}"`, "g"))].length, 2);
    assert.ok(html.includes(`href="${url}"`));
  }
});

test("local assets and section anchors resolve", () => {
  const ids = [...html.matchAll(/\sid="([^"]+)"/g)].map((match) => match[1]);
  assert.equal(new Set(ids).size, ids.length);
  for (const [, link] of html.matchAll(/(?:src|href)="([^"]+)"/g)) {
    if (link.startsWith("#")) assert.ok(ids.includes(link.slice(1)), link);
    else if (!link.includes(":")) assert.ok(existsSync(new URL(link, webRoot)), link);
  }
  for (const [, file] of html.matchAll(/<link\b[^>]*rel="stylesheet"[^>]*href="([^"]+)"/g)) {
    const stylesheet = new URL(file, webRoot);
    const css = readFileSync(stylesheet, "utf8");
    for (const [, link] of css.matchAll(/url\("([^"]+)"\)/g)) {
      assert.ok(existsSync(new URL(link, stylesheet)), `${file}: ${link}`);
    }
  }
});

test("the browser entry point resolves all local module imports", () => {
  const entries = [...html.matchAll(/<script\b[^>]*type="module"[^>]*src="([^"]+)"/g)];
  assert.ok(entries.length > 0);
  const pending = entries.map(([, path]) => new URL(path, webRoot));
  const visited = new Set();
  while (pending.length > 0) {
    const module = pending.pop();
    if (visited.has(module.href)) continue;
    visited.add(module.href);
    assert.ok(existsSync(module), module.pathname);
    const source = readFileSync(module, "utf8");
    for (const [, path] of source.matchAll(/^import\s+.+?\s+from\s+["']([^"']+)["'];?$/gm)) {
      assert.ok(path.startsWith("."), `Expected a local browser module: ${path}`);
      pending.push(new URL(path, module));
    }
  }
});

test("dialog documents match the repository legal documents and contain both languages", () => {
  for (const [kind, path] of Object.entries(legalDocuments)) {
    const document = readFileSync(new URL(`${path}index.html`, webRoot), "utf8");
    assert.ok(document.includes('id="content-ru"'));
    assert.ok(document.includes('id="content-en"'));
    assert.equal(legalContent[kind], document);
  }
  const source = fileURLToPath(new URL("../../docs/legal/", import.meta.url));
  for (const path of readdirSync(source, { recursive: true, withFileTypes: true })) {
    if (!path.isFile()) continue;
    const relativePath = relative(source, `${path.parentPath}/${path.name}`);
    const original = readFileSync(`${path.parentPath}/${path.name}`);
    const published = readFileSync(new URL(`legal/${relativePath}`, webRoot));
    assert.deepEqual(published, original, relativePath);
  }
});
