# DeathLetter (Fabric 1.21.11)

Fabric port of DeathLetter by KooBrs (CC BY 4.0, made with MCreator). Server-side only.

- `/deathletter start` (permission level 3) starts a round; rounds also start automatically every 2 minutes while players are online.
- Letter roulette (3s) -> letter is picked -> 10s warning -> everything within 50x50 blocks of each player (full world height)
  whose block id has no word starting with that letter collapses -> restored 10s later.

Build: `./gradlew build` (needs Java 21), jar lands in `build/libs/`.
