# RailTrip

**Minecraft Java 1.14–26.4 · Fabric · 1.7.0**

[Русское руководство](README.ru.md) · [Release notes](CHANGELOG.md) · [Build instructions](BUILD.md)

Start a cross-country railway with a single rail. RailTrip builds ahead of your cart along a straight horizontal heading. It climbs hills, levels short dips with stone bricks, spans gaps and cuts through terrain. Powered rails sit on redstone blocks, so the line stays powered after your trip.

**Back up your world first.** Construction costs no materials and permanently replaces blocks. Tunnelling can remove ore or parts of buildings. Whole-tree clearing can affect trees next to the fences. There is no undo.

### First ride

1. [Download the universal JAR](https://github.com/vanapro1/RailTrip/releases/download/v1.7.0/RailTrip-1.7.0-Universal-Fabric.jar). Remove any previous RailTrip JAR and place the new file in the mods folder of a supported Minecraft Java Fabric instance. Start a singleplayer world where you can build.
2. Place an ordinary rail and a rideable minecart. Get in and face your intended direction while stationary.
3. Hold a compass in either hand. A moving cart follows its current direction. Put the compass away to stop construction. The cart can keep rolling.
4. Press Esc and choose RailTrip, or press R in the world. The settings screen is in Russian.

Choose terrain following or a level route. Adjust speed, construction distance, lighting, fence style and sparks. Toggle bridges, tunnels, whole-tree cutting and moving mobs out of the way. Changes apply to new construction and are saved in config/railtrip.properties.

Experimental support for 49 releases. In-game tests covered 1.20.1 and 26.3. [Java requirements and test coverage](CHANGELOG.md). Fabric API is not required. Installing only on your client does not enable construction on remote servers.

## Development

RailTrip was developed with generative AI assistance. The source code was generated from gameplay requirements and refined through in-game testing. No AI service runs during gameplay.

No open-source license has been selected. This is an unofficial community project, unaffiliated with Mojang or Microsoft.
