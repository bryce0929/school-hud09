NEBULA CLIENT (stage 1) - Fabric, Minecraft 1.21.11
Not compiled or tested yet.

Make the jar with GitHub (nothing to install)
1. Unzip. Make a new repository on github.com.
2. "uploading an existing file": drag in everything inside the NebulaClient folder.
3. Check that .github/workflows/build.yml is there. Hidden folders often get skipped.
   If missing: Add file > Create new file, name it .github/workflows/build.yml,
   and paste in the contents of build-workflow-copy.yml.
4. Open the Actions tab, wait for "build" to turn green, open it,
   and download "nebula-jar". Unzip it. Use the jar without "sources" in its name.
If it turns red, copy the error lines and send them to Claude.

Or build on your computer
Install JDK 21 and Gradle 9.2.1, then run "gradle build" in this folder.

Install
1. Install Fabric Loader for 1.21.11 from fabricmc.net.
2. Put Fabric API for 1.21.11 and the jar into .minecraft/mods.

Use
- Right Shift opens the menu (change it in Options > Controls).
- Left click toggles a module. Right click opens its settings.
- Fly and Fullbright work only in singleplayer.
- Entries marked DEMO do nothing.
- Flying down in survival can cause fall damage. Record in creative.
