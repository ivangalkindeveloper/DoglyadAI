import { createPhoneMotion } from "../shared/phone-motion.js";

export function createPhoneDemo(initialCopy, motionPreference) {
  const stage = document.querySelector("#phone-stage");
  const phone = document.querySelector("#phone-object");
  const mascot = document.querySelector(".hero-mascot");
  const stars = document.querySelector(".hero-stars");
  const body = document.querySelector("#report-description");
  const conclusion = document.querySelector("#report-conclusion");
  const conclusionTitle = document.querySelector(".conclusion-title");
  const recommendations = document.querySelector("#report-recommendations");
  const recommendationsTitle = document.querySelector(".recommendations-title");
  const report = document.querySelector(".phone-report");
  const pointerMotion = createPhoneMotion(stage, phone, motionPreference, mascot, stars);
  let copy = initialCopy;
  let chunks = [];
  let chunkIndex = 0;
  let timer;
  let pendingAction;
  let remainingDelay = 0;
  let deadline = 0;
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
      pointerMotion.reset();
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
    if (motionPreference.matches) {
      body.textContent = copy.phoneBody;
      conclusion.textContent = copy.phoneResult;
      recommendations.textContent = copy.phoneAdvice;
    }
    conclusionTitle.hidden = false;
    conclusion.hidden = false;
    recommendationsTitle.hidden = false;
    recommendations.hidden = false;
    phone.classList.remove("is-waiting");
    phone.classList.remove("is-generating");
    if (!motionPreference.matches) schedule(restart, 3600);
  }

  function writeNextChunk() {
    const chunk = chunks[chunkIndex];
    phone.classList.remove("is-waiting");
    if (chunk.target === conclusion) {
      conclusionTitle.hidden = false;
      conclusion.hidden = false;
    }
    if (chunk.target === recommendations) {
      recommendationsTitle.hidden = false;
      recommendations.hidden = false;
    }
    const token = document.createElement("span");
    token.className = "phone-token";
    token.textContent = chunk.value;
    chunk.target.append(token);
    chunkIndex += 1;
    if (chunkIndex === chunks.length) finishReport();
    else schedule(writeNextChunk, 65 + (chunkIndex % 4) * 25);
  }

  function showReport() {
    chunkIndex = 0;
    chunks = [[body, copy.phoneBody], [conclusion, copy.phoneResult], [recommendations, copy.phoneAdvice]].flatMap(([target, value]) => {
      return (value.match(/\S+\s*/g) ?? []).map((part) => ({ target, value: part }));
    });
    body.replaceChildren();
    conclusion.replaceChildren();
    recommendations.replaceChildren();
    conclusionTitle.hidden = true;
    conclusion.hidden = true;
    recommendationsTitle.hidden = true;
    recommendations.hidden = true;
    report.scrollTop = 0;
    phone.dataset.phase = "report";
    phone.classList.add("is-generating");
    phone.classList.add("is-waiting");
    schedule(writeNextChunk, 1100);
  }

  function showRecording() {
    phone.dataset.phase = "voice";
    schedule(showReport, 4400);
  }

  function finishCapture() {
    phone.classList.remove("is-capturing");
    phone.classList.add("is-captured");
    schedule(showRecording, 1000);
  }

  function captureImage() {
    phone.classList.add("is-capturing");
    schedule(finishCapture, 450);
  }

  function showCamera() {
    phone.dataset.phase = "camera";
    schedule(captureImage, 2800);
  }

  function restart() {
    stopTimer();
    pendingAction = undefined;
    chunkIndex = 0;
    chunks = [];
    phone.classList.remove("is-waiting");
    phone.classList.remove("is-generating");
    phone.classList.remove("is-capturing");
    phone.classList.remove("is-captured");
    if (motionPreference.matches) {
      phone.dataset.phase = "report";
      finishReport();
      resumeWhenVisible();
      return;
    }
    phone.dataset.phase = "scan";
    schedule(showCamera, 2800);
  }

  document.addEventListener("visibilitychange", resumeWhenVisible);
  motionPreference.addEventListener("change", () => {
    pointerMotion.reset();
    restart();
  });
  const observer = new IntersectionObserver(([entry]) => {
    isVisible = entry.isIntersecting && entry.intersectionRatio >= 0.15;
    resumeWhenVisible();
  }, { threshold: 0.15 });
  observer.observe(stage);
  restart();

  return {
    setLanguage(nextCopy) {
      copy = nextCopy;
      restart();
    },
  };
}
