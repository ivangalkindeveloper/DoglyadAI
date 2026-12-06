export function createPointerMotion(motionPreference, onMove, onReset) {
  const pointerPreference = window.matchMedia("(hover: hover) and (pointer: fine)");
  let pointerFrame;
  let pointerPosition;

  function reset() {
    window.cancelAnimationFrame(pointerFrame);
    pointerFrame = undefined;
    onReset();
  }

  document.addEventListener("pointermove", (event) => {
    if (event.pointerType !== "mouse" || document.hidden || motionPreference.matches || !pointerPreference.matches) return;
    pointerPosition = { x: event.clientX, y: event.clientY };
    if (pointerFrame !== undefined) return;
    pointerFrame = window.requestAnimationFrame(() => {
      pointerFrame = undefined;
      const x = Math.max(-0.5, Math.min(0.5, pointerPosition.x / window.innerWidth - 0.5));
      const y = Math.max(-0.5, Math.min(0.5, pointerPosition.y / window.innerHeight - 0.5));
      onMove(x, y);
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
