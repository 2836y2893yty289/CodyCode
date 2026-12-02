import { questDayKey } from "@/lib/game";

/** Daily and weekly quests. Progress is counted from real learning only. Missing a day never costs anything. */
export const DAILY_QUESTS = [
  { id: "d-lesson", title: "Finish a lesson", stat: "lessons", goal: 1, reward: { coins: 40 } },
  { id: "d-xp", title: "Earn 150 XP", stat: "xp", goal: 150, reward: { coins: 50 } },
  { id: "d-perfect", title: "Get 3 stars on a lesson", stat: "perfect", goal: 1, reward: { coins: 60 } },
];

export const WEEKLY_QUESTS = [
  { id: "w-lessons", title: "Finish 5 lessons", stat: "lessons", goal: 5, reward: { coins: 150 } },
  { id: "w-xp", title: "Earn 800 XP", stat: "xp", goal: 800, reward: { coins: 150 } },
  { id: "w-pulls", title: "Summon 2 characters", stat: "pulls", goal: 2, reward: { tickets: 1 } },
];

/** Monday of the current quest week, as YYYY-MM-DD. */
export function weekKey(date = new Date()) {
  const d = new Date(`${questDayKey(date)}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() - ((d.getUTCDay() + 6) % 7));
  return d.toISOString().slice(0, 10);
}

/** Returns the quest counters for today/this week, starting fresh when the day or week rolled over. */
export function freshQuests(q) {
  const day = questDayKey();
  const week = weekKey();
  const d = q?.day === day ? q.d : { lessons: 0, xp: 0, perfect: 0, claimed: [] };
  const w = q?.week === week ? q.w : { lessons: 0, xp: 0, pulls: 0, claimed: [] };
  return {
    day,
    week,
    d: { ...d, claimed: [...(d.claimed || [])] },
    w: { ...w, claimed: [...(w.claimed || [])] },
  };
}

export function bumpQuests(q, gain = {}) {
  const x = freshQuests(q);
  for (const k of ["lessons", "xp", "perfect"]) x.d[k] = (x.d[k] || 0) + (gain[k] || 0);
  for (const k of ["lessons", "xp", "pulls"]) x.w[k] = (x.w[k] || 0) + (gain[k] || 0);
  return x;
}
