#!/usr/bin/env bash
# Runs every scenario of the README from a clean state and saves its console output in recordings/.
# Needs GRADLE_AFTER, see after.sh. Of the lines of tasks that ran, only those of test tasks are kept.
set -u
cd "$(dirname "$0")"
mkdir -p recordings

record() {
    local name=$1
    shift
    rm -rf build ./*/build
    echo "\$ $*" > "recordings/$name.txt"
    "$@" --console=plain 2>&1 \
        | sed -e "s#$PWD#/path/to/android-test-failures-demo#g" -e "s#$GRADLE_AFTER#/path/to/gradle-pr40043#g" \
        | grep -vE '^> Task :.*(NO-SOURCE|UP-TO-DATE|SKIPPED)$' \
        | awk '!/^> Task :[a-z]+:[a-zA-Z0-9]+$/ || /:test([A-Za-z]*UnitTest)?$/' \
        >> "recordings/$name.txt"
}

./before.sh help -q > /dev/null
./after.sh help -q > /dev/null

record 1-before ./before.sh test
record 2-before-continue ./before.sh test --continue
record 3-after ./after.sh test
record 4-after-no-continue ./after.sh test --no-continue
