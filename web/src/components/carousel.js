export function initializeCarousels(motionPreference) {
  document.querySelectorAll(".horizontal-cards").forEach((track) => {
    let drag;

    function scroll(direction) {
      const cards = [...track.children];
      const distance = cards.length > 1 ? cards[1].offsetLeft - cards[0].offsetLeft : track.clientWidth;
      track.scrollBy({ left: direction * distance, behavior: motionPreference.matches ? "instant" : "smooth" });
    }

    track.addEventListener("keydown", (event) => {
      if (event.target !== track || event.ctrlKey || event.metaKey || event.altKey) return;
      if (track.scrollWidth <= track.clientWidth + 1) return;
      if (!["ArrowLeft", "ArrowRight", "Home", "End"].includes(event.key)) return;
      event.preventDefault();
      if (event.key === "Home" || event.key === "End") {
        track.scrollTo({ left: event.key === "Home" ? 0 : track.scrollWidth, behavior: motionPreference.matches ? "instant" : "smooth" });
      } else {
        scroll(event.key === "ArrowLeft" ? -1 : 1);
      }
    });

    function finishDrag() {
      if (!drag) return;
      const pointerId = drag.pointerId;
      drag = undefined;
      track.classList.remove("is-dragging");
      if (track.hasPointerCapture(pointerId)) track.releasePointerCapture(pointerId);
    }

    track.addEventListener("pointerdown", (event) => {
      if (event.pointerType !== "mouse" || event.button !== 0 || event.target.closest("a, button")) return;
      if (track.scrollWidth <= track.clientWidth + 1) return;
      event.preventDefault();
      drag = { pointerId: event.pointerId, startX: event.clientX, scrollLeft: track.scrollLeft };
      track.classList.add("is-dragging");
      track.setPointerCapture(event.pointerId);
      track.focus({ preventScroll: true });
    });
    track.addEventListener("pointermove", (event) => {
      if (event.pointerId === drag?.pointerId) track.scrollLeft = drag.scrollLeft + drag.startX - event.clientX;
    });
    track.addEventListener("pointerup", finishDrag);
    track.addEventListener("pointercancel", finishDrag);
    track.addEventListener("lostpointercapture", finishDrag);
  });
}
