IMMERSIVE LITE  (Fabric, Minecraft 1.21.11, client-side)  -- UNTESTED SOURCE

BUILD (needs Java 21 and internet, Windows/Mac/Linux):
 1. Easiest: go to https://fabricmc.net/develop , pick Minecraft 1.21.11, download the
    template, and copy gradle/, gradlew, gradlew.bat from it into this folder
    (this project has no gradle wrapper files).
 2. Open gradle.properties and set loader_version / fabric_version to the values the
    template shows (mine may be out of date).
 3. Run:   gradlew build        (Windows: .\gradlew build)
 4. Jar:   build/libs/ImmersiveLite-1.0.0.jar   -> put in .minecraft/mods with Fabric API.

IN GAME COMMANDS:
 /ivlite preset vanilla_plus|immersive|cinematic|insane
 /ivlite particles        (toggle)
 /ivlite grading          (toggle)
 /ivlite intensity 0-2
 /ivlite rate 0-3

If the build fails, send the error text back and it will be fixed.
