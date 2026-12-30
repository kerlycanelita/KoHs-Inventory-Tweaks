#!/usr/bin/env bash
# check-hooks.sh [versions]: every hook of both halves against the jars of the game, without starting it.
# Build the versions first: Herzium's hooks are read from the generated sources. Three at a time (JOBS).
cd "$(dirname "$0")/.."
PY="${PYTHON:-python}"
M="$HOME/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft"
mkdir -p tmp/logs

one() {
  local v=$1 client common tree log bad=0 dir name
  if [[ $v == 1.21* ]]; then
    dir=$(ls -d "$M/minecraft-clientonly/$v-loom.mappings"*layered* | head -1); name=$(basename "$dir")
    client="$dir/minecraft-clientonly-$name.jar"; common="$M/minecraft-common/$name/minecraft-common-$name.jar"
  else
    client="$M/minecraft-clientonly-deobf/$v/minecraft-clientonly-deobf-$v.jar"; common="$M/minecraft-common-deobf/$v/minecraft-common-deobf-$v.jar"
  fi
  case $v in 26.1*) tree=inventory/src/client/java;; 26.4*) tree=inventory/ported/26.4/java;; *) tree=inventory/ported/$v/java;; esac
  log=tmp/logs/hooks-$v.txt; : > "$log"
  for half in "$tree/dev/zymekoh/kohsinventorytweaks/mixin" "version/$v/build/generated/sources/herzium/client/dev/zymekoh/herzium/mixin"; do
    "$PY" inventory/tools/verify-mixin-targets.py --source-root . --mixin-dir "$half" --minecraft-jar "$client" --extra-jar "$common" >> "$log" 2>&1 || bad=1
  done
  grep -E "^(checked|FAIL|no )" "$log" | cut -c1-210 | sed "s/^/$v: /"
  [ $bad = 0 ] && echo "$v: every hook resolves" || echo "$v: PROBLEMS, see $log"
  return $bad
}

failed=0
for v in ${@:-1.21.11 26.1 26.1.1 26.1.2 26.2 26.3 26.4 26.4.1}; do
  while [ "$(jobs -rp | wc -l)" -ge "${JOBS:-3}" ]; do wait -n || failed=1; done
  one "$v" &
done
while [ "$(jobs -rp | wc -l)" -gt 0 ]; do wait -n || failed=1; done
exit $failed
