# Sugar Rush click GUI (Fabric 1.21.11)

Red and white cloud radial menu. Right Shift opens it, Esc closes it.

## Build
1. Easiest: copy your gradle wrapper (gradlew, gradlew.bat, gradle/wrapper/) and GitHub workflow from your Sp5der project into this folder.
2. Open gradle.properties and match yarn_mappings, loader_version and fabric_version to the Sp5der project (or the values at https://fabricmc.net/develop). The numbers here are best guesses.
3. Run `./gradlew build`. The jar is in build/libs/ (use the one without -sources).

## Notes
- The module toggles only flip flags in SugarRushScreen.ON. Hook your own module code to that set.
- Source was not compile-tested. Minecraft 1.21.11 renamed some GUI methods, so if the build errors in SugarRushScreen.java, paste the error and I will fix it.
- preview/sugar-rush-gui.html is the web mockup of the design.
