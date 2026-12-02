import { createServerFn, requireUser } from "@/lib/local-server";
import { z } from "zod";
import { CHARACTERS, characterById } from "@/content/characters";
import { RARITIES, RARITY_ORDER, PITY } from "@/content/rarities";
import { CHAPTERS, lessonById } from "@/content/lessons";
import { levelProgress, questDayKey } from "@/lib/game";
import { DAILY_QUESTS, WEEKLY_QUESTS, bumpQuests, freshQuests } from "@/content/quests";

const todayKey = () => questDayKey();
const yesterdayKey = () => questDayKey(new Date(Date.now() - 86400000));

const DEFAULTS = {
  display_name: "Explorer",
  xp: 0,
  coins: 250,
  tickets: 3,
  hearts: 5,
  streak: 1,
  owned_character_ids: ["cody"],
  equipped_character_id: "cody",
  completed_lessons: [],
  lesson_stars: {},
  pulls_since_epic: 0,
  pulls_since_legendary: 0,
  total_pulls: 0,
  seen_rarities: [],
  sound_on: true,
};

async function loadOrCreate(db, user) {
  const page = await db.entities.PlayerProfile.filter({ created_by_id: user.id }, { limit: 1 });
  const rows = Array.isArray(page) ? page : page?.items ?? [];
  if (rows[0]) return rows[0];
  return db.entities.PlayerProfile.create({
    ...DEFAULTS,
    display_name: (user.full_name || "Explorer").split(" ")[0],
    last_active_date: "",
    last_lesson_date: "",
  });
}

const rank = (tier) => RARITY_ORDER.indexOf(tier);

function rollTier(profile) {
  const epicDue = (profile.pulls_since_epic || 0) + 1 >= PITY.epic;
  const legendaryDue = (profile.pulls_since_legendary || 0) + 1 >= PITY.legendary;

  const roll = Math.random() * 100;
  let acc = 0;
  let tier = "common";
  for (const key of RARITY_ORDER) {
    acc += RARITIES[key].odds;
    if (roll < acc) {
      tier = key;
      break;
    }
  }

  if (legendaryDue && rank(tier) < rank("legendary")) return "legendary";
  if (epicDue && rank(tier) < rank("epic")) return "epic";
  return tier;
}

/** Never a duplicate: walk down to a lower tier with someone left, then up. */
function pickUnowned(tier, owned) {
  const start = rank(tier);
  for (let i = start; i >= 0; i -= 1) {
    const pool = CHARACTERS.filter((c) => c.rarity === RARITY_ORDER[i] && !owned.has(c.id));
    if (pool.length) return pool[Math.floor(Math.random() * pool.length)];
  }
  for (let i = start + 1; i < RARITY_ORDER.length; i += 1) {
    const pool = CHARACTERS.filter((c) => c.rarity === RARITY_ORDER[i] && !owned.has(c.id));
    if (pool.length) return pool[Math.floor(Math.random() * pool.length)];
  }
  return null;
}

export const getPlayerProfile = createServerFn({ method: "GET" })
  .middleware([requireUser])
  .handler(async ({ context }) => {
    const db = context.getBase44();
    return loadOrCreate(db, context.user);
  });

/** The Daily Ignition Ritual: the one place a streak day, a ticket and a refill are granted. */
export const igniteStreak = createServerFn({ method: "POST" })
  .middleware([requireUser])
  .handler(async ({ context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    const today = todayKey();

    if (profile.last_active_date === today) {
      return { ignited: false, streak: profile.streak || 1, rewards: { tickets: 0, bonus: 0 }, profile };
    }

    const streak = profile.last_active_date === yesterdayKey() ? (profile.streak || 1) + 1 : 1;
    const bonus = streak % 7 === 0 ? 1 : 0;

    const updated = await db.entities.PlayerProfile.update(profile.id, {
      last_active_date: today,
      streak,
      tickets: Math.min(99, (profile.tickets || 0) + 1 + bonus),
      hearts: 5,
    });

    return { ignited: true, streak, rewards: { tickets: 1 + bonus, bonus }, profile: updated };
  });

export const summonCharacter = createServerFn({ method: "POST" })
  .middleware([requireUser])
  .handler(async ({ context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);

    if ((profile.tickets || 0) < 1) {
      throw Object.assign(new Error("You need a summon ticket — ignite your streak or finish a lesson to earn one."), { status: 400 });
    }

    const owned = new Set(profile.owned_character_ids || []);
    const tier = rollTier(profile);
    const character = pickUnowned(tier, owned);
    const totalPulls = (profile.total_pulls || 0) + 1;

    if (!character) {
      const updated = await db.entities.PlayerProfile.update(profile.id, {
        total_pulls: totalPulls,
        coins: (profile.coins || 0) + 150,
      });
      return { character: null, tier, profile: updated, vaultComplete: true };
    }

    const characterRank = rank(character.rarity);
    const updated = await db.entities.PlayerProfile.update(profile.id, {
      tickets: (profile.tickets || 0) - 1,
      owned_character_ids: [...(profile.owned_character_ids || []), character.id],
      quests: bumpQuests(profile.quests, { pulls: 1 }),
      total_pulls: totalPulls,
      pulls_since_epic: characterRank >= rank("epic") ? 0 : (profile.pulls_since_epic || 0) + 1,
      pulls_since_legendary: characterRank >= rank("legendary") ? 0 : (profile.pulls_since_legendary || 0) + 1,
    });

    return { character, tier: character.rarity, profile: updated, vaultComplete: false };
  });

export const startLesson = createServerFn({ method: "POST" })
  .validator(z.object({ lessonId: z.string().min(1).max(40) }))
  .middleware([requireUser])
  .handler(async ({ data, context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);

    if ((profile.hearts || 0) < 1) {
      return { ok: false, reason: "no_hearts", profile };
    }
    const updated = await db.entities.PlayerProfile.update(profile.id, {
      hearts: (profile.hearts || 0) - 1,
    });
    return { ok: true, profile: updated, lessonId: data.lessonId };
  });

export const completeLesson = createServerFn({ method: "POST" })
  .validator(z.object({ lessonId: z.string().min(1).max(40), stars: z.number().min(0).max(3) }))
  .middleware([requireUser])
  .handler(async ({ data, context }) => {
    const lesson = lessonById(data.lessonId);
    if (!lesson) throw Object.assign(new Error("Unknown lesson"), { status: 400 });

    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    const completed = profile.completed_lessons || [];
    const firstTime = !completed.includes(lesson.id);

    const xpGain = 60 + data.stars * 15 + (firstTime ? 20 : 5);
    const coinGain = 40 + data.stars * 10;

    const chapter = CHAPTERS.find((c) => c.id === lesson.chapterId);
    const chapterIds = chapter ? chapter.lessons.map((l) => l.id) : [];
    const finishedBefore = chapterIds.filter((id) => completed.includes(id)).length;
    const chapterJustCompleted = firstTime && chapter && finishedBefore === chapterIds.length - 1;
    const ticketGain = chapterJustCompleted ? 2 : 0;

    const levelBefore = levelProgress(profile.xp || 0).level;
    const levelAfter = levelProgress((profile.xp || 0) + xpGain).level;
    const levelBonus = levelAfter > levelBefore ? 30 * levelAfter : 0;

    const stars = { ...(profile.lesson_stars || {}) };
    stars[lesson.id] = Math.max(stars[lesson.id] || 0, data.stars);

    const updated = await db.entities.PlayerProfile.update(profile.id, {
      xp: (profile.xp || 0) + xpGain,
      coins: (profile.coins || 0) + coinGain + levelBonus,
      tickets: Math.min(99, (profile.tickets || 0) + ticketGain),
      completed_lessons: firstTime ? [...completed, lesson.id] : completed,
      lesson_stars: stars,
      last_lesson_date: todayKey(),
      quests: bumpQuests(profile.quests, { lessons: 1, xp: xpGain, perfect: data.stars === 3 ? 1 : 0 }),
    });

    return {
      profile: updated,
      rewards: {
        xp: xpGain,
        coins: coinGain,
        tickets: ticketGain,
        levelUp: levelAfter > levelBefore ? { from: levelBefore, to: levelAfter, coins: levelBonus } : null,
      },
      firstTime,
      chapterCompleted: chapterJustCompleted ? chapter.title : null,
    };
  });

export const equipCharacter = createServerFn({ method: "POST" })
  .validator(z.object({ characterId: z.string().min(1).max(40) }))
  .middleware([requireUser])
  .handler(async ({ data, context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    const owned = profile.owned_character_ids || [];
    if (!owned.includes(data.characterId)) {
      throw Object.assign(new Error("You have not discovered that character yet"), { status: 400 });
    }
    return db.entities.PlayerProfile.update(profile.id, { equipped_character_id: data.characterId });
  });

export const buyHeart = createServerFn({ method: "POST" })
  .middleware([requireUser])
  .handler(async ({ context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    if ((profile.hearts || 0) >= 5) {
      throw Object.assign(new Error("Your hearts are already full"), { status: 400 });
    }
    if ((profile.coins || 0) < 40) {
      throw Object.assign(new Error("Not enough coins"), { status: 400 });
    }
    return db.entities.PlayerProfile.update(profile.id, {
      hearts: Math.min(5, (profile.hearts || 0) + 1),
      coins: (profile.coins || 0) - 40,
    });
  });

export const updatePlayerSettings = createServerFn({ method: "POST" })
  .validator(
    z.object({
      displayName: z.string().min(1).max(24).optional(),
      soundOn: z.boolean().optional(),
    })
  )
  .middleware([requireUser])
  .handler(async ({ data, context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    const patch = {};
    if (data.displayName !== undefined) patch.display_name = data.displayName;
    if (data.soundOn !== undefined) patch.sound_on = data.soundOn;
    return db.entities.PlayerProfile.update(profile.id, patch);
  });

export const markRaritySeen = createServerFn({ method: "POST" })
  .validator(z.object({ rarity: z.string().min(1).max(20) }))
  .middleware([requireUser])
  .handler(async ({ data, context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    const seen = profile.seen_rarities || [];
    if (seen.includes(data.rarity)) return profile;
    return db.entities.PlayerProfile.update(profile.id, { seen_rarities: [...seen, data.rarity] });
  });

export const characterInfo = characterById;
export const claimQuest = createServerFn({ method: "POST" })
  .validator(z.object({ questId: z.string().min(1).max(30) }))
  .middleware([requireUser])
  .handler(async ({ data, context }) => {
    const db = context.getBase44();
    const profile = await loadOrCreate(db, context.user);
    const quest = [...DAILY_QUESTS, ...WEEKLY_QUESTS].find((item) => item.id === data.questId);
    if (!quest) throw Object.assign(new Error("Unknown quest"), { status: 400 });

    const quests = freshQuests(profile.quests);
    const bucket = quest.id.startsWith("d-") ? quests.d : quests.w;
    if ((bucket[quest.stat] || 0) < quest.goal) {
      throw Object.assign(new Error("This quest is not finished yet"), { status: 400 });
    }
    if (bucket.claimed.includes(quest.id)) {
      throw Object.assign(new Error("Already claimed"), { status: 400 });
    }
    bucket.claimed = [...bucket.claimed, quest.id];

    const updated = await db.entities.PlayerProfile.update(profile.id, {
      quests,
      coins: (profile.coins || 0) + (quest.reward.coins || 0),
      tickets: Math.min(99, (profile.tickets || 0) + (quest.reward.tickets || 0)),
    });
    return { profile: updated, reward: quest.reward };
  });
