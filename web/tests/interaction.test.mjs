import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { content } from "../src/data/content.js";
import { createLanguagePicker } from "../src/components/language.js";
import { initializeFeatureTabs, localizeFeatureScreens, initializeIntegrationTabs, initializeModelTabs } from "../src/components/features.js";
import { initializeCarousels } from "../src/components/carousel.js";
import { createLegalDialog } from "../src/components/legal.js";
import { createBenefits } from "../src/components/benefits.js";
import { createWheelGesture } from "../src/shared/navigation.js";
import { createPhoneMotion } from "../src/shared/phone-motion.js";
import { initializeGradientMotion } from "../src/shared/gradient-motion.js";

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
      toggle(value, isPresent) {
        if (isPresent) classes.add(value);
        else classes.delete(value);
      },
    },
    addEventListener(name, action) {
      if (!events.has(name)) events.set(name, []);
      events.get(name).push(action);
    },
    emit(name, values = {}) {
      const event = {
        target: this,
        defaultPrevented: false,
        preventDefault() { this.defaultPrevented = true; },
        stopPropagation() {},
        ...values,
      };
      events.get(name)?.forEach((action) => action(event));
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
  document.baseURI = "https://doglyad.example/preview/";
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

test("all feature screenshots follow the language on first load and subsequent switches", (context) => {
  const webRoot = new URL("../", import.meta.url);
  const html = readFileSync(new URL("index.html", webRoot), "utf8");
  const images = [...html.matchAll(/<img\b[^>]*data-feature-screen="([^"]+)"[^>]*>/g)].map(([, name]) => node({ featureScreen: name }));
  assert.equal(images.length, 4);
  environment(context, {}, { "[data-feature-screen]": images });
  const russianImages = images.map((image) => readFileSync(new URL(`assets/screens/${image.dataset.featureScreen}.png`, webRoot)));

  for (const language of ["en", "ru", "en"]) {
    localizeFeatureScreens(language);
    images.forEach((image, index) => {
      assert.equal(image.lang, language);
      const capture = readFileSync(new URL(image.src, webRoot));
      assert.equal(capture.subarray(1, 4).toString(), "PNG");
      assert.equal(capture.readUInt32BE(16), 1206);
      assert.equal(capture.readUInt32BE(20), 2622);
      assert.equal(capture.equals(russianImages[index]), language === "ru", `${image.dataset.featureScreen}: ${language}`);
    });
  }
});

function benefitsEnvironment(context) {
  const section = node();
  const deck = node();
  const navigation = node();
  const panels = [node(), node()];
  const tabs = [node(), node()];
  tabs.forEach((tab, index) => { tab.id = `benefits-tab-${index}`; });
  navigation.hidden = true;
  section.querySelector = (selector) => selector === ".benefits-deck" ? deck : navigation;
  section.querySelectorAll = (selector) => selector === "[data-benefit-panel]" ? panels : tabs;
  section.bounds = { top: 0, bottom: 800, height: 800 };
  section.getBoundingClientRect = () => section.bounds;
  const env = environment(context, { "#advantages": section });
  env.window.innerHeight = 800;
  env.window.scrollY = 800;
  const touchSteps = [];
  const controller = createBenefits((direction) => {
    touchSteps.push(direction);
    controller.step(direction);
  });
  return { ...env, controller, section, deck, navigation, panels, tabs, touchSteps };
}

test("benefits change in place before leaving the section, in both directions", (context) => {
  const { controller, panels, tabs, window, deck, navigation } = benefitsEnvironment(context);
  assert.equal(deck.classList.contains("is-ready"), true);
  assert.equal(navigation.hidden, false);
  assert.deepEqual(panels.map((panel) => panel.inert), [false, true]);
  assert.equal(controller.step(-1), false);
  assert.equal(controller.step(1), true);
  assert.equal(window.scrollY, 800);
  assert.deepEqual(panels.map((panel) => panel.inert), [true, false]);
  assert.deepEqual(tabs.map((tab) => tab.getAttribute("aria-selected")), ["false", "true"]);
  assert.equal(controller.step(1), false);
  controller.enter(-1);
  assert.equal(controller.step(-1), true);
  assert.equal(controller.step(-1), false);
  controller.enter(-1);
  controller.enter(1);
  assert.deepEqual(panels.map((panel) => panel.getAttribute("aria-hidden")), ["false", "true"]);
  assert.equal(window.scrollY, 800);
});

test("benefits retain readable tall content and handle a viewport taller than the section", (context) => {
  const { controller, section, window } = benefitsEnvironment(context);
  section.bounds = { top: 0, bottom: 1300, height: 1300 };
  assert.equal(controller.step(1), false);
  section.bounds = { top: -250, bottom: 1050, height: 1300 };
  assert.equal(controller.step(1), false);
  section.bounds = { top: -500, bottom: 800, height: 1300 };
  assert.equal(controller.step(1), true);
  assert.equal(controller.step(-1), false);
  section.bounds = { top: 0, bottom: 1300, height: 1300 };
  assert.equal(controller.step(-1), true);
  section.bounds = { top: 0, bottom: 740, height: 740 };
  assert.equal(window.innerHeight, 800);
  assert.equal(controller.step(1), true);
});

test("benefit animations block repeated wheel steps and respect reduced motion", async (context) => {
  const { controller, panels, window } = benefitsEnvironment(context);
  const animations = panels.map(captureAnimations);
  let isReducedMotion = false;
  window.matchMedia = () => ({ matches: isReducedMotion });
  const getStep = createWheelGesture();
  assert.equal(getStep(100, 0, controller.isTransitioning()), 1);
  assert.equal(controller.step(1), true);
  assert.equal(controller.isTransitioning(), true);
  assert.equal(controller.step(-1), false);
  assert.equal(getStep(100, 300, controller.isTransitioning()), 0);
  animations[0][0].finish();
  animations[1][0].finish();
  await animations[1][0].finished;
  assert.equal(controller.isTransitioning(), false);
  assert.equal(getStep(10, 316, false), 0);
  assert.equal(getStep(100, 1000, false), 1);
  assert.equal(controller.step(1), false);
  isReducedMotion = true;
  assert.equal(controller.step(-1), true);
  assert.equal(controller.isTransitioning(), false);
  assert.deepEqual(animations.map((items) => items.length), [1, 1]);
});

test("benefit indicators support keyboard selection and interrupted animations", async (context) => {
  const { controller, panels, tabs, document, window } = benefitsEnvironment(context);
  window.matchMedia = () => ({ matches: false });
  const animations = panels.map(captureAnimations);
  tabs[0].emit("keydown", { key: "ArrowRight" });
  assert.equal(document.activeElement, tabs[1]);
  assert.equal(panels[0].inert, true);
  tabs[1].emit("keydown", { key: "Home" });
  await Promise.resolve();
  assert.equal(document.activeElement, tabs[0]);
  assert.equal(panels[1].inert, true);
  assert.equal(controller.isTransitioning(), true);
  animations[0][1].finish();
  animations[1][1].finish();
  await animations[0][1].finished;
  assert.equal(controller.isTransitioning(), false);
  tabs[1].emit("click");
  assert.equal(panels[1].inert, false);
  controller.enter(1);
  await Promise.resolve();
  assert.equal(controller.isTransitioning(), false);
  assert.equal(panels[0].inert, false);
});

test("a vertical benefit swipe changes one state while horizontal gestures and zoom stay native", (context) => {
  const { section, panels, touchSteps } = benefitsEnvironment(context);
  const start = () => section.emit("touchstart", { touches: [{ clientX: 100, clientY: 400 }] });
  const move = (clientX, clientY) => section.emit("touchmove", { cancelable: true, touches: [{ clientX, clientY }] });
  start();
  assert.equal(move(180, 395).defaultPrevented, false);
  section.emit("touchcancel");
  start();
  assert.equal(move(100, 390).defaultPrevented, true);
  assert.equal(move(100, 340).defaultPrevented, true);
  assert.equal(move(100, 280).defaultPrevented, true);
  assert.deepEqual(touchSteps, [1]);
  assert.equal(panels[1].inert, false);
  section.emit("touchend");
  start();
  assert.equal(move(100, 340).defaultPrevented, false);
  section.emit("touchcancel");
  section.emit("touchstart", { touches: [{ clientX: 100, clientY: 400 }, { clientX: 200, clientY: 400 }] });
  assert.equal(move(100, 340).defaultPrevented, false);
  assert.deepEqual(touchSteps, [1]);
});

test("the language list supports selection, keyboard navigation and interruption of its closing animation", async (context) => {
  const button = node();
  const list = node();
  const picker = node();
  const value = node();
  const flag = node();
  list.hidden = true;
  list.children = [node({ language: "ru" }), node({ language: "en" })];
  list.children.forEach((option, index) => {
    const image = node();
    image.setAttribute("src", index === 0 ? "assets/flags/ru.svg" : "assets/flags/gb.svg");
    option.querySelector = (selector) => selector === ".language-flag" ? image : null;
  });
  picker.children = [button, list];
  const env = environment(context, { "#language-button": button, "#language-options": list, "#language-picker": picker, "#language-value": value, "#language-flag": flag });
  const selected = [];
  const control = createLanguagePicker((language) => { selected.push(language); control.setLanguage(language); });
  control.setLanguage("ru");
  assert.equal(flag.getAttribute("src"), "assets/flags/ru.svg");
  button.emit("keydown", { key: "ArrowDown" });
  assert.equal(list.hidden, false);
  assert.equal(env.document.activeElement, list.children[0]);
  picker.emit("keydown", { key: "ArrowDown" });
  assert.equal(env.document.activeElement, list.children[1]);
  list.children[1].emit("click");
  assert.deepEqual(selected, ["en"]);
  assert.equal(value.textContent, "EN");
  assert.equal(flag.getAttribute("src"), "assets/flags/gb.svg");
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
  control.setLanguage("ru");
  assert.equal(flag.getAttribute("src"), "assets/flags/ru.svg");
});

test("feature tabs display one complete panel and support keyboard selection", (context) => {
  const names = ["input", "setup", "report", "delivery"];
  const tabs = names.map((featureTab) => node({ featureTab }));
  const panels = names.map((featurePanel) => node({ featurePanel }));
  panels.forEach((panel, index) => { panel.hidden = index !== 0; });
  environment(context, {}, { "[data-feature-tab]": tabs, "[data-feature-panel]": panels });
  initializeFeatureTabs();
  assert.deepEqual(panels.map((panel) => panel.inert), [false, true, true, true]);
  tabs[2].emit("click");
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, true, false, true]);
  assert.deepEqual(panels.map((panel) => panel.inert), [true, true, false, true]);
  assert.deepEqual(panels.map((panel) => panel.tabIndex), [-1, -1, 0, -1]);
  assert.deepEqual(panels.map((panel) => panel.getAttribute("aria-hidden")), ["true", "true", "false", "true"]);
  assert.equal(tabs[2].getAttribute("aria-selected"), "true");
  tabs[2].emit("keydown", { key: "ArrowLeft" });
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, false, true, true]);
  assert.equal(document.activeElement, tabs[1]);
  assert.equal(tabs[1].tabIndex, 0);
  assert.equal(tabs[2].tabIndex, -1);
});

test("phones, decorations and gradients follow the cursor across the page and respect input preferences", (context) => {
  const gradientStyles = new Map();
  const surface = { style: { setProperty: (key, value) => gradientStyles.set(key, value), removeProperty: (key) => gradientStyles.delete(key) } };
  const { document, window } = environment(context, { "#main": surface });
  window.innerWidth = 1200;
  window.innerHeight = 800;
  const frames = new Map();
  let frameId = 0;
  window.requestAnimationFrame = (action) => { frames.set(++frameId, action); return frameId; };
  window.cancelAnimationFrame = (id) => frames.delete(id);
  const pointerPreference = node();
  pointerPreference.matches = true;
  window.matchMedia = () => pointerPreference;
  const motionPreference = node();
  motionPreference.matches = false;
  initializeGradientMotion(motionPreference);
  const compositions = [true, false].map((isDecorationPresent) => {
    const stage = node();
    const phoneStyles = new Map();
    const mascotStyles = new Map();
    const starsStyles = new Map();
    const phone = { style: { setProperty: (key, value) => phoneStyles.set(key, value), removeProperty: (key) => phoneStyles.delete(key) } };
    const mascot = isDecorationPresent ? { style: { setProperty: (key, value) => mascotStyles.set(key, value), removeProperty: (key) => mascotStyles.delete(key) } } : undefined;
    const stars = isDecorationPresent ? { style: { setProperty: (key, value) => starsStyles.set(key, value), removeProperty: (key) => starsStyles.delete(key) } } : undefined;
    stage.getBoundingClientRect = () => ({ left: 700, right: 1000, top: 100, bottom: 700, width: 300, height: 600 });
    stage.closest = () => stage.hidden ? stage : null;
    createPhoneMotion(stage, phone, motionPreference, mascot, stars);
    return { stage, phoneStyles, mascotStyles, starsStyles, isDecorationPresent };
  });

  function flushFrames() {
    const actions = [...frames.values()];
    frames.clear();
    actions.forEach((action) => action());
  }

  document.emit("pointermove", { pointerType: "touch", clientX: 300, clientY: 200 });
  assert.equal(frames.size, 0);
  document.emit("pointermove", { pointerType: "mouse", clientX: 600, clientY: 400 });
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  assert.equal(frames.size, 3);
  flushFrames();
  assert.equal(gradientStyles.get("--gradient-x"), "-7px");
  assert.equal(gradientStyles.get("--gradient-y"), "-6px");
  for (const { stage, phoneStyles, mascotStyles, starsStyles, isDecorationPresent } of compositions) {
    assert.equal(phoneStyles.get("--rotate-x"), "-1deg");
    assert.equal(phoneStyles.get("--rotate-y"), "-21deg");
    if (isDecorationPresent) {
      assert.equal(mascotStyles.get("--mascot-x"), "-3px");
      assert.equal(starsStyles.get("--stars-x"), "-5px");
      assert.equal(starsStyles.get("--stars-y"), "-4px");
    }
    stage.emit("pointerleave");
    assert.equal(phoneStyles.get("--rotate-y"), "-21deg");
  }
  document.documentElement.emit("pointerleave");
  assert.equal(gradientStyles.size, 0);
  for (const { phoneStyles, mascotStyles, starsStyles } of compositions) {
    assert.equal(phoneStyles.size, 0);
    assert.equal(mascotStyles.size, 0);
    assert.equal(starsStyles.size, 0);
  }
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  window.emit("blur");
  assert.equal(frames.size, 0);
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  motionPreference.matches = true;
  motionPreference.emit("change");
  assert.equal(frames.size, 0);
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  assert.equal(frames.size, 0);
  motionPreference.matches = false;
  pointerPreference.matches = false;
  pointerPreference.emit("change");
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  assert.equal(frames.size, 0);
  pointerPreference.matches = true;
  compositions[1].stage.hidden = true;
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  flushFrames();
  assert.equal(compositions[0].phoneStyles.get("--rotate-y"), "-21deg");
  assert.equal(compositions[1].phoneStyles.size, 0);
  compositions[0].stage.hidden = true;
  document.emit("pointermove", { pointerType: "mouse", clientX: 900, clientY: 600 });
  flushFrames();
  assert.equal(compositions[0].phoneStyles.size, 0);
  assert.equal(gradientStyles.get("--gradient-x"), "7px");
  assert.equal(gradientStyles.get("--gradient-y"), "6px");
  document.hidden = true;
  document.emit("visibilitychange");
  assert.equal(compositions[0].phoneStyles.size, 0);
  assert.equal(gradientStyles.size, 0);
  document.emit("pointermove", { pointerType: "mouse", clientX: 300, clientY: 200 });
  assert.equal(frames.size, 0);
});

test("integration tabs animate platform changes independently of feature selection", (context) => {
  const featureTabs = ["input", "report"].map((featureTab) => node({ featureTab }));
  const featurePanels = ["input", "report"].map((featurePanel) => node({ featurePanel }));
  const tabs = ["apple", "android", "server"].map((integrationTab) => node({ integrationTab }));
  const panels = ["apple", "android", "server"].map((integrationPanel) => node({ integrationPanel }));
  const { window } = environment(context, {}, {
    "[data-feature-tab]": featureTabs,
    "[data-feature-panel]": featurePanels,
    "[data-integration-tab]": tabs,
    "[data-integration-panel]": panels,
  });
  let isReducedMotion = false;
  window.matchMedia = () => ({ matches: isReducedMotion });
  const animations = panels.map(captureAnimations);
  initializeFeatureTabs();
  initializeIntegrationTabs();
  featureTabs[1].emit("click");
  tabs[1].emit("click");
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, false, true]);
  assert.equal(animations[1].length, 1);
  tabs[1].emit("click");
  assert.equal(animations[1].length, 1);
  tabs[1].emit("keydown", { key: "End" });
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, true, false]);
  assert.equal(document.activeElement, tabs[2]);
  assert.deepEqual(tabs.map((tab) => tab.tabIndex), [-1, -1, 0]);
  tabs[2].emit("keydown", { key: "ArrowRight" });
  assert.deepEqual(panels.map((panel) => panel.hidden), [false, true, true]);
  assert.equal(document.activeElement, tabs[0]);
  isReducedMotion = true;
  tabs[0].emit("keydown", { key: "ArrowLeft" });
  assert.equal(tabs[2].getAttribute("aria-selected"), "true");
  assert.equal(animations[2].length, 1);
  tabs[2].emit("keydown", { key: "Home" });
  assert.equal(tabs[0].getAttribute("aria-selected"), "true");
  assert.deepEqual(featurePanels.map((panel) => panel.hidden), [true, false]);
  assert.equal(featureTabs[1].getAttribute("aria-selected"), "true");
  animations.flat().forEach((animation) => animation.finish());
});

test("model tabs preselect Pro while keeping Base first and support mouse and keyboard", (context) => {
  const tabs = ["base", "pro"].map((modelTab) => node({ modelTab }));
  const panels = ["base", "pro"].map((modelPanel) => node({ modelPanel }));
  tabs.forEach((tab, index) => tab.setAttribute("aria-selected", String(index === 1)));
  panels.forEach((panel, index) => { panel.hidden = index !== 1; });
  environment(context, {}, { "[data-model-tab]": tabs, "[data-model-panel]": panels });
  initializeModelTabs();
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, false]);
  tabs[0].emit("click");
  assert.deepEqual(panels.map((panel) => panel.hidden), [false, true]);
  assert.deepEqual(tabs.map((tab) => tab.getAttribute("aria-selected")), ["true", "false"]);
  tabs[0].emit("keydown", { key: "ArrowRight" });
  assert.deepEqual(panels.map((panel) => panel.hidden), [true, false]);
  assert.deepEqual(tabs.map((tab) => tab.tabIndex), [-1, 0]);
  assert.equal(document.activeElement, tabs[1]);
});

test("card grids keep native input until they become horizontal carousels", (context) => {
  const track = node();
  track.clientWidth = 1000;
  track.scrollWidth = 1000;
  track.scrollLeft = 0;
  track.children = [{ offsetLeft: 24 }, { offsetLeft: 360 }];
  track.setPointerCapture = () => {};
  track.hasPointerCapture = () => false;
  let scroll;
  track.scrollBy = (value) => { scroll = value; };
  environment(context, {}, { ".horizontal-cards": [track] });
  initializeCarousels({ matches: true });
  const mouse = { pointerType: "mouse", button: 0, pointerId: 1, clientX: 100 };
  assert.equal(track.emit("pointerdown", mouse).defaultPrevented, false);
  assert.equal(track.emit("keydown", { key: "ArrowRight" }).defaultPrevented, false);
  track.clientWidth = 320;
  assert.equal(track.emit("pointerdown", { ...mouse, pointerType: "touch" }).defaultPrevented, false);
  assert.equal(track.emit("pointerdown", mouse).defaultPrevented, true);
  assert.equal(track.classList.contains("is-dragging"), true);
  track.emit("pointermove", { pointerId: 1, clientX: 40 });
  assert.equal(track.scrollLeft, 60);
  track.emit("pointerup");
  assert.equal(track.classList.contains("is-dragging"), false);
  track.emit("keydown", { key: "ArrowRight" });
  assert.deepEqual(scroll, { left: 336, behavior: "instant" });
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
  assert.equal(terms.href, "https://doglyad.example/preview/legal/terms-and-conditions/?lang=en");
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
