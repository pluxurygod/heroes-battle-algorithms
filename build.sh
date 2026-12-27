#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
LIB=${HEROES_LIB:-libs/heroes_task_lib-1.0-SNAPSHOT.jar}
if [[ ! -f "$LIB" ]]; then
    echo "Укажите путь к исходной библиотеке через HEROES_LIB." >&2; exit 1
fi
JAVAC=${JAVA_HOME:+$JAVA_HOME/bin/}javac
JAVA=${JAVA_HOME:+$JAVA_HOME/bin/}java
JAR=${JAVA_HOME:+$JAVA_HOME/bin/}jar
mkdir -p build/classes build/tests dist
"$JAVAC" --release 17 -encoding UTF-8 -cp "$LIB" -d build/classes src/programs/*.java
"$JAR" --create --file dist/heroes-task.jar -C build/classes programs
"$JAVAC" --release 17 -encoding UTF-8 -cp "$LIB:dist/heroes-task.jar" -d build/tests tests/AlgorithmsTest.java
"$JAVA" -cp "$LIB:dist/heroes-task.jar:build/tests" AlgorithmsTest
