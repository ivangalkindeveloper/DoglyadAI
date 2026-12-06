import { animateElement, reveal } from "../shared/motion.js";

export function createLanguagePicker(onSelect) {
  const picker = document.querySelector("#language-picker");
  const button = document.querySelector("#language-button");
  const list = document.querySelector("#language-options");
  const label = document.querySelector("#language-value");
  const flag = document.querySelector("#language-flag");
  const options = [...list.querySelectorAll("[data-language]")];

  function setOpen(isOpen, isFocusReturned = false) {
    const isExpanded = button.getAttribute("aria-expanded") === "true";
    if (isExpanded === isOpen) {
      if (!isOpen && isFocusReturned) button.focus({ preventScroll: true });
      return;
    }
    button.setAttribute("aria-expanded", String(isOpen));
    list.inert = !isOpen;
    if (isOpen) {
      list.hidden = false;
      reveal(list, { distance: -8, duration: 260 });
      const selected = options.find((option) => option.getAttribute("aria-selected") === "true") ?? options[0];
      selected.focus({ preventScroll: true });
    } else {
      const animation = animateElement(list, [{ opacity: 1 }, { opacity: 0, transform: "translateY(-8px)" }], { duration: 180 });
      const finish = () => { if (button.getAttribute("aria-expanded") === "false") list.hidden = true; };
      if (animation) animation.finished.then(finish, () => {});
      else finish();
      if (isFocusReturned) button.focus({ preventScroll: true });
    }
  }

  button.addEventListener("click", () => setOpen(button.getAttribute("aria-expanded") !== "true"));
  button.addEventListener("keydown", (event) => {
    if (event.key !== "ArrowDown" && event.key !== "ArrowUp") return;
    event.preventDefault();
    event.stopPropagation();
    setOpen(true);
  });
  options.forEach((option) => {
    option.addEventListener("click", () => {
      onSelect(option.dataset.language);
      setOpen(false, true);
    });
  });
  picker.addEventListener("keydown", (event) => {
    if (button.getAttribute("aria-expanded") !== "true") return;
    if (event.key === "Escape") {
      event.preventDefault();
      event.stopPropagation();
      setOpen(false, true);
      return;
    }
    const index = options.indexOf(document.activeElement);
    if (index < 0 || !["ArrowDown", "ArrowUp", "Home", "End"].includes(event.key)) return;
    event.preventDefault();
    const next = event.key === "Home" ? 0 : event.key === "End" ? options.length - 1 : (index + (event.key === "ArrowDown" ? 1 : -1) + options.length) % options.length;
    options[next].focus({ preventScroll: true });
  });
  picker.addEventListener("focusout", (event) => {
    if (!picker.contains(event.relatedTarget)) setOpen(false);
  });
  document.addEventListener("pointerdown", (event) => {
    if (!picker.contains(event.target)) setOpen(false);
  });
  window.addEventListener("scroll", () => setOpen(false), { passive: true });

  return {
    close() {
      setOpen(false);
    },
    setLanguage(language) {
      label.textContent = language.toUpperCase();
      options.forEach((option) => {
        const isSelected = option.dataset.language === language;
        option.setAttribute("aria-selected", String(isSelected));
        option.tabIndex = isSelected ? 0 : -1;
        if (isSelected) flag.setAttribute("src", option.querySelector(".language-flag").getAttribute("src"));
      });
    },
  };
}
