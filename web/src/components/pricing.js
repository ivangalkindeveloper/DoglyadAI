import { pricingPlans } from "../data/pricing-data.js";
import { reveal } from "../shared/motion.js";

export function formatPlanPrice(plan, period, language, isOld = false) {
  const product = plan.products.find((item) => item.period === period);
  const currency = language === "ru" ? "RUB" : "USD";
  const price = product.prices.find((item) => item.currency === currency);
  return new Intl.NumberFormat(language === "ru" ? "ru-RU" : "en-US", {
    style: "currency",
    currency,
    maximumFractionDigits: 0,
  }).format((isOld ? price.oldAmountMinor : price.amountMinor) / 100);
}

export function createPricing() {
  const buttons = [...document.querySelectorAll("[data-pricing-period]")];
  const cards = [...document.querySelectorAll("[data-pricing-plan]")];
  let period = "weekly";
  let language = "ru";
  let copy;

  function render(isAnimated = false) {
    buttons.forEach((button) => {
      const isSelected = button.dataset.pricingPeriod === period;
      button.setAttribute("aria-checked", String(isSelected));
      button.tabIndex = isSelected ? 0 : -1;
    });
    cards.forEach((card) => {
      const plan = pricingPlans.find((item) => item.id === card.dataset.pricingPlan);
      const price = card.querySelector("[data-price]");
      card.querySelector("[data-price-old-amount]").textContent = formatPlanPrice(plan, period, language, true);
      card.querySelector("[data-price-amount]").textContent = formatPlanPrice(plan, period, language);
      card.querySelector("[data-price-period]").textContent = copy[`pricingPer${period[0].toUpperCase()}${period.slice(1)}`];
      card.querySelector("[data-pricing-limit]").textContent = copy.pricingDailyLimit.replace("{count}", plan.requestCountPerDay);
      if (isAnimated) reveal(price, { distance: 6, duration: 280 });
    });
  }

  function select(button) {
    if (period === button.dataset.pricingPeriod) return;
    period = button.dataset.pricingPeriod;
    render(true);
  }

  buttons.forEach((button, index) => {
    button.addEventListener("click", () => select(button));
    button.addEventListener("keydown", (event) => {
      if (!["ArrowLeft", "ArrowRight", "Home", "End"].includes(event.key)) return;
      event.preventDefault();
      const next = event.key === "Home" ? 0 : event.key === "End" ? buttons.length - 1 : (index + (event.key === "ArrowRight" ? 1 : -1) + buttons.length) % buttons.length;
      select(buttons[next]);
      buttons[next].focus({ preventScroll: true });
    });
  });

  return {
    setLanguage(nextLanguage, nextCopy) {
      language = nextLanguage;
      copy = nextCopy;
      render();
    },
  };
}
