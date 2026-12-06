import { content } from "./data/content.js";
import { storeLinks } from "./config.js";
import { resolveLanguage, getPageTarget, createWheelGesture } from "./shared/navigation.js";
import { createPhoneDemo } from "./components/phone.js";
import { createPhoneMotion } from "./shared/phone-motion.js";
import { initializeGradientMotion } from "./shared/gradient-motion.js";
import { createLegalDialog } from "./components/legal.js";
import { initializeCarousels } from "./components/carousel.js";
import { createLanguagePicker } from "./components/language.js";
import { initializeFeatureTabs, localizeFeatureScreens, initializeIntegrationTabs, initializeModelTabs } from "./components/features.js";
import { createPricing } from "./components/pricing.js";
import { createBenefits } from "./components/benefits.js";
import { animateElement, reveal, initializeSectionMotion } from "./shared/motion.js";

const pages = [...document.querySelectorAll("[data-page]")];
const navigation = document.querySelector("#navigation");
const menuButton = document.querySelector(".menu-toggle");
const mobileLayout = window.matchMedia("(max-width: 960px)");
const motionPreference = window.matchMedia("(prefers-reduced-motion: reduce)");
const storageKey = "doglyad-lang";
const getWheelStep = createWheelGesture();
const legalDialog = createLegalDialog();
let language = "ru";
let scrollFrame;
let scrollUnlockTime = 0;
let isUserInteracted = false;
let previousPage = pages[0];

function readStoredLanguage() {
  try {
    return window.localStorage.getItem(storageKey);
  } catch {
    return null;
  }
}

function getSections() {
  return pages.map((page) => {
    const bounds = page.getBoundingClientRect();
    return { top: bounds.top + window.scrollY, bottom: bounds.bottom + window.scrollY };
  });
}

function getCurrentPage() {
  return pages.findLast((page) => page.getBoundingClientRect().top <= window.innerHeight * 0.45) ?? pages[0];
}

function setMenu(isOpen) {
  const isExpanded = menuButton.getAttribute("aria-expanded") === "true";
  menuButton.setAttribute("aria-expanded", String(isOpen));
  menuButton.setAttribute("aria-label", content[language][isOpen ? "closeMenu" : "openMenu"]);
  menuButton.querySelector(".icon").className = isOpen ? "icon icon-close" : "icon icon-menu";
  if (!mobileLayout.matches) {
    navigation.classList.remove("is-open");
    navigation.inert = false;
    return;
  }
  if (isExpanded === isOpen) return;
  navigation.inert = !isOpen;
  if (isOpen) {
    navigation.classList.add("is-open");
    reveal(navigation, { distance: -8, duration: 280 });
  } else {
    const animation = animateElement(navigation, [{ opacity: 1 }, { opacity: 0, transform: "translateY(-8px)" }], { duration: 180 });
    const finish = () => { if (menuButton.getAttribute("aria-expanded") === "false") navigation.classList.remove("is-open"); };
    if (animation) animation.finished.then(finish, () => {});
    else finish();
  }
}

function updateNavigation() {
  scrollFrame = undefined;
  const currentPage = getCurrentPage();
  if (currentPage !== previousPage && currentPage === benefits.section) {
    benefits.enter(pages.indexOf(currentPage) > pages.indexOf(previousPage) ? 1 : -1);
  }
  previousPage = currentPage;
  const currentId = currentPage.id;
  document.querySelectorAll(".navigation a, [data-page-link]").forEach((link) => {
    if (link.hash === `#${currentId}`) {
      link.setAttribute("aria-current", "location");
    } else {
      link.removeAttribute("aria-current");
    }
  });
}

function scrollToPosition(top, isImmediate = false) {
  const isAnimated = !isImmediate && !motionPreference.matches;
  document.documentElement.classList.add("is-paging");
  const maximum = Math.max(0, document.documentElement.scrollHeight - window.innerHeight);
  scrollUnlockTime = performance.now() + (isAnimated ? 700 : 0);
  window.scrollTo({ top: Math.min(maximum, Math.max(0, top)), behavior: isAnimated ? "smooth" : "instant" });
}

function stepPage(direction) {
  if (performance.now() < scrollUnlockTime || benefits.isTransitioning()) return;
  if (getCurrentPage() === benefits.section && benefits.step(direction)) {
    const bounds = benefits.section.getBoundingClientRect();
    const top = bounds.top + window.scrollY;
    const target = direction > 0 ? top : Math.max(top, bounds.bottom + window.scrollY - window.innerHeight);
    if (Math.abs(target - window.scrollY) > 3) scrollToPosition(target, true);
    return;
  }
  const sections = getSections();
  const target = getPageTarget(sections, window.scrollY, window.innerHeight, direction);
  const benefitsBounds = sections[pages.indexOf(benefits.section)];
  if (getCurrentPage() !== benefits.section && target >= benefitsBounds.top && target < benefitsBounds.bottom) benefits.enter(direction);
  scrollToPosition(target);
}

function applyLanguage(nextLanguage, isRemembered = false) {
  const current = getCurrentPage();
  const bounds = current.getBoundingClientRect();
  const offset = Math.max(0, -bounds.top);
  const scrollFraction = offset / Math.max(1, bounds.height - window.innerHeight);
  language = nextLanguage;
  const copy = content[language];
  document.documentElement.lang = language;
  document.title = copy.pageTitle;
  document.querySelector('meta[name="description"]').content = copy.pageDescription;
  document.querySelector('meta[property="og:title"]').content = copy.pageTitle;
  document.querySelector('meta[property="og:description"]').content = copy.pageDescription;
  document.querySelector('meta[property="og:locale"]').content = language === "ru" ? "ru_RU" : "en_US";
  document.querySelectorAll("[data-copy]").forEach((element) => {
    element.textContent = copy[element.dataset.copy];
  });
  document.querySelectorAll("[data-label]").forEach((element) => {
    element.setAttribute("aria-label", copy[element.dataset.label]);
  });
  document.querySelectorAll("[data-alt]").forEach((element) => {
    element.alt = copy[element.dataset.alt];
  });
  localizeFeatureScreens(language);
  languagePicker.setLanguage(language);
  legalDialog.setLanguage(language, copy);
  pricing.setLanguage(language, copy);
  setMenu(false);
  phoneDemo.setLanguage(copy);
  if (isRemembered) {
    reveal(current.querySelector(".container"), { distance: 8, duration: 320 });
    reveal(document.querySelector(".brand"), { distance: 0, duration: 260 });
    try {
      window.localStorage.setItem(storageKey, language);
    } catch {}
    const url = new URL(window.location.href);
    url.searchParams.set("lang", language);
    window.history.replaceState(null, "", url);
    const nextBounds = current.getBoundingClientRect();
    const top = nextBounds.top + window.scrollY + scrollFraction * Math.max(0, nextBounds.height - window.innerHeight);
    scrollToPosition(top, true);
  }
  updateNavigation();
}

const phoneDemo = createPhoneDemo(content.ru, motionPreference);
document.querySelectorAll(".feature-phone").forEach((stage) => {
  createPhoneMotion(stage, stage.querySelector(".phone-object"), motionPreference);
});
const languagePicker = createLanguagePicker((nextLanguage) => applyLanguage(nextLanguage, true));
const pricing = createPricing();
const benefits = createBenefits(stepPage);
initializeCarousels(motionPreference);
initializeFeatureTabs();
initializeIntegrationTabs();
initializeModelTabs();
initializeSectionMotion(motionPreference);
initializeGradientMotion(motionPreference);
applyLanguage(resolveLanguage(new URLSearchParams(location.search).get("lang"), readStoredLanguage()));
document.querySelector("#current-year").textContent = String(new Date().getFullYear());
document.querySelectorAll("[data-store]").forEach((link) => {
  link.href = storeLinks[link.dataset.store];
});

navigation.classList.add("is-collapsible");
menuButton.hidden = false;
menuButton.addEventListener("click", () => {
  languagePicker.close();
  setMenu(menuButton.getAttribute("aria-expanded") !== "true");
});
mobileLayout.addEventListener("change", () => setMenu(false));

document.querySelectorAll('a[href^="#"]').forEach((link) => {
  link.addEventListener("click", (event) => {
    const target = document.getElementById(link.hash.slice(1));
    if (!target?.hasAttribute("data-page")) return;
    event.preventDefault();
    isUserInteracted = true;
    setMenu(false);
    if (window.location.hash !== link.hash) window.history.pushState(null, "", link.hash);
    scrollToPosition(target.getBoundingClientRect().top + window.scrollY);
    if (link.closest("#navigation") && mobileLayout.matches) menuButton.focus({ preventScroll: true });
  });
});

window.addEventListener("wheel", (event) => {
  if (legalDialog.isOpen()) return;
  if (event.ctrlKey || event.metaKey || Math.abs(event.deltaX) >= Math.abs(event.deltaY)) return;
  if (event.shiftKey && event.target.closest?.(".horizontal-cards")) return;
  if (event.target.closest?.("textarea, select, [contenteditable='true']")) return;
  if (!event.cancelable) return;
  event.preventDefault();
  if (event.target.closest?.("#language-picker")) return;
  languagePicker.close();
  isUserInteracted = true;
  const now = performance.now();
  const multiplier = event.deltaMode === 1 ? 16 : event.deltaMode === 2 ? window.innerHeight : 1;
  const direction = getWheelStep(event.deltaY * multiplier, now, now < scrollUnlockTime || benefits.isTransitioning());
  if (!direction) return;
  setMenu(false);
  stepPage(direction);
}, { passive: false });

document.addEventListener("keydown", (event) => {
  if (event.defaultPrevented || legalDialog.isOpen()) return;
  if (event.key === "Escape" && navigation.classList.contains("is-open")) {
    setMenu(false);
    menuButton.focus();
    return;
  }
  if (event.ctrlKey || event.metaKey || event.altKey || event.target.closest("a, button, input, textarea, select, [contenteditable='true']")) return;
  const keys = ["PageDown", "PageUp", "Home", "End", " "];
  if (!keys.includes(event.key)) return;
  event.preventDefault();
  isUserInteracted = true;
  if (event.key === "Home") {
    scrollToPosition(0);
  } else if (event.key === "End") {
    scrollToPosition(document.documentElement.scrollHeight - window.innerHeight);
  } else {
    const direction = event.key === "PageUp" || (event.key === " " && event.shiftKey) ? -1 : 1;
    stepPage(direction);
  }
});

window.addEventListener("touchstart", () => {
  isUserInteracted = true;
  if (!legalDialog.isOpen()) document.documentElement.classList.remove("is-paging");
}, { passive: true });
window.addEventListener("scroll", () => {
  if (scrollFrame === undefined) scrollFrame = window.requestAnimationFrame(updateNavigation);
}, { passive: true });
window.addEventListener("scrollend", () => { scrollUnlockTime = performance.now(); });
window.addEventListener("resize", updateNavigation);
window.addEventListener("popstate", () => {
  applyLanguage(resolveLanguage(new URLSearchParams(location.search).get("lang"), readStoredLanguage()));
  const target = document.getElementById(location.hash.slice(1)) ?? pages[0];
  scrollToPosition(target.getBoundingClientRect().top + window.scrollY, true);
});
document.fonts.ready.then(() => {
  if (isUserInteracted || !location.hash) return;
  const target = document.getElementById(location.hash.slice(1));
  if (target?.hasAttribute("data-page")) scrollToPosition(target.getBoundingClientRect().top + window.scrollY, true);
});
