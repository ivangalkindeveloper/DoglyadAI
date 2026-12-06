import { createPointerMotion } from "./pointer-motion.js";

export function createPhoneMotion(stage, phone, motionPreference, mascot, stars) {
  function reset() {
    phone.style.removeProperty("--rotate-x");
    phone.style.removeProperty("--rotate-y");
    mascot?.style.removeProperty("--mascot-x");
    mascot?.style.removeProperty("--mascot-y");
    stars?.style.removeProperty("--stars-x");
    stars?.style.removeProperty("--stars-y");
  }

  return createPointerMotion(motionPreference, (x, y) => {
    const bounds = stage.getBoundingClientRect();
    if (stage.closest("[hidden]") || bounds.width <= 0 || bounds.height <= 0 || bounds.bottom <= 0 || bounds.top >= window.innerHeight) {
      reset();
      return;
    }
    phone.style.setProperty("--rotate-x", `${-4 - y * 12}deg`);
    phone.style.setProperty("--rotate-y", `${-16 + x * 20}deg`);
    mascot?.style.setProperty("--mascot-x", `${x * 12}px`);
    mascot?.style.setProperty("--mascot-y", `${y * 10}px`);
    stars?.style.setProperty("--stars-x", `${x * 20}px`);
    stars?.style.setProperty("--stars-y", `${y * 16}px`);
  }, reset);
}
