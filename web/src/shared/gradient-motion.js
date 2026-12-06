import { createPointerMotion } from "./pointer-motion.js";

export function initializeGradientMotion(motionPreference) {
  const surface = document.querySelector("#main");
  return createPointerMotion(motionPreference, (x, y) => {
    surface.style.setProperty("--gradient-x", `${x * 28}px`);
    surface.style.setProperty("--gradient-y", `${y * 24}px`);
  }, () => {
    surface.style.removeProperty("--gradient-x");
    surface.style.removeProperty("--gradient-y");
  });
}
