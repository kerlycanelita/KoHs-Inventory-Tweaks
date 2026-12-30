#!/usr/bin/env bash
# build-versions.sh [versions]: the mod for each Minecraft version, one at a time (JOBS=2 for two), and what failed.
# The jars end in version/<version>/build/libs. BUNDLE=false leaves Crystal Tweaks out.
# It needs a Java 25 JDK in JAVA_HOME_25 or JAVA_HOME, and Python (PYTHON names it when it is not "python"), which writes
# the copy of the inventory each version compiles.
cd "$(dirname "$0")/.."; root=$(pwd); export JAVA_HOME="${JAVA_HOME_25:-$JAVA_HOME}"
"${PYTHON:-python}" inventory/port.py > /dev/null || exit 1
list=${*:-"1.21.11 26.1 26.1.1 26.1.2 26.2 26.3 26.4 26.4.1"}; mkdir -p tmp/logs
number=$(grep -oP '^mod_version=\K.*' gradle.properties | tr -d '\r'); g98=$(ls -d ~/.gradle/wrapper/dists/gradle-9.8.1-bin/*/gradle-9.8.1 2>/dev/null | head -1)
one() { v=$1; gradle=./gradlew; extra=""; dir=version/official26; loom=1.17.17
  case $v in 1.21.11) mm=17.0.0; dir=version; loom=1.16.0-alpha.10;; 26.1*) mm=18.0.0;; 26.2) mm=20.0.1;; 26.3) mm=21.0.0-beta.1;;
    26.4*) mm=22.0.0-rc.1; loom=1.19.7; gradle="$g98/bin/gradle"; extra="-Ploader_version=0.20.1";; *) echo "$v: not a version of this mod"; return;; esac
  log="$root/tmp/logs/$v.log"
  "$gradle" -p "$dir" ${TASK:-build} -Pminecraft_version=$v -Pmodmenu_version=$mm -Ploom_version=$loom $extra "-Pbundle=${BUNDLE:-true}" "-Dorg.gradle.java.home=$JAVA_HOME" \
    "--project-cache-dir=$root/tmp/gradle-$v" --console=plain --no-daemon --max-workers=3 > "$log" 2>&1
  if [ $? -eq 0 ]; then jar="version/$v/build/libs/kohs-inventory-tweaks-$number+mc$v.jar"; echo "$v: ok $(stat -c %s "$jar" 2>/dev/null) bytes"
  else echo "$v: FAILED ($(grep -c 'error:' "$log") errors, $log)"; grep -E "error:|went wrong|Could not" -A2 "$log" | grep -v "^--" | sort -u | head -${ERRORS:-30}; fi; }
running=0; for v in $list; do one "$v" & running=$((running + 1)); [ $((running % ${JOBS:-1})) = 0 ] && wait; done; wait
