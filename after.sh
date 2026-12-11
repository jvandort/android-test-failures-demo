#!/usr/bin/env bash
# Runs the build with Gradle 9.10.0-milestone-1, which contains https://github.com/gradle/gradle/pull/39963
# and https://github.com/gradle/gradle/pull/40043. It uses a second copy of the Gradle wrapper, in gradle/after,
# so that ./gradlew stays on the current release. The wrapper reads the properties file next to its jar.
cd "$(dirname "$0")" && exec "${JAVA_HOME:+$JAVA_HOME/bin/}java" -Xmx64m -Xms64m -jar gradle/after/gradle-wrapper.jar "$@"
