#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out src/main/java/ru/edu/pr11/*.java
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -cp out ru.edu.pr11.SelfCheck "$@"
