import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { content } from "../src/data/content.js";
import { pricingPlans } from "../src/data/pricing-data.js";
import { createPricing, formatPlanPrice } from "../src/components/pricing.js";

const configuration = (name) => JSON.parse(readFileSync(new URL(`../../backend/main/config/production/${name}.json`, import.meta.url), "utf8"));

test("published prices, quotas and features match the production subscriptions", () => {
  const billing = configuration("billing");
  const application = configuration("application");
  const models = configuration("ultrasound_examination_neural_models");
  assert.deepEqual(pricingPlans.map((plan) => plan.id), ["base", "pro"]);
  for (const plan of pricingPlans) {
    const tier = billing.find((item) => item.id === plan.id);
    assert.equal(plan.requestCountPerDay, application.entitlements[plan.id].requestCountPerDay);
    assert.deepEqual(plan.features, Object.entries(application.entitlements[plan.id]).filter(([, value]) => value === "Available").map(([key]) => key));
    assert.deepEqual(plan.models, models.filter((model) => model.accessibility === "available" && (model.entitlement === "base" || plan.id === "pro")).map((model) => model.id));
    for (const product of tier.products) {
      const actual = plan.products.find((item) => item.period === product.period).prices.find((price) => price.currency === "RUB");
      assert.equal(actual.amountMinor, product.price.amountMinor);
      assert.equal(actual.oldAmountMinor, product.price.oldAmountMinor);
      assert.ok(actual.oldAmountMinor > actual.amountMinor);
      assert.equal(actual.currency, product.price.currencyIso2Code);
    }
  }
});

test("annual prices show the complete payment instead of a monthly equivalent", () => {
  assert.equal(formatPlanPrice(pricingPlans[0], "monthly", "ru"), "399\u00a0₽");
  assert.equal(formatPlanPrice(pricingPlans[1], "monthly", "ru"), "799\u00a0₽");
  assert.equal(formatPlanPrice(pricingPlans[0], "annual", "ru"), "4\u00a0299\u00a0₽");
  assert.equal(formatPlanPrice(pricingPlans[1], "annual", "en"), "$108");
  assert.equal(formatPlanPrice(pricingPlans[1], "annual", "ru", true), "11\u00a0199\u00a0₽");
});

test("English current and old prices match the approved USD amounts for every plan and period", () => {
  const expected = {
    base: { weekly: ["$2", "$3"], monthly: ["$5", "$7"], sixMonth: ["$28", "$36"], annual: ["$54", "$70"] },
    pro: { weekly: ["$3", "$4"], monthly: ["$10", "$13"], sixMonth: ["$57", "$74"], annual: ["$108", "$140"] },
  };
  for (const plan of pricingPlans) {
    for (const [period, [price, oldPrice]] of Object.entries(expected[plan.id])) {
      assert.equal(formatPlanPrice(plan, period, "en"), price);
      assert.equal(formatPlanPrice(plan, period, "en", true), oldPrice);
    }
  }
});

test("changing period updates both plans and retains the period when the language changes", (context) => {
  function element(dataset = {}) {
    const events = {};
    const attributes = {};
    return {
      dataset,
      textContent: "",
      addEventListener(name, callback) { events[name] = callback; },
      setAttribute(name, value) { attributes[name] = value; },
      getAttribute(name) { return attributes[name]; },
      focus() { globalThis.document.activeElement = this; },
      emit(name, event = {}) { events[name]?.({ preventDefault() {}, ...event }); },
    };
  }
  const buttons = ["weekly", "monthly", "sixMonth", "annual"].map((pricingPeriod) => element({ pricingPeriod }));
  const cards = pricingPlans.map((plan) => {
    const card = element({ pricingPlan: plan.id });
    const fields = Object.fromEntries(["[data-price]", "[data-price-old-amount]", "[data-price-amount]", "[data-price-period]", "[data-pricing-limit]"].map((name) => [name, element()]));
    card.querySelector = (name) => fields[name];
    return card;
  });
  const original = Object.getOwnPropertyDescriptor(globalThis, "document");
  Object.defineProperty(globalThis, "document", { configurable: true, value: { querySelectorAll: (selector) => selector === "[data-pricing-period]" ? buttons : cards } });
  context.after(() => {
    if (original) Object.defineProperty(globalThis, "document", original);
    else delete globalThis.document;
  });
  const controller = createPricing();
  controller.setLanguage("ru", content.ru);
  assert.equal(cards[0].querySelector("[data-price-old-amount]").textContent, "199\u00a0₽");
  assert.equal(cards[1].querySelector("[data-price-old-amount]").textContent, "299\u00a0₽");
  assert.equal(cards[0].querySelector("[data-price-amount]").textContent, "149\u00a0₽");
  assert.equal(cards[1].querySelector("[data-price-amount]").textContent, "249\u00a0₽");
  assert.equal(cards[0].querySelector("[data-pricing-limit]").textContent, "До 15 генераций в день");
  assert.equal(cards[1].querySelector("[data-pricing-limit]").textContent, "До 40 генераций в день");
  buttons[3].emit("click");
  assert.equal(buttons[3].getAttribute("aria-checked"), "true");
  assert.equal(buttons[1].tabIndex, -1);
  assert.equal(cards[0].querySelector("[data-price-old-amount]").textContent, "5\u00a0599\u00a0₽");
  assert.equal(cards[1].querySelector("[data-price-old-amount]").textContent, "11\u00a0199\u00a0₽");
  assert.equal(cards[0].querySelector("[data-price-amount]").textContent, "4\u00a0299\u00a0₽");
  assert.equal(cards[1].querySelector("[data-price-period]").textContent, "/ год");
  controller.setLanguage("en", content.en);
  assert.equal(cards[0].querySelector("[data-price-old-amount]").textContent, "$70");
  assert.equal(cards[1].querySelector("[data-price-old-amount]").textContent, "$140");
  assert.equal(cards[0].querySelector("[data-price-amount]").textContent, "$54");
  assert.equal(cards[1].querySelector("[data-price-amount]").textContent, "$108");
  assert.equal(cards[1].querySelector("[data-price-period]").textContent, "/ year");
  controller.setLanguage("ru", content.ru);
  assert.equal(buttons[3].getAttribute("aria-checked"), "true");
  assert.equal(cards[1].querySelector("[data-price-old-amount]").textContent, "11\u00a0199\u00a0₽");
  assert.equal(cards[1].querySelector("[data-price-amount]").textContent, "8\u00a0599\u00a0₽");
  assert.equal(cards[1].querySelector("[data-price-period]").textContent, "/ год");
  controller.setLanguage("en", content.en);
  buttons[3].emit("keydown", { key: "Home" });
  assert.equal(document.activeElement, buttons[0]);
  assert.equal(cards[0].querySelector("[data-price-old-amount]").textContent, "$3");
  assert.equal(cards[1].querySelector("[data-price-old-amount]").textContent, "$4");
  assert.equal(cards[0].querySelector("[data-price-amount]").textContent, "$2");
  assert.equal(cards[1].querySelector("[data-price-amount]").textContent, "$3");
});
