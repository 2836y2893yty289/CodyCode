/** The Inferno Streak evolves as the daily chain grows. */
export const FLAME_TIERS = [
  { min: 0, key: "frost", label: "Frost Ember", core: "#E8FAFF", mid: "#7DD3FC", edge: "#1D4ED8", glow: "rgba(125,211,252,0.5)", distort: 2 },
  { min: 3, key: "ember", label: "Blue Ember", core: "#D6F4FF", mid: "#38BDF8", edge: "#1E40AF", glow: "rgba(56,189,248,0.55)", distort: 4 },
  { min: 7, key: "blaze", label: "Solar Blaze", core: "#FFF3DC", mid: "#FB923C", edge: "#B42318", glow: "rgba(251,146,60,0.55)", distort: 6 },
  { min: 14, key: "plasma", label: "Plasma Surge", core: "#FFE6FB", mid: "#F472B6", edge: "#7E22CE", glow: "rgba(244,114,182,0.6)", distort: 8 },
  { min: 21, key: "radioactive", label: "Radioactive Core", core: "#F5E9FF", mid: "#A855F7", edge: "#4C1D95", glow: "rgba(168,85,247,0.7)", distort: 11 },
];

export function flameTier(streak = 0) {
  let tier = FLAME_TIERS[0];
  for (const t of FLAME_TIERS) if (streak >= t.min) tier = t;
  return tier;
}

export function nextFlameTier(streak = 0) {
  return FLAME_TIERS.find((t) => t.min > streak) || null;
}