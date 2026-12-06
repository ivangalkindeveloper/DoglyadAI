export function createPhoneMotion(stage, phone, motionPreference, mascot, stars) {
  const pointerPreference = window.matchMedia("(hover: hover) and (pointer: fine)");
  let pointerFrame;
  let pointerPosition;

  function reset() {
    window.cancelAnimationFrame(pointerFrame);
    pointerFrame = undefined;
    phone.style.removeProperty("--rotate-x");
    phone.style.removeProperty("--rotate-y");
    mascot?.style.removeProperty("--mascot-x");
    mascot?.style.removeProperty("--mascot-y");
    stars?.style.removeProperty("--stars-x");
    stars?.style.removeProperty("--stars-y");
  }

  document.addEventListener("pointermove", (event) => {
    if (event.pointerType !== "mouse" || document.hidden || motionPreference.matches || !pointerPreference.matches) return;
    pointerPosition = { x: event.clientX, y: event.clientY };
    if (pointerFrame !== undefined) return;
    pointerFrame = window.requestAnimationFrame(() => {
      pointerFrame = undefined;
      const bounds = stage.getBoundingClientRect();
      if (stage.closest("[hidden]") || bounds.width <= 0 || bounds.height <= 0 || bounds.bottom <= 0 || bounds.top >= window.innerHeight) {
        reset();
        return;
      }
      const x = Math.max(-0.5, Math.min(0.5, pointerPosition.x / window.innerWidth - 0.5));
      const y = Math.max(-0.5, Math.min(0.5, pointerPosition.y / window.innerHeight - 0.5));
      phone.style.setProperty("--rotate-x", `${-4 - y * 12}deg`);
      phone.style.setProperty("--rotate-y", `${-16 + x * 20}deg`);
      mascot?.style.setProperty("--mascot-x", `${x * 12}px`);
      mascot?.style.setProperty("--mascot-y", `${y * 10}px`);
      stars?.style.setProperty("--stars-x", `${x * 20}px`);
      stars?.style.setProperty("--stars-y", `${y * 16}px`);
    });
  }, { capture: true, passive: true });
  document.documentElement.addEventListener("pointerleave", reset);
  document.addEventListener("visibilitychange", () => {
    if (document.hidden) reset();
  });
  window.addEventListener("blur", reset);
  motionPreference.addEventListener("change", reset);
  pointerPreference.addEventListener("change", reset);
  return { reset };
}
