#!/bin/sh
set -eu
cd "$(dirname "$0")"
for p in pr3-4 pr5 pr6 pr7 pr8 pr9-12/pr9 pr9-12/pr10 pr9-12/pr11 pr9-12/pr12 pr13-16/pr13 pr13-16/pr14 pr13-16/pr15 pr13-16/pr16; do
  echo "==== $p ===="
  sh "$p/run_selfcheck.sh"
done
