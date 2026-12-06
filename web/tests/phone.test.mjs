import assert from "node:assert/strict";
import { test } from "node:test";
import { createPhoneDemo } from "../src/components/phone.js";
import { content } from "../src/data/content.js";

function createHarness(context, isReducedMotion = false) {
  const timers = new Map();
  const documentEvents = new Map();
  const motionEvents = new Map();
  const elements = new Map();
  let time = 0;
  let timerId = 0;
  let observe;

  function element(selector) {
    if (elements.has(selector)) return elements.get(selector);
    const classes = new Set();
    const value = {
      dataset: {},
      textContent: "",
      scrollTop: 0,
      scrollHeight: 600,
      style: { removeProperty() {}, setProperty() {} },
      classList: {
        add(name) { classes.add(name); },
        remove(name) { classes.delete(name); },
        contains(name) { return classes.has(name); },
        toggle(name, isEnabled) { if (isEnabled) classes.add(name); else classes.delete(name); },
      },
      append(token) { this.textContent += token.textContent; },
      replaceChildren() { this.textContent = ""; },
      addEventListener() {},
    };
    elements.set(selector, value);
    return value;
  }

  const document = {
    hidden: false,
    documentElement: element("html"),
    querySelector: element,
    createElement: () => ({ textContent: "", className: "" }),
    addEventListener(name, action) {
      if (!documentEvents.has(name)) documentEvents.set(name, []);
      documentEvents.get(name).push(action);
    },
  };
  const motionPreference = {
    matches: isReducedMotion,
    addEventListener(name, action) {
      if (!motionEvents.has(name)) motionEvents.set(name, []);
      motionEvents.get(name).push(action);
    },
  };
  const globals = {
    document,
    performance: { now: () => time },
    window: {
      matchMedia: () => ({ matches: false, addEventListener() {} }),
      addEventListener() {},
      setTimeout(action, delay) {
        timerId += 1;
        timers.set(timerId, { action, deadline: time + delay });
        return timerId;
      },
      clearTimeout: (id) => timers.delete(id),
      cancelAnimationFrame() {},
    },
    IntersectionObserver: function (action) {
      observe = action;
      this.observe = () => {};
    },
  };
  for (const [name, value] of Object.entries(globals)) {
    const original = Object.getOwnPropertyDescriptor(globalThis, name);
    Object.defineProperty(globalThis, name, { value, configurable: true, writable: true });
    context.after(() => {
      if (original) Object.defineProperty(globalThis, name, original);
      else delete globalThis[name];
    });
  }

  const demo = createPhoneDemo(content.ru, motionPreference);
  return {
    demo,
    element,
    timers,
    setVisible(isVisible) { observe([{ isIntersecting: isVisible, intersectionRatio: isVisible ? 1 : 0 }]); },
    setHidden(isHidden) { document.hidden = isHidden; documentEvents.get("visibilitychange").forEach((action) => action()); },
    setReducedMotion(isReduced) { motionPreference.matches = isReduced; motionEvents.get("change").forEach((action) => action()); },
    next() {
      assert.equal(timers.size, 1);
      const [id, timer] = timers.entries().next().value;
      timers.delete(id);
      time = timer.deadline;
      timer.action();
    },
    finishReport() {
      for (let index = 0; index < 200; index += 1) {
        if (element("#phone-object").dataset.phase === "report" && !element("#phone-object").classList.contains("is-generating")) return;
        this.next();
      }
      assert.fail("The report did not complete");
    },
  };
}

test("the phone loops through examination, camera capture, recording and a streamed report without input", (context) => {
  const harness = createHarness(context);
  const phone = harness.element("#phone-object");
  assert.equal(phone.dataset.phase, "scan");
  assert.equal(harness.timers.size, 0);
  harness.setVisible(true);
  harness.next();
  assert.equal(phone.dataset.phase, "camera");
  assert.equal(phone.classList.contains("is-capturing"), false);
  harness.next();
  assert.equal(phone.classList.contains("is-capturing"), true);
  harness.next();
  assert.equal(phone.classList.contains("is-capturing"), false);
  assert.equal(phone.classList.contains("is-captured"), true);
  harness.next();
  assert.equal(phone.dataset.phase, "voice");
  harness.next();
  assert.equal(phone.dataset.phase, "report");
  assert.equal(phone.classList.contains("is-waiting"), true);
  assert.equal(phone.classList.contains("is-generating"), true);
  assert.equal(harness.element(".conclusion-title").hidden, true);
  assert.equal(harness.element("#report-conclusion").hidden, true);
  assert.equal(harness.element(".recommendations-title").hidden, true);
  assert.equal(harness.element("#report-recommendations").hidden, true);
  assert.equal(harness.element("#report-description").textContent, "");
  harness.next();
  assert.equal(phone.classList.contains("is-waiting"), false);
  assert.equal(harness.element(".conclusion-title").hidden, true);
  const firstChunk = harness.element("#report-description").textContent;
  assert.ok(firstChunk.length > 0 && firstChunk.length < content.ru.phoneBody.length);
  for (let index = 0; index < 200 && !harness.element("#report-recommendations").textContent; index += 1) {
    assert.equal(phone.classList.contains("is-generating"), true);
    assert.equal(harness.element(".recommendations-title").hidden, true);
    harness.next();
  }
  const firstRecommendationChunk = harness.element("#report-recommendations").textContent;
  assert.ok(firstRecommendationChunk.length > 0 && firstRecommendationChunk.length < content.ru.phoneAdvice.length);
  assert.equal(harness.element("#report-description").textContent, content.ru.phoneBody);
  assert.equal(harness.element("#report-conclusion").textContent, content.ru.phoneResult);
  assert.equal(harness.element(".recommendations-title").hidden, false);
  assert.equal(harness.element("#report-recommendations").hidden, false);
  assert.equal(phone.classList.contains("is-generating"), true);
  harness.finishReport();
  assert.equal(harness.element("#report-description").textContent, content.ru.phoneBody);
  assert.equal(harness.element("#report-conclusion").textContent, content.ru.phoneResult);
  assert.equal(harness.element("#report-recommendations").textContent, content.ru.phoneAdvice);
  assert.equal(harness.element(".conclusion-title").hidden, false);
  assert.equal(harness.element("#report-conclusion").hidden, false);
  harness.next();
  assert.equal(phone.dataset.phase, "scan");
  assert.equal(phone.classList.contains("is-captured"), false);
  assert.equal(harness.element("#report-description").textContent, content.ru.phoneBody);
  assert.equal(harness.element("#report-conclusion").textContent, content.ru.phoneResult);
  assert.equal(harness.element(".conclusion-title").hidden, false);
  assert.equal(harness.element("#report-recommendations").textContent, content.ru.phoneAdvice);
});

test("visibility pauses the cycle and language changes discard unfinished text", (context) => {
  const harness = createHarness(context);
  harness.setVisible(true);
  harness.next();
  harness.next();
  harness.next();
  harness.next();
  harness.next();
  harness.next();
  harness.setVisible(false);
  assert.equal(harness.timers.size, 0);
  harness.demo.setLanguage(content.en);
  assert.equal(harness.timers.size, 0);
  assert.equal(harness.element("#phone-object").dataset.phase, "scan");
  assert.equal(harness.element("#phone-object").classList.contains("is-captured"), false);
  assert.equal(harness.element("#phone-object").classList.contains("is-waiting"), false);
  harness.setVisible(true);
  harness.setHidden(true);
  assert.equal(harness.timers.size, 0);
  harness.setHidden(false);
  harness.finishReport();
  assert.equal(harness.element("#report-description").textContent, content.en.phoneBody);
  assert.equal(harness.element("#report-conclusion").textContent, content.en.phoneResult);
  assert.equal(harness.element("#report-recommendations").textContent, content.en.phoneAdvice);
});

test("reduced motion presents a complete static report and cancels pending animation", (context) => {
  const harness = createHarness(context, true);
  harness.setVisible(true);
  assert.equal(harness.element("#phone-object").dataset.phase, "report");
  assert.equal(harness.element("#phone-object").classList.contains("is-waiting"), false);
  assert.equal(harness.element("#phone-object").classList.contains("is-generating"), false);
  assert.equal(harness.element(".conclusion-title").hidden, false);
  assert.equal(harness.element("#report-conclusion").textContent, content.ru.phoneResult);
  assert.equal(harness.element("#report-recommendations").textContent, content.ru.phoneAdvice);
  assert.equal(harness.element(".recommendations-title").hidden, false);
  assert.equal(harness.timers.size, 0);
  harness.setReducedMotion(false);
  harness.next();
  harness.next();
  harness.next();
  harness.setReducedMotion(true);
  assert.equal(harness.element("#report-description").textContent, content.ru.phoneBody);
  assert.equal(harness.element("#report-recommendations").textContent, content.ru.phoneAdvice);
  assert.equal(harness.timers.size, 0);
});
