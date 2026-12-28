#!/bin/bash
set -eu
export PATH=$PWD/jdk-25.0.2/bin:$PATH
ROOT=$PWD
CP="$ROOT/client.jar:$ROOT/lib/*:$ROOT/clientlib/*:$(find "$ROOT/META-INF/libraries" -name '*.jar' |paste -sd:)"
mkdir -p clienttests clienttmp/mods
javac --release 25 -proc:none -cp "$CP:out" -d clienttests clientcheck/test/*.java
cp salad-dragon-eggs-1.0.0-beta.3+26.3.jar clienttmp/mods/
jar cf clienttmp/mods/check.jar -C clienttests . -C clientres .
cd clienttmp
java -Djava.awt.headless=true -XX:ActiveProcessorCount=4 -Xmx1600m -cp "$CP" net.fabricmc.loader.impl.launch.knot.KnotClient > ../client.log 2>&1
