import assert from "node:assert/strict";
import { test } from "node:test";
import { content } from "./content.js";
import { createLanguagePicker } from "./language.js";
import { initializeFeatureTabs } from "./features.js";
import { createLegalDialog } from "./legal.js";

function node(dataset = {}) {
  const events = new Map();
  const attributes = new Map();
  const classes = new Set();
  let text = "";
  let links = [];
  const element = {
    dataset,
    children: [],
    hidden: false,
    open: false,
    scrollTop: 0,
    get childNodes() { return this.children; },
    get textContent() { return this.children.length ? this.children.map((child) => child.textContent).join("") : text; },
    set textContent(value) { text = value; this.children = []; },
    classList: {
      add: (value) => classes.add(value),
      remove: (value) => classes.delete(value),
      contains: (value) => classes.has(value),
    },
    addEventListener(name, action) { events.set(name, action); },
    emit(name, values = {}) {
      const event = {
        target: this,
        defaultPrevented: false,
        preventDefault() { this.defaultPrevented = true; },
        stopPropagation() {},
        ...values,
      };
      events.get(name)?.(event);
      return event;
    },
    focus() { document.activeElement = this; },
    setAttribute: (name, value) => attributes.set(name, value),
    getAttribute: (name) => attributes.get(name),
    contains(target) { return target === this || links.includes(target) || this.children.some((child) => child === target || child.contains?.(target)); },
    querySelectorAll(selector) {
      if (selector === "[data-language]") return this.children;
      if (selector === "a[href]") return links;
      return [];
    },
    closest(selector) { return selector === "[data-legal-target]" && this.dataset.legalTarget ? this : null; },
    replaceChildren(...children) {
      this.children = children;
      links = [...children.map((child) => child.markup ?? "").join("").matchAll(/<a\b[^>]*href="([^"]+)"[^>]*>/g)].map((match) => {
        const link = node();
        link.setAttribute("href", match[1]);
        return link;
      });
    },
    getBoundingClientRect() { return { left: 100, top: 100, right: 700, bottom: 700 }; },
    showModal() { this.open = true; },
    close() { this.open = false; this.emit("close"); },
  };
  return element;
}

function environment(context, elements, lists = {}) {
  const document = node();
  document.querySelector = (selector) => elements[selector];
  document.querySelectorAll = (selector) => lists[selector] ?? [];
  document.documentElement = node();
  document.importNode = (value) => ({ ...value });
  const window = node();
  window.scrollY = 3200;
  window.scrollTo = ({ top }) => { window.scrollY = top; };
  const globals = { document, window };
  for (const [name, value] of Object.entries(globals)) {
    const original = Object.getOwnPropertyDescriptor(globalThis, name);
    Object.defineProperty(globalThis, name, { value, writable: true, configurable: true });
    context.after(() => {
      if (original) Object.defineProperty(globalThis, name, original);
      else delete globalThis[name];
    });
  }
  return globals;
}

function captureAnimations(element) {
  const animations = [];
  element.animate = () => {
    let finish;
    let cancel;
    const finished = new Promise((resolve, reject) => {
      finish = resolve;
      cancel = () => reject(new Error("Animation cancelled"));
    });
    const animation = { finished, finish, cancel };
    animations.push(animation);
    return animation;
  };
  return animations;
}

test("the language list supports selection, keyboard navigation and interruption of its closing animation", async (context) => {
  const button = node();
  const list = node();
  const picker = node();
  const value = node();
  list.hidden = true;
  list.children = [node({ language: "ru" }), node({ language: "en" })];
  picker.children = [button, list];
  const env = environment(context, { "#language-button": button, "#language-options": list, "#language-picker": picker, "#language-value": value });
  const selected = [];
  const control = createLanguagePicker((language) => { selected.push(language); control.setLanguage(language); });
  control.setLanguage("ru");
  button.emit("keydown", { key: "ArrowDown" });
  assert.equal(list.hidden, false);
  assert.equal(env.document.activeElement, list.children[0]);
  picker.emit("keydown", { key: "ArrowDown" });
  assert.equal(env.document.activeElement, list.children[1]);
  list.children[1].emit("click");
  assert.deepEqual(selected, ["en"]);
  assert.equal(value.textContent, "EN");
  assert.equal(list.children[1].getAttribute("aria-selected"), "true");
  assert.equal(list.hidden, true);
  assert.equal(env.document.activeElement, button);
  button.emit("click");
  picker.emit("keydown", { key: "Escape" });
  assert.equal(list.hidden, true);
  button.emit("click");
  env.document.emit("pointerdown", { target: node() });
  assert.equal(button.getAttribute("aria-expanded"), "false");
  assert.equal(value.textContent, "EN");
  const animations = captureAnimations(list);
  let isReducedMotion = false;
  env.window.matchMedia = () => ({ matches: isReducedMotion });
  button.emit("click");
  button.emit("click");
  button.emit("click");
  await Promise.resolve();
  assert.equal(animations.length, 3);
  assert.equal(list.hidden, false);
  assert.equal(list.inert, false);
  assert.equal(button.getAttribute("aria-expanded"), "true");
  animations[2].finish();
  await animations[2].finished;
  picker.emit("keydown", { key: "Escape" });
  assert.equal(list.hidden, false);
  assert.equal(list.inert, true);
  animations[3].finish();
  await animations[3].finished;
  assert.equal(list.hidden, true);
  isReducedMotion = true;
  button.emit("click");
  button.emit("click");
  assert.equal(list.hidden, true);
  assert.equal(animations.length, 4);
});

test("feature tabs display one complete panel and support keyboard selection", (context) => {
  const names = ["input", "setup", "report", "delivery"];
  const tabs = names.map((featureTab) => node({ featureTab }));
  const panels = names.map((featurePanel) => node({ featurePanel }));
  environment(context, {}, { "[data-feature-tab]": tabs, "[data-feature-panel]": panels });
  initializeFeatureTabs();
  tabs[2].emit("click");
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, true, false, true]);
  assert.equal(tabs[2].getAttribute("aria-selected"), "true");
  tabs[2].emit("keydown", { key: "ArrowLeft" });
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, false, true, true]);
  assert.equal(document.activeElement, tabs[1]);
  assert.equal(tabs[1].tabIndex, 0);
  assert.equal(tabs[2].tabIndex, -1);
});

test("legal dialogs localize the brand, follow document links and retain scroll locking until their closing animation ends", async (context) => {
  const dialog = node();
  const body = node();
  const title = node();
  const close = node();
  const buttons = [node({ legal: "privacy" }), node({ legal: "terms" })];
  const env = environment(context, { "#legal-dialog": dialog, "#legal-document": body, "#legal-title": title, "#close-legal": close }, { "[data-legal]": buttons });
  const originalParser = Object.getOwnPropertyDescriptor(globalThis, "DOMParser");
  globalThis.DOMParser = function () {
    this.parseFromString = (source) => ({
      getElementById(id) {
        const match = source.match(new RegExp(`<div id="${id}"[^>]*>([\\s\\S]*?)\\n        </div>`));
        return match ? { childNodes: [{ nodeType: 3, markup: match[1], textContent: match[1].replace(/<[^>]+>/g, " ") }] } : null;
      },
    });
  };
  context.after(() => {
    if (originalParser) Object.defineProperty(globalThis, "DOMParser", originalParser);
    else delete globalThis.DOMParser;
  });
  const controller = createLegalDialog();
  for (const language of ["ru", "en"]) {
    controller.setLanguage(language, content[language]);
    for (const button of buttons) {
      button.emit("click");
      assert.equal(controller.isOpen(), true);
      assert.equal(body.lang, language);
      assert.equal(title.textContent, content[language][button.dataset.legal]);
      assert.ok(body.textContent.length > 10000);
      assert.ok(body.textContent.includes(content[language].brandName));
      assert.equal(body.textContent.includes("DoglyadAI"), false);
      if (language === "ru") assert.equal(body.textContent.includes("Doglyad AI"), false);
      assert.ok(body.textContent.includes(language === "ru" ? "17 ноября 2026" : "November 17, 2026"));
      assert.equal(env.document.documentElement.classList.contains("is-dialog-open"), true);
      close.emit("click");
      assert.equal(controller.isOpen(), false);
      assert.equal(env.window.scrollY, 3200);
    }
  }
  buttons[0].emit("click");
  const terms = body.querySelectorAll("a[href]").find((link) => link.dataset.legalTarget === "terms");
  assert.ok(terms);
  const event = body.emit("click", { target: terms });
  assert.equal(event.defaultPrevented, true);
  assert.equal(title.textContent, content.en.terms);
  assert.equal(env.document.activeElement, body);
  dialog.emit("click", { clientX: 0, clientY: 0 });
  assert.equal(controller.isOpen(), false);
  const animations = captureAnimations(dialog);
  let isReducedMotion = false;
  env.window.matchMedia = () => ({ matches: isReducedMotion });
  buttons[0].emit("click");
  const cancel = dialog.emit("cancel");
  assert.equal(cancel.defaultPrevented, true);
  assert.equal(controller.isOpen(), true);
  assert.equal(dialog.classList.contains("is-closing"), true);
  assert.equal(env.document.documentElement.classList.contains("is-dialog-open"), true);
  close.emit("click");
  assert.equal(animations.length, 2);
  animations[1].finish();
  await animations[1].finished;
  assert.equal(controller.isOpen(), false);
  assert.equal(env.document.documentElement.classList.contains("is-dialog-open"), false);
  assert.equal(env.window.scrollY, 3200);
  isReducedMotion = true;
  buttons[1].emit("click");
  close.emit("click");
  assert.equal(controller.isOpen(), false);
  assert.equal(animations.length, 2);
});
