import { legalDocuments } from "../config.js";
import { legalContent } from "../data/legal-content.js";
import { animateElement, reveal } from "../shared/motion.js";

export function createLegalDialog() {
  const dialog = document.querySelector("#legal-dialog");
  const body = document.querySelector("#legal-document");
  const title = document.querySelector("#legal-title");
  let language = "ru";
  let copy;
  let scrollPosition = 0;
  let closingAnimation;

  function localizeBrand(node) {
    if (node.nodeType === 3) {
      node.textContent = node.textContent.replace(/(?<![\p{L}\d/_.-])(?:Doglyad\s?AI|Догляд\s?AI)(?![\p{L}\d_.-])/gu, copy.brandName);
    } else {
      node.childNodes.forEach(localizeBrand);
    }
  }

  function render(kind) {
    const source = new DOMParser().parseFromString(legalContent[kind], "text/html");
    const section = source.getElementById(`content-${language}`);
    title.textContent = copy[kind];
    body.lang = language;
    body.scrollTop = 0;
    if (!section) {
      body.textContent = copy.legalUnavailable;
      return;
    }
    body.replaceChildren(...[...section.childNodes].map((node) => document.importNode(node, true)));
    body.childNodes.forEach(localizeBrand);
    body.querySelectorAll("a[href]").forEach((link) => {
      const url = new URL(link.getAttribute("href"), new URL(legalDocuments[kind], document.baseURI));
      const nextKind = Object.keys(legalDocuments).find((key) => {
        const target = new URL(legalDocuments[key], document.baseURI);
        return target.origin === url.origin && target.pathname === url.pathname.replace(/index\.html$/, "");
      });
      link.href = url.href;
      if (nextKind) link.dataset.legalTarget = nextKind;
    });
    if (dialog.open) reveal(body, { distance: 8, duration: 280 });
  }

  function close() {
    if (!dialog.open || closingAnimation) return;
    closingAnimation = animateElement(dialog, [
      { opacity: 1, transform: "translateY(0) scale(1)" },
      { opacity: 0, transform: "translateY(20px) scale(0.98)" },
    ], { duration: 220 });
    if (!closingAnimation) {
      dialog.close();
      return;
    }
    dialog.classList.add("is-closing");
    const animation = closingAnimation;
    animation.finished.then(() => {
      if (closingAnimation === animation) dialog.close();
    }, () => {});
  }

  document.querySelectorAll("[data-legal]").forEach((button) => {
    button.addEventListener("click", () => {
      const kind = button.dataset.legal;
      render(kind);
      scrollPosition = window.scrollY;
      dialog.showModal();
      document.documentElement.classList.add("is-dialog-open");
      animateElement(dialog, [
        { opacity: 0, transform: "translateY(24px) scale(0.97)" },
        { opacity: 1, transform: "translateY(0) scale(1)" },
      ], { duration: 400 });
    });
  });
  document.querySelector("#close-legal").addEventListener("click", close);
  dialog.addEventListener("cancel", (event) => {
    event.preventDefault();
    close();
  });
  dialog.addEventListener("click", (event) => {
    if (event.target !== dialog) return;
    const bounds = dialog.getBoundingClientRect();
    const isOutside = event.clientX < bounds.left || event.clientX > bounds.right || event.clientY < bounds.top || event.clientY > bounds.bottom;
    if (isOutside) close();
  });
  dialog.addEventListener("close", () => {
    closingAnimation?.cancel();
    closingAnimation = undefined;
    dialog.classList.remove("is-closing");
    document.documentElement.classList.remove("is-dialog-open");
    window.scrollTo({ top: scrollPosition, behavior: "instant" });
    body.replaceChildren();
  });
  body.addEventListener("click", (event) => {
    if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey || event.button > 0) return;
    const link = event.target.closest("[data-legal-target]");
    if (!link || !body.contains(link)) return;
    event.preventDefault();
    render(link.dataset.legalTarget);
    body.focus({ preventScroll: true });
  });

  return {
    isOpen() {
      return dialog.open;
    },
    setLanguage(nextLanguage, nextCopy) {
      language = nextLanguage;
      copy = nextCopy;
    },
  };
}
