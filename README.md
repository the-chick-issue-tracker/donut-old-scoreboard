# Donut Old Scoreboard (Fabric, Minecraft 26.3)

Client-side mod. Redraws the new DonutSMP sidebar in the old layout:
title "Donut SMP", labelled rows with colours, Deaths row, blank line, Ping.

Requirements: JDK 25, Gradle 9.6 (or 9.5.1), Minecraft 26.3, Fabric Loader >= 0.19.5, Fabric API 0.161.0+26.3.

Build:
    gradle wrapper --gradle-version 9.6.0
    ./gradlew build        (Windows: gradlew.bat build)
Jar: build/libs/donut-old-scoreboard-1.0.0.jar -> put it in .minecraft/mods

Config: .minecraft/config/donut-old-scoreboard.json
- deaths: set to your real death count once (the mod then adds +1 per death)
- debugDump: true -> prints raw sidebar lines to logs/latest.log (for fixing parsing)
