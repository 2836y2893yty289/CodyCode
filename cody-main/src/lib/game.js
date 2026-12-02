/** Level curve: each level needs a little more XP than the one before. */
export const MAX_HEARTS = 5;

export function xpForLevel(level) {
  return 120 + (level - 1) * 80;
}

export function levelFromXp(xp = 0) {
  let level = 1;
  let remaining = Math.max(0, xp);
  while (remaining >= xpForLevel(level) && level < 99) {
    remaining -= xpForLevel(level);
    level += 1;
  }
  return { level, into: remaining, need: xpForLevel(level) };
}

export function levelProgress(xp = 0) {
  const { level, into, need } = levelFromXp(xp);
  return { level, into, need, pct: Math.min(100, Math.round((into / need) * 100)) };
}

export function formatNumber(n = 0) {
  return new Intl.NumberFormat("en-US").format(n);
}

export function todayKey(date = new Date()) {
  return date.toISOString().slice(0, 10);
}

const QUEST_TZ = "Asia/Jerusalem";

/** One shared clock for the daily streak, so it can't drift between devices. */
export function questDayKey(date = new Date()) {
  return new Intl.DateTimeFormat("en-CA", {
    timeZone: QUEST_TZ,
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(date);
}

export function dayDiff(a, b) {
  if (!a || !b) return Infinity;
  return Math.round((new Date(b) - new Date(a)) / 86400000);
}