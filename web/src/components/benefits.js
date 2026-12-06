import { animateElement } from "../shared/motion.js";

export function createBenefits(onTouchStep) {
  const section = document.querySelector("#advantages");
  const deck = section.querySelector(".benefits-deck");
  const navigation = section.querySelector(".benefits-navigation");
  const panels = [...section.querySelectorAll("[data-benefit-panel]")];
  const tabs = [...section.querySelectorAll("[data-benefit-tab]")];
  let selectedIndex = -1;
  let transition = null;
  let animations = [];
  let touch = null;

  function select(index, isAnimated = true) {
    if (index < 0 || index >= panels.length || index === selectedIndex) return false;
    const previous = panels[selectedIndex];
    const direction = index > selectedIndex ? 1 : -1;
    const isFocusInside = previous?.contains(document.activeElement);
    animations.forEach((animation) => animation.cancel());
    animations = [];
    transition = null;
    selectedIndex = index;
    panels.forEach((panel, panelIndex) => {
      const isActive = panelIndex === index;
      panel.classList.toggle("is-active", isActive);
      panel.inert = !isActive;
      panel.setAttribute("role", "tabpanel");
      panel.setAttribute("aria-labelledby", tabs[panelIndex].id);
      panel.setAttribute("aria-hidden", String(!isActive));
      panel.tabIndex = isActive ? 0 : -1;
      tabs[panelIndex].setAttribute("aria-selected", String(isActive));
      tabs[panelIndex].tabIndex = isActive ? 0 : -1;
    });
    if (isFocusInside) panels[index].focus({ preventScroll: true });
    if (!isAnimated) return true;
    const outgoing = animateElement(previous, [
      { opacity: 1, transform: "translateX(0)", visibility: "visible" },
      { opacity: 0, transform: `translateX(${-direction * 20}px)`, visibility: "visible" },
    ], { duration: 280 });
    const incoming = animateElement(panels[index], [
      { opacity: 0, transform: `translateX(${direction * 20}px)` },
      { opacity: 1, transform: "translateX(0)" },
    ], { duration: 450 });
    animations = [outgoing, incoming].filter(Boolean);
    transition = incoming;
    const finish = () => {
      if (transition !== incoming) return;
      transition = null;
      animations = [];
    };
    incoming?.finished.then(finish, finish);
    return true;
  }

  function canStep(direction) {
    if (!panels[selectedIndex + direction]) return false;
    const bounds = section.getBoundingClientRect();
    if (bounds.top > 3 || bounds.bottom < window.innerHeight * 0.45) return false;
    return direction > 0 ? bounds.bottom <= window.innerHeight + 3 : bounds.top >= -3;
  }

  tabs.forEach((tab, index) => {
    tab.addEventListener("click", () => select(index));
    tab.addEventListener("keydown", (event) => {
      const targets = { ArrowLeft: index - 1, ArrowRight: index + 1, Home: 0, End: tabs.length - 1 };
      if (!(event.key in targets)) return;
      event.preventDefault();
      const target = Math.max(0, Math.min(tabs.length - 1, targets[event.key]));
      select(target);
      tabs[target].focus({ preventScroll: true });
    });
  });

  section.addEventListener("touchstart", (event) => {
    if (event.touches.length !== 1) {
      touch = null;
      return;
    }
    touch = {
      x: event.touches[0].clientX,
      y: event.touches[0].clientY,
      isForwardAvailable: canStep(1),
      isBackwardAvailable: canStep(-1),
      isUsed: false,
    };
  }, { passive: true });
  section.addEventListener("touchmove", (event) => {
    if (!touch || event.touches.length !== 1 || !event.cancelable) return;
    if (touch.isUsed) {
      event.preventDefault();
      return;
    }
    const deltaY = touch.y - event.touches[0].clientY;
    const deltaX = touch.x - event.touches[0].clientX;
    if (Math.abs(deltaY) <= Math.abs(deltaX)) return;
    const direction = Math.sign(deltaY);
    if (!(direction > 0 ? touch.isForwardAvailable : touch.isBackwardAvailable)) return;
    event.preventDefault();
    if (Math.abs(deltaY) < 36) return;
    touch.isUsed = true;
    onTouchStep(direction);
  }, { passive: false });
  section.addEventListener("touchend", () => { touch = null; }, { passive: true });
  section.addEventListener("touchcancel", () => { touch = null; }, { passive: true });

  select(0, false);
  deck.classList.add("is-ready");
  navigation.hidden = false;

  return {
    section,
    isTransitioning: () => transition !== null,
    enter: (direction) => select(direction > 0 ? 0 : panels.length - 1, false),
    step(direction) {
      if (transition || !canStep(direction)) return false;
      return select(selectedIndex + direction);
    },
  };
}
