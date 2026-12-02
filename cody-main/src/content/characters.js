/**
 * Cody Collection — the 50 characters available at launch.
 * Names and colour identities carry over from the existing Code Quest build;
 * each character gets an accessory, a personality and a line of dialogue.
 */
export const CHARACTERS = [
  // ── Common (12) ────────────────────────────────────────────────
  { id: "cody", name: "Cody", rarity: "common", a: "#58e6d0", b: "#1fa8c9", glow: "#9dffe9", accessory: "antenna", trait: "Curious", line: "Every great coder starts with one small print()." },
  { id: "mint", name: "Mint Cody", rarity: "common", a: "#66e5c2", b: "#159b92", glow: "#c9fff1", accessory: "sprout", trait: "Fresh", line: "Clean code smells like mint." },
  { id: "peach", name: "Peach Cody", rarity: "common", a: "#ffbf9f", b: "#ef806f", glow: "#ffe3d4", accessory: "scarf", trait: "Warm", line: "Soft colours, sharp logic." },
  { id: "lemon", name: "Lemon Cody", rarity: "common", a: "#fff08a", b: "#e8b52c", glow: "#fffbd0", accessory: "antenna", trait: "Zesty", line: "Squeeze the bug, keep the juice." },
  { id: "sky", name: "Sky Cody", rarity: "common", a: "#9de5ff", b: "#4d9de0", glow: "#e0f8ff", accessory: "headphones", trait: "Daydreamer", line: "Loop like a cloud: light and endless." },
  { id: "berry", name: "Berry Cody", rarity: "common", a: "#ff9fc7", b: "#cf4c91", glow: "#ffd9e8", accessory: "sprout", trait: "Sweet", line: "Sweet syntax, no sugar crash." },
  { id: "leaf", name: "Leaf Cody", rarity: "common", a: "#a7ec91", b: "#3a9c58", glow: "#dcffd2", accessory: "sprout", trait: "Patient", line: "Grow one function at a time." },
  { id: "lilac", name: "Lilac Cody", rarity: "common", a: "#c6a8ff", b: "#8055cc", glow: "#ecdcff", accessory: "halo", trait: "Calm", line: "Breathe. Then debug." },
  { id: "coral", name: "Coral Cody", rarity: "common", a: "#ff9f8d", b: "#df594f", glow: "#ffdcd4", accessory: "scarf", trait: "Bold", line: "Reef-deep recursion, no fear." },
  { id: "ocean", name: "Ocean Cody", rarity: "common", a: "#67d5e7", b: "#246fba", glow: "#d4f7ff", accessory: "headphones", trait: "Steady", line: "Waves repeat. So do good loops." },
  { id: "sand", name: "Sand Cody", rarity: "common", a: "#eac28d", b: "#aa7141", glow: "#ffe9c7", accessory: "antenna", trait: "Grounded", line: "Build castles, then refactor them." },
  { id: "cloud", name: "Cloud Cody", rarity: "common", a: "#e8f5ff", b: "#9ab6d8", glow: "#ffffff", accessory: "halo", trait: "Gentle", line: "Float above the stack trace." },

  // ── Special (10) ───────────────────────────────────────────────
  { id: "comet", name: "Comet Cody", rarity: "special", a: "#8bdfff", b: "#426fe0", glow: "#d6f2ff", accessory: "orbit", trait: "Fast", line: "One pass, one perfect line." },
  { id: "bubble", name: "Bubble Cody", rarity: "special", a: "#ff9bd7", b: "#a44fe5", glow: "#ffd6f5", accessory: "halo", trait: "Playful", line: "Pop the bug before it pops you." },
  { id: "neon", name: "Neon Cody", rarity: "special", a: "#87ffdc", b: "#16b79a", glow: "#c6fff2", accessory: "visor", trait: "Electric", line: "Turn the lights on in the code." },
  { id: "lava", name: "Lava Cody", rarity: "special", a: "#ff9b63", b: "#c93339", glow: "#ffd3b0", accessory: "horns", trait: "Fierce", line: "Hot takes only, cold logic." },
  { id: "glacier", name: "Glacier Cody", rarity: "special", a: "#c4f5ff", b: "#4c9ed1", glow: "#ecfcff", accessory: "crown", trait: "Composed", line: "Freeze the frame, find the flaw." },
  { id: "sunset", name: "Sunset Cody", rarity: "special", a: "#ffc27a", b: "#ec5b84", glow: "#ffe6c2", accessory: "scarf", trait: "Warm-hearted", line: "Golden hour is prime coding hour." },
  { id: "toxic", name: "Toxic Cody", rarity: "special", a: "#c9ff76", b: "#56a832", glow: "#eaffc4", accessory: "visor", trait: "Mischievous", line: "A little acid makes tests pass." },
  { id: "plasma", name: "Plasma Cody", rarity: "special", a: "#d2a0ff", b: "#743ed0", glow: "#ecd6ff", accessory: "orbit", trait: "Restless", line: "Charge the loop, release the result." },
  { id: "aqua", name: "Aqua Cody", rarity: "special", a: "#7ff5ec", b: "#278bb9", glow: "#d4fffb", accessory: "sprout", trait: "Fluid", line: "Flow through the edge cases." },
  { id: "candy", name: "Candy Cody", rarity: "special", a: "#ffacd0", b: "#d75b9a", glow: "#ffdcea", accessory: "headphones", trait: "Bubbly", line: "Sugar for the brain, structure for the code." },

  // ── Rare (9) ───────────────────────────────────────────────────
  { id: "cyber", name: "Cyber Cody", rarity: "rare", a: "#8d6bff", b: "#3b2fd1", glow: "#c6b8ff", accessory: "visor", trait: "Analytical", line: "I see the matrix in every loop." },
  { id: "circuit", name: "Circuit Cody", rarity: "rare", a: "#7cf1ed", b: "#2477a8", glow: "#c9fffd", accessory: "visor", trait: "Precise", line: "Every trace leads somewhere." },
  { id: "shadow", name: "Shadow Cody", rarity: "rare", a: "#9290c8", b: "#28254d", glow: "#c3c0ff", accessory: "hood", trait: "Quiet", line: "Bugs hide in the dark. So do I." },
  { id: "aurora", name: "Aurora Cody", rarity: "rare", a: "#9bffcf", b: "#5269c9", glow: "#d8ffe9", accessory: "halo", trait: "Serene", line: "Light follows the right algorithm." },
  { id: "storm", name: "Storm Cody", rarity: "rare", a: "#b4c7e8", b: "#4a587e", glow: "#e3edff", accessory: "wings", trait: "Forceful", line: "One thunderclap, one refactor." },
  { id: "ember", name: "Ember Cody", rarity: "rare", a: "#ff9d72", b: "#8e263a", glow: "#ffd0b8", accessory: "horns", trait: "Determined", line: "Small sparks start big engines." },
  { id: "prism", name: "Prism Cody", rarity: "rare", a: "#f6a9ff", b: "#6b61d8", glow: "#fbd8ff", accessory: "crown", trait: "Inventive", line: "One input, a thousand colours." },
  { id: "forest", name: "Forest Cody", rarity: "rare", a: "#8bd18e", b: "#1e6948", glow: "#d6ffd9", accessory: "sprout", trait: "Rooted", line: "Deep roots, deep recursion." },
  { id: "frost", name: "Frost Cody", rarity: "rare", a: "#b7f2ff", b: "#5d93d8", glow: "#e6fbff", accessory: "crown", trait: "Sharp", line: "Cool head, crisp output." },

  // ── Epic (8) ───────────────────────────────────────────────────
  { id: "ruby", name: "Ruby Cody", rarity: "epic", a: "#ff6b81", b: "#b3123a", glow: "#ffc2cb", accessory: "horns", trait: "Fearless", line: "Cut through the noise." },
  { id: "golden", name: "Golden Cody", rarity: "epic", a: "#ffd54a", b: "#e08a00", glow: "#fff2b8", accessory: "crown", trait: "Triumphant", line: "Standards so high they shine." },
  { id: "samurai", name: "Samurai Cody", rarity: "epic", a: "#ff7c88", b: "#771d43", glow: "#ffc0c8", accessory: "hood", trait: "Disciplined", line: "One clean cut beats ten hacks." },
  { id: "wizard", name: "Wizard Cody", rarity: "epic", a: "#b99bff", b: "#5738a8", glow: "#e0d2ff", accessory: "hood", trait: "Wise", line: "A spell is just a well-named function." },
  { id: "astronaut", name: "Astronaut Cody", rarity: "epic", a: "#d9e7ff", b: "#637b9f", glow: "#f0f6ff", accessory: "visor", trait: "Explorer", line: "Gravity is optional. Bugs are not." },
  { id: "dragon", name: "Dragon Cody", rarity: "epic", a: "#a9e777", b: "#28724d", glow: "#d9ffbe", accessory: "wings", trait: "Powerful", line: "Breathe fire on the stack trace." },
  { id: "cyberpunk", name: "Cyberpunk Cody", rarity: "epic", a: "#ff7dd2", b: "#492d9f", glow: "#ffc4ea", accessory: "visor", trait: "Rebellious", line: "Neon in, logic out." },
  { id: "phoenix", name: "Phoenix Cody", rarity: "epic", a: "#ffc36e", b: "#c64b37", glow: "#ffe0b3", accessory: "wings", trait: "Resilient", line: "Rise from every failed build." },

  // ── Legendary (7) ──────────────────────────────────────────────
  { id: "diamond", name: "Diamond Cody", rarity: "legendary", a: "#c7f7ff", b: "#7aa8ff", glow: "#ffffff", accessory: "crown", trait: "Flawless", line: "Pressure made me perfect." },
  { id: "royal", name: "Royal Cody", rarity: "legendary", a: "#f4dc92", b: "#8b4cba", glow: "#fff3c9", accessory: "crown", trait: "Noble", line: "Elegance is efficient code." },
  { id: "nebula", name: "Nebula Cody", rarity: "legendary", a: "#d3a2ff", b: "#30296f", glow: "#eed4ff", accessory: "orbit", trait: "Vast", line: "Born between two stars." },
  { id: "titan", name: "Titan Cody", rarity: "legendary", a: "#9db9d9", b: "#3b4f70", glow: "#dcebff", accessory: "horns", trait: "Unshaken", line: "Systems bend. I do not." },
  { id: "king", name: "King Cody", rarity: "legendary", a: "#ffe38a", b: "#a66a18", glow: "#fff0bd", accessory: "crown", trait: "Regal", line: "Rule number one: read the error." },
  { id: "rainbow", name: "Rainbow Cody", rarity: "legendary", a: "#fff1a8", b: "#d45c9d", glow: "#fffbe0", accessory: "orbit", trait: "Joyful", line: "Every colour is a valid output." },
  { id: "diamondx", name: "Diamond Nova", rarity: "legendary", a: "#d6ffff", b: "#5494d6", glow: "#ffffff", accessory: "wings", trait: "Radiant", line: "A star that learned to compile." },

  // ── Mythic (4) ─────────────────────────────────────────────────
  { id: "cosmic", name: "Cosmic Cody", rarity: "mythic", a: "#e0b4ff", b: "#4532a4", glow: "#f4dcff", accessory: "orbit", trait: "Infinite", line: "The universe is one long loop." },
  { id: "timekeeper", name: "Timekeeper Cody", rarity: "mythic", a: "#fff1ab", b: "#b46b2f", glow: "#fff8d6", accessory: "halo", trait: "Timeless", line: "I already know how this run ends." },
  { id: "infinity", name: "Infinity Cody", rarity: "mythic", a: "#c4fbff", b: "#5a59c9", glow: "#e6feff", accessory: "orbit", trait: "Boundless", line: "No beginning. No stack overflow." },
  { id: "singularity", name: "Singularity Cody", rarity: "mythic", a: "#f4bbff", b: "#522568", glow: "#ffd9ff", accessory: "wings", trait: "Transcendent", line: "I compiled before the compiler existed." },
];

export const CHARACTER_MAP = Object.fromEntries(CHARACTERS.map((c) => [c.id, c]));

export function characterById(id) {
  return CHARACTER_MAP[id] || CHARACTER_MAP.cody;
}

export function charactersByRarity(rarity) {
  return CHARACTERS.filter((c) => c.rarity === rarity);
}

export const TOTAL_CHARACTERS = CHARACTERS.length;