export function resolveLanguage(parameter, storedLanguage) {
  const languages = ["ru", "en"];
  if (languages.includes(parameter)) return parameter;
  return languages.includes(storedLanguage) ? storedLanguage : "ru";
}

export function getPageTarget(sections, scrollTop, viewportHeight, direction) {
  const tolerance = 3;
  const currentIndex = sections.findLastIndex((section) => section.top <= scrollTop + tolerance);
  const index = Math.max(0, currentIndex);
  const current = sections[index];
  if (!current) return scrollTop;

  const lastScreen = Math.max(current.top, current.bottom - viewportHeight);
  if (direction > 0) {
    if (scrollTop < lastScreen - tolerance) {
      return Math.min(scrollTop + viewportHeight * 0.85, lastScreen);
    }
    return sections[index + 1]?.top ?? lastScreen;
  }
  if (scrollTop > current.top + tolerance) {
    return Math.max(current.top, scrollTop - viewportHeight * 0.85);
  }
  const previous = sections[index - 1];
  return previous ? Math.max(previous.top, previous.bottom - viewportHeight) : current.top;
}

export function createWheelGesture() {
  let total = 0;
  let lastEventTime = -Infinity;
  let lastStepTime = -Infinity;
  let lastDelta = 0;
  let isUsed = false;

  return function getStep(delta, time, isLocked) {
    const isNewGesture = time - lastEventTime > 180;
    const isReversed = Math.sign(delta) !== Math.sign(lastDelta) && Math.abs(delta) >= 18;
    const isRepeatedWheel = time - lastStepTime > 750 && Math.abs(delta) >= 40 && Math.abs(delta) >= Math.abs(lastDelta) * 0.9;
    if (isNewGesture || isReversed || isRepeatedWheel) {
      total = 0;
      isUsed = false;
    }
    lastEventTime = time;
    lastDelta = delta;
    if (isUsed || isLocked) return 0;
    total += delta;
    if (Math.abs(total) < 18) return 0;
    isUsed = true;
    lastStepTime = time;
    return Math.sign(total);
  };
}
