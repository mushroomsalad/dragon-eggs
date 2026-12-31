#!/usr/bin/env bash
set -euo pipefail
# Input layout (caller supplies licensed/official artifacts): server.jar, server_mappings.txt,
# forge-deps/ (4 Forge library jars and the exact MCP config zip), tool-libs/ (TinyRemapper 0.10.4,
# mapping-io 0.6.1, ASM 9.8 jars, Sponge Mixin 0.8.7 processor jar).
# No third-party or Mojang code/artifact is bundled in the resulting mod JAR.
cd "$(dirname "$0")"
J=${JAVA_HOME:?Set JAVA_HOME to a JDK 17 or newer}/bin
mkdir -p all-compile proc-compile
unzip -p server.jar META-INF/versions/1.20.1/server-1.20.1.jar > game-obf.jar
unzip -oq server.jar 'META-INF/libraries/*'
M=$(find tool-libs -name 'mapping-io-0.6.1.jar'|head -1)
T=$(find tool-libs -name 'tiny-remapper-0.10.4.jar'|head -1)
"$J/javac" --release 17 -cp "$M" MappingPrep.java
"$J/java" -cp ".:$M" MappingPrep
"$J/java" -cp "$T:$M:tool-libs/*" net.fabricmc.tinyremapper.Main game-obf.jar named-game.jar named-to-obf.tiny target source
"$J/javac" --release 17 -cp 'tool-libs/*' ForgeAccess.java
"$J/java" -cp '.:tool-libs/*' ForgeAccess
python3 make_srg.py
CP="forge-access-only:named-game.jar:$(find META-INF/libraries forge-deps tool-libs -name '*.jar'|paste -sd:)"
"$J/javac" --release 17 -cp "$CP" -processorpath "$CP" -processor org.spongepowered.tools.obfuscation.MixinObfuscationProcessorInjection,org.spongepowered.tools.obfuscation.MixinObfuscationProcessorTargets -AoutRefMapFile="$PWD/salad_eggs.refmap.json" -AoutSrgFile="$PWD/mixin-members.srg" -AreobfSrgFile="$PWD/official-to-srg.srg" -AdefaultObfuscationEnv=searge -d proc-compile $(find src/main/java -name '*.java')
python3 mixin_remap.py
cp salad_eggs.refmap.json src/main/resources/salad_eggs.refmap.json
"$J/jar" --create --file salad-eggs-named-dev.jar --manifest manifest.mf -C proc-compile . -C src/main/resources .
mapfile -t CLASSPATH < <(find META-INF/libraries forge-deps tool-libs -name '*.jar')
"$J/java" -cp "$T:$M:tool-libs/*" net.fabricmc.tinyremapper.Main salad-eggs-named-dev.jar salad-dragon-eggs-1.0.0-beta.4+1.20.1-forge.jar reobf-all.tiny official srg named-game.jar "${CLASSPATH[@]}"
mkdir -p test-classes
"$J/javac" --release 17 -proc:none -cp "proc-compile:$CP" -d test-classes tests/EggOddsTest.java
"$J/java" -cp "test-classes:proc-compile:$CP" EggOddsTest
sha256sum salad-dragon-eggs-1.0.0-beta.4+1.20.1-forge.jar
