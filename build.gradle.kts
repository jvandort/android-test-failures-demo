// The same check as in settings.gradle.kts. buildscript {} is compiled on its own, so it can't share a val.
buildscript {
    val hasCustomReportEntries = try {
        Class.forName("org.gradle.api.tasks.testing.CustomHtmlReportEntries")
        true
    } catch (e: ClassNotFoundException) {
        false
    }
    if (hasCustomReportEntries) {
        dependencies {
            classpath("demo:report-entries")
        }
    }
}

plugins {
    id("com.android.application") version "9.5.2" apply false
    id("com.android.library") version "9.5.2" apply false
    id("org.jetbrains.kotlin.jvm") version "2.2.10" apply false
}

val hasCustomReportEntries = try {
    Class.forName("org.gradle.api.tasks.testing.CustomHtmlReportEntries")
    true
} catch (e: ClassNotFoundException) {
    false
}
if (hasCustomReportEntries) {
    allprojects {
        apply(plugin = "demo.screenshot-report")
    }
}

tasks.register<TestReport>("testReport") {
    description = "Combines the results of every unit test task into one report."
    destinationDirectory = layout.buildDirectory.dir("reports/tests/all")
    // AGP registers its unit test tasks after the projects are evaluated, so look them up only when Gradle resolves
    // the file collection.
    testResults.from(
        Callable {
            subprojects.flatMap { project -> project.tasks.withType<Test>().map { it.binaryResultsDirectory } }
        }
    )
}
