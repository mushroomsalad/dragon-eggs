#!/bin/bash
set -eu
export PATH=$PWD/jdk-25.0.2/bin:$PATH
CP="game.jar:lib/*:$(find META-INF/libraries -name '*.jar' | paste -sd:)"
mkdir -p out
javac --release 25 -proc:none -cp "$CP" -d out $(find src -name '*.java')
jar --create --file salad-dragon-eggs-1.0.0-beta.3+26.4.1.jar --date=2026-12-28T20:00:00Z -C out . -C res .
