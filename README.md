# SB Feeding Bowl Fix (server-only, Forge 1.18.2)

Backport of Sophisticated Core upstream commit 7461e2e (1.20.1-0.6.35 / 1.21-0.6.47, Nov 2024):
the feeding upgrade eats a count-1 copy, so bowls/bottles come back as the use result and go into
the backpack first (then player inventory, then dropped). Without it, stackable bowl foods push
bowls into the player's inventory from inside `finishUsingItem`.

- Target: sophisticatedcore-1.18.2-0.6.4.604 (`FeedingUpgradeWrapper.tryFeedingFoodFromStorage`, @Overwrite).
- Mixin is `required: false`: if Sophisticated Core changes that method, the fix silently stops
  applying and the old behaviour returns; the server still starts.
- Built with `./build.sh <server dir>` in a throwaway eclipse-temurin:17-jdk container, compiled
  against the server's own srg jar (Minecraft members use SRG names, listed in the mixin).
- Clients do not need it.
- Harmless log line: "Missing data pack mod:sbbowlfix" (no pack.mcmeta in the jar).
