# Cody Quest (Android)

Native Android (Kotlin + Jetpack Compose) rewrite of **Cody — Code Quest**, preserving all core features, curriculum, Python subset interpreter, gacha collection, streak ritual, and local persistence.

## Features
- **Python Adventure Curriculum**: 5 themed chapters (`Electric`, `Fire`, `Ice`, `Nature`, `Space`), 15 lessons, 45 quiz questions, and 15 interactive coding challenges.
- **Embedded Python Subset Interpreter**: Runs variables, arithmetic, strings, lists, conditionals, loops (`for`/`while`), functions (`def`/`return`), and built-ins completely offline.
- **Cody Vault & Summon Machine**: 50 collectible characters across 6 rarities (`Common` to `Mythic`) with Epic (10-pull) and Legendary (30-pull) pity guarantees, zero-duplicate refunds, and animated reveal sequences.
- **Daily Inferno Streak & Quests**: Daily swipe-to-ignite ritual (`Asia/Jerusalem` day key), 5 flame tiers, automatic daily/weekly quest rollovers, heart shop, XP leveling, and typing combo engine.
- **Local Persistence**: Saved on-device using Room (`PlayerProfileEntity`) without requiring an external server or account.

## Tech Stack
- Kotlin, Jetpack Compose, Material 3 (Adaptive Navigation Bar / Rail)
- Navigation Compose (`@Serializable` routes)
- Room Database + KSP + Kotlin Serialization
- Custom Canvas animations & synthesized AudioTrack cues
