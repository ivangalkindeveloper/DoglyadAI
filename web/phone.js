export function createPhoneDemo(initialCopy, motionPreference) {
  const stage = document.querySelector("#phone-stage");
  const phone = document.querySelector("#phone-object");
  const mascot = document.querySelector(".hero-mascot");
  const body = document.querySelector("#report-description");
  const conclusion = document.querySelector("#report-conclusion");
  const conclusionTitle = document.querySelector(".conclusion-title");
  const report = document.querySelector(".phone-report");
  const status = document.querySelector("#generation-status");
  const pointerPreference = window.matchMedia("(hover: hover) and (pointer: fine)");
  let copy = initialCopy;
  let chunks = [];
  let chunkIndex = 0;
  let timer;
  let pendingAction;
  let remainingDelay = 0;
  let deadline = 0;
  let pointerFrame;
  let pointerPosition;
  let isVisible = false;

  function stopTimer() {
    if (timer !== undefined) remainingDelay = Math.max(0, deadline - performance.now());
    window.clearTimeout(timer);
    timer = undefined;
  }

  function resumeWhenVisible() {
    const isRunning = isVisible && !document.hidden && !motionPreference.matches;
    phone.classList.toggle("is-suspended", !isRunning);
    if (!isRunning) {
      resetPointerMotion();
      stopTimer();
      return;
    }
    if (timer !== undefined || !pendingAction) return;
    deadline = performance.now() + remainingDelay;
    timer = window.setTimeout(() => {
      timer = undefined;
      const action = pendingAction;
      pendingAction = undefined;
      action();
    }, remainingDelay);
  }

  function schedule(action, delay) {
    stopTimer();
    pendingAction = action;
    remainingDelay = delay;
    resumeWhenVisible();
  }

  function finishReport() {
    body.textContent = copy.phoneBody;
    conclusion.textContent = copy.phoneResult;
    conclusionTitle.style.visibility = "";
    phone.classList.remove("is-generating");
    report.scrollTop = 0;
    status.textContent = copy.phoneReady;
    if (!motionPreference.matches) schedule(restart, 3600);
  }

  function writeNextChunk() {
    const chunk = chunks[chunkIndex];
    if (chunk.target === conclusion) conclusionTitle.style.visibility = "";
    chunk.target.append(document.createTextNode(chunk.value));
    report.scrollTop = report.scrollHeight;
    chunkIndex += 1;
    if (chunkIndex === chunks.length) finishReport();
    else schedule(writeNextChunk, 65 + (chunkIndex % 4) * 25);
  }

  function showReport() {
    phone.dataset.phase = "report";
    phone.classList.add("is-generating");
    status.textContent = copy.phoneGenerating;
    schedule(writeNextChunk, 450);
  }

  function showRecording() {
    phone.dataset.phase = "voice";
    status.textContent = copy.phoneRecording;
    schedule(showReport, 4400);
  }

  function restart() {
    stopTimer();
    pendingAction = undefined;
    chunkIndex = 0;
    chunks = [[body, copy.phoneBody], [conclusion, copy.phoneResult]].flatMap(([target, value]) => {
      return (value.match(/\S+\s*/g) ?? []).map((part) => ({ target, value: part }));
    });
    body.replaceChildren();
    conclusion.replaceChildren();
    conclusionTitle.style.visibility = "hidden";
    phone.classList.remove("is-generating");
    report.scrollTop = 0;
    if (motionPreference.matches) {
      phone.dataset.phase = "report";
      finishReport();
      resumeWhenVisible();
      return;
    }
    phone.dataset.phase = "scan";
    status.textContent = copy.phoneScan;
    schedule(showRecording, 2800);
  }

  function resetPointerMotion() {
    window.cancelAnimationFrame(pointerFrame);
    pointerFrame = undefined;
    phone.style.removeProperty("--rotate-x");
    phone.style.removeProperty("--rotate-y");
    mascot.style.removeProperty("--mascot-x");
    mascot.style.removeProperty("--mascot-y");
  }

  document.addEventListener("visibilitychange", resumeWhenVisible);
  motionPreference.addEventListener("change", () => {
    resetPointerMotion();
    restart();
  });
  const observer = new IntersectionObserver(([entry]) => {
    isVisible = entry.isIntersecting && entry.intersectionRatio >= 0.15;
    resumeWhenVisible();
  }, { threshold: 0.15 });
  observer.observe(stage);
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
      mascot.style.setProperty("--mascot-x", `${x * 12}px`);
      mascot.style.setProperty("--mascot-y", `${y * 10}px`);
    });
  });
  stage.addEventListener("pointerleave", resetPointerMotion);
  restart();

  return {
    setLanguage(nextCopy) {
      copy = nextCopy;
      restart();
    },
  };
}
