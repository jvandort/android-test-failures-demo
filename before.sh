#!/usr/bin/env bash
# Runs the build with Gradle 9.9.3, before the changes.
cd "$(dirname "$0")" && exec ./gradlew "$@"
