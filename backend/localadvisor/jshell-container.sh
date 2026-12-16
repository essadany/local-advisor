#!/usr/bin/env bash
set -euo pipefail

mvn -B -q compile dependency:build-classpath -DskipTests -DincludeScope=runtime -Dmdep.outputFile=/app/target/runtime-classpath.txt

exec java --add-modules jdk.jshell \
  -cp "$(cat /app/target/runtime-classpath.txt):/app/target/classes" \
  com.essadany.localadvisor.shell.JShellConsole
