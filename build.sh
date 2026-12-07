#!/bin/sh
# Builds build/sbbowlfix-1.0.0.jar inside a throwaway JDK 17 container, against the server's own jars.
# Usage: ./build.sh <server dir>
set -e
S=$(realpath "$1"); P=$(cd "$(dirname "$0")" && pwd)
rm -rf "$P/build" && mkdir -p "$P/build/classes"
sudo -n docker run --rm -u "$(id -u):$(id -g)" -v "$P:/p" -v "$S:/s:ro" eclipse-temurin:17-jdk sh -ec '
  CP=$(find /s/libraries -name "*.jar" | tr "\n" ":")$(ls /s/mods/sophisticatedcore-*.jar)
  javac --release 17 -nowarn -cp "$CP" -d /p/build/classes $(find /p/src -name "*.java")
  cp -r /p/resources/* /p/build/classes/
  cd /p/build/classes && jar cfm /p/build/sbbowlfix-1.0.0.jar META-INF/MANIFEST.MF .'
ls -la "$P/build/sbbowlfix-1.0.0.jar"
