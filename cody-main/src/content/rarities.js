/**
 * The six rarity tiers of the Cody Collection.
 * Odds are shown to players exactly as they are used by the summon server function.
 */
export const RARITIES = {
  common: {
    key: "common",
    label: "Common",
    odds: 50,
    color: "#9FB0D4",
    edge: "rgba(159,176,212,0.55)",
    aura: "#9FB0D4",
    gradient: "linear-gradient(135deg,#3b4664,#1b2338)",
    stars: 1,
    reveal: { charge: 500, burst: 380, hold: 800, shake: 0, particles: 14, sound: "soft" },
  },
  special: {
    key: "special",
    label: "Special",
    odds: 25,
    color: "#5BD6FF",
    edge: "rgba(91,214,255,0.6)",
    aura: "#5BD6FF",
    gradient: "linear-gradient(135deg,#0d5b7a,#0b2c4a)",
    stars: 2,
    reveal: { charge: 650, burst: 450, hold: 950, shake: 0.2, particles: 22, sound: "bright" },
  },
  rare: {
    key: "rare",
    label: "Rare",
    odds: 15,
    color: "#7C8CFF",
    edge: "rgba(124,140,255,0.65)",
    aura: "#7C8CFF",
    gradient: "linear-gradient(135deg,#2c3489,#141a49)",
    stars: 3,
    reveal: { charge: 800, burst: 520, hold: 1100, shake: 0.35, particles: 30, sound: "bright" },
  },
  epic: {
    key: "epic",
    label: "Epic",
    odds: 7,
    color: "#C86BFF",
    edge: "rgba(200,107,255,0.7)",
    aura: "#C86BFF",
    gradient: "linear-gradient(135deg,#5b1e8f,#26104a)",
    stars: 4,
    reveal: { charge: 1000, burst: 620, hold: 1250, shake: 0.5, particles: 40, sound: "epic" },
  },
  legendary: {
    key: "legendary",
    label: "Legendary",
    odds: 2.5,
    color: "#FFB33E",
    edge: "rgba(255,179,62,0.75)",
    aura: "#FFB33E",
    gradient: "linear-gradient(135deg,#8a4a06,#3a1c05)",
    stars: 5,
    reveal: { charge: 1250, burst: 760, hold: 1500, shake: 0.7, particles: 56, sound: "legendary" },
  },
  mythic: {
    key: "mythic",
    label: "Mythic",
    odds: 0.5,
    color: "#FF4FA3",
    edge: "rgba(255,79,163,0.85)",
    aura: "#FF7BD8",
    gradient: "linear-gradient(135deg,#ff4fa3,#7c5cff 45%,#5bf0c8)",
    stars: 6,
    reveal: { charge: 1600, burst: 1000, hold: 1900, shake: 1, particles: 78, sound: "mythic" },
  },
};

export const RARITY_ORDER = ["common", "special", "rare", "epic", "legendary", "mythic"];

export const RARITY_LIST = RARITY_ORDER.map((key) => RARITIES[key]);

/** Guarantees: an Epic-or-better within 10 pulls, a Legendary-or-better within 30. */
export const PITY = { epic: 10, legendary: 30 };

export function rarityMeta(key) {
  return RARITIES[key] || RARITIES.common;
}