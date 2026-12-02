/** Tiny WebAudio cues — no audio files, no downloads, safe to disable. */
let ctx = null;
let enabled = true;

export function setSoundEnabled(value) {
  enabled = !!value;
}

function audio() {
  if (!enabled || typeof window === "undefined") return null;
  const AC = window.AudioContext || window.webkitAudioContext;
  if (!AC) return null;
  ctx = ctx || new AC();
  if (ctx.state === "suspended") ctx.resume().catch(() => {});
  return ctx;
}

function tone(freq, start, duration, type = "triangle", gain = 0.08) {
  const ac = audio();
  if (!ac) return;
  const osc = ac.createOscillator();
  const g = ac.createGain();
  osc.type = type;
  osc.frequency.value = freq;
  g.gain.setValueAtTime(0.0001, ac.currentTime + start);
  g.gain.exponentialRampToValueAtTime(gain, ac.currentTime + start + 0.02);
  g.gain.exponentialRampToValueAtTime(0.0001, ac.currentTime + start + duration);
  osc.connect(g).connect(ac.destination);
  osc.start(ac.currentTime + start);
  osc.stop(ac.currentTime + start + duration + 0.05);
}

export function playTap() {
  tone(660, 0, 0.09, "sine", 0.05);
}

export function playCorrect() {
  tone(523.25, 0, 0.16);
  tone(659.25, 0.09, 0.16);
  tone(783.99, 0.18, 0.24);
}

export function playWrong() {
  tone(233.08, 0, 0.18, "sawtooth", 0.05);
  tone(185, 0.12, 0.24, "sawtooth", 0.04);
}

export function playReveal(kind = "soft") {
  const sets = {
    soft: [392, 523.25],
    bright: [523.25, 659.25, 783.99],
    epic: [523.25, 622.25, 783.99, 1046.5],
    legendary: [523.25, 659.25, 783.99, 1046.5, 1318.5],
    mythic: [261.63, 392, 523.25, 659.25, 783.99, 1046.5, 1318.5, 1567.98],
  };
  const notes = sets[kind] || sets.soft;
  notes.forEach((f, i) => tone(f, i * 0.11, 0.5, i > 2 ? "sine" : "triangle", 0.07));
}

export function playLevelUp() {
  [523.25, 659.25, 783.99, 1046.5].forEach((f, i) => tone(f, i * 0.1, 0.4, "sine", 0.07));
}