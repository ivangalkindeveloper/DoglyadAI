export function createPhoneMotion(stage, phone, motionPreference, mascot) {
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
  }

  stage.addEventListener("pointermove", (event) => {
    if (event.pointerType !== "mouse" || motionPreference.matches || !pointerPreference.matches) return;
    pointerPosition = { x: event.clientX, y: event.clientY };
    if (pointerFrame !== undefined) return;
    pointerFrame = window.requestAnimationFrame(() => {
      pointerFrame = undefined;
      const bounds = stage.getBoundingClientRect();
      const x = Math.max(-0.5, Math.min(0.5, (pointerPosition.x - bounds.left) / bounds.width - 0.5));
      const y = Math.max(-0.5, Math.min(0.5, (pointerPosition.y - bounds.top) / bounds.height - 0.5));
      phone.style.setProperty("--rotate-x", `${-4 - y * 12}deg`);
      phone.style.setProperty("--rotate-y", `${-16 + x * 20}deg`);
      mascot?.style.setProperty("--mascot-x", `${x * 12}px`);
      mascot?.style.setProperty("--mascot-y", `${y * 10}px`);
    });
  });
  stage.addEventListener("pointerleave", reset);
  motionPreference.addEventListener("change", reset);
  return { reset };
}
