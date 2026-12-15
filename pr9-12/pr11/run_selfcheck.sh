#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out src/ru/edu/pr08/*.java
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -cp out ru.edu.pr08.SelfCheck "$@"
