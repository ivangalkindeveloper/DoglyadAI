import { reveal } from "../shared/motion.js";

export function initializeFeatureTabs() {
  initializeTabs("feature");
}

export function localizeFeatureScreens(language) {
  document.querySelectorAll("[data-feature-screen]").forEach((image) => {
    image.src = `assets/screens/${language === "en" ? "en/" : ""}${image.dataset.featureScreen}.png`;
    image.lang = language;
  });
}

export function initializeIntegrationTabs() {
  initializeTabs("integration");
}

export function initializeModelTabs() {
  initializeTabs("model");
}

function initializeTabs(group) {
  const tabs = [...document.querySelectorAll(`[data-${group}-tab]`)];
  const panels = [...document.querySelectorAll(`[data-${group}-panel]`)];

  function displayPanel(panel, isSelected, isAnimated = false) {
    panel.hidden = !isSelected;
    panel.inert = !isSelected;
    panel.tabIndex = isSelected ? 0 : -1;
    panel.setAttribute("aria-hidden", String(!isSelected));
    if (isSelected && isAnimated) reveal(panel, { distance: 10 });
  }

  function select(tab) {
    if (tab.getAttribute("aria-selected") === "true") return;
    tabs.forEach((item) => {
      const isSelected = item === tab;
      item.setAttribute("aria-selected", String(isSelected));
      item.tabIndex = isSelected ? 0 : -1;
    });
    panels.forEach((panel) => {
      displayPanel(panel, panel.dataset[`${group}Panel`] === tab.dataset[`${group}Tab`], true);
    });
  }

  panels.forEach((panel) => displayPanel(panel, !panel.hidden));
  tabs.forEach((tab, index) => {
    tab.addEventListener("click", () => select(tab));
    tab.addEventListener("keydown", (event) => {
      if (!["ArrowLeft", "ArrowRight", "Home", "End"].includes(event.key)) return;
      event.preventDefault();
      const next = event.key === "Home" ? 0 : event.key === "End" ? tabs.length - 1 : (index + (event.key === "ArrowRight" ? 1 : -1) + tabs.length) % tabs.length;
      select(tabs[next]);
      tabs[next].focus({ preventScroll: true });
    });
  });
}
