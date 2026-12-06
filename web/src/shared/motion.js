const animations = new WeakMap();
const activeAnimations = new Set();

export function animateElement(element, keyframes, options = {}) {
  animations.get(element)?.cancel();
  if (!element?.animate || window.matchMedia?.("(prefers-reduced-motion: reduce)").matches) return null;
  const animation = element.animate(keyframes, {
    duration: 350,
    easing: "cubic-bezier(0.22, 1, 0.36, 1)",
    ...options,
  });
  animations.set(element, animation);
  activeAnimations.add(animation);
  const release = () => {
    activeAnimations.delete(animation);
    if (animations.get(element) === animation) animations.delete(element);
  };
  animation.finished.then(release, release);
  return animation;
}

export function reveal(element, options = {}) {
  const { distance = 16, ...timing } = options;
  return animateElement(element, [
    { opacity: 0, transform: `translateY(${distance}px)` },
    { opacity: 1, transform: "translateY(0)" },
  ], timing);
}

export function initializeSectionMotion(motionPreference) {
  if (!("IntersectionObserver" in window)) return;
  const targets = document.querySelectorAll(".page:not(.hero-page) .section-title, .advantage-card, .feature-workspace, .integration-workspace, .model-card, .section-selector, .pricing-card, .section-note, .download-card, .site-footer");
  const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
      if (!entry.isIntersecting) return;
      const siblings = [...entry.target.parentElement.children];
      const delay = entry.target.matches(".advantage-card, .model-card, .pricing-card") ? siblings.indexOf(entry.target) % 4 * 65 : 0;
      reveal(entry.target, { distance: 24, duration: 600, delay, fill: "backwards" });
      observer.unobserve(entry.target);
    });
  }, { threshold: 0.12 });
  targets.forEach((element) => observer.observe(element));
  motionPreference.addEventListener("change", () => {
    if (motionPreference.matches) activeAnimations.forEach((animation) => animation.finish());
  });
}
