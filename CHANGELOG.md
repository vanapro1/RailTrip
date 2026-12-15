# Changelog

[Русский](CHANGELOG.ru.md)

## 1.7.0 · Universal Fabric build

- One JAR targets 49 stable Minecraft Java Edition releases from 1.14 through 26.4. RailTrip selects the matching code at launch.
- Older versions use available lights, fences and particles. For example, glowstone can light the track in versions without froglights.
- The pause menu and keyboard controls now adapt to different game versions.

**Upgrade.** Back up your world. Remove the old RailTrip JAR from `mods` and install `RailTrip-1.7.0-Universal-Fabric.jar`. Fabric API is optional. Track construction permanently replaces blocks.

**Testing.** All 49 adapters passed 364 route checks each. The final build completed a 71-block ride on 26.3. A preliminary build with the same 1.20.1 adapter passed a menu test and a 20-block ride on 1.20.1. The other 47 releases have not been tested in-game. Compatibility is experimental.

| Minecraft Java Edition | Java min. |
|---|---|
| 1.14–1.17.1 | 16 |
| 1.18–1.20.4 | 17 |
| 1.20.5–1.21.11 | 21 |
| 26.1–26.4 | 25 |

Fabric Loader ≥ 0.16.0 · Tested / Проверено с 0.20.1 · Fabric only

SHA-256 · `0f28ef72fd9bbfad72edcb1657870c148d620522267efc8dbe259d0c597d9779`

## 1.6.1 · Fabric 26.3

- Keep rails level across short dips when the ground returns to track height within 12 blocks.
- Fill dry gaps up to 12 blocks deep beneath the track and its lit edges with stone bricks where the ground supports them.
- Keep waterways open under bridges. Existing routes are not rebuilt automatically.

## Verification

The 1.6.1 reference build passed a 71-block ride in an isolated Minecraft 26.3 world. All 72 inspected rails were powered. Two short depressions required 81 stone bricks. The inspected section had no remaining air gaps or sloped rails. The standalone route test passed 364 checks. Dedicated servers and third-party mod combinations were not tested.

SHA-256 of RailTrip-1.6.1-Fabric-26.3.jar

CDCAFB9AD99A030C2D244976E56DD4A15B6AF64A9E45A028B0C8EE478F046770
