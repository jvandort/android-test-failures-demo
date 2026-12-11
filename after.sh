#!/usr/bin/env bash
# Runs the build with Gradle built from https://github.com/gradle/gradle/pull/40043, which also
# contains https://github.com/gradle/gradle/pull/39963. Set GRADLE_AFTER to that installation.
: "${GRADLE_AFTER:?Set GRADLE_AFTER to a Gradle installation built from PR 40043, see the README}"
cd "$(dirname "$0")" && exec "$GRADLE_AFTER/bin/gradle" "$@"
