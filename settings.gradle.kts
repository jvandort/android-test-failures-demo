pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android-test-failures-demo"

include(":app", ":feature", ":core")

// Custom entries in HTML test reports are new in Gradle 9.10, and report-entries doesn't compile without them.
val hasCustomReportEntries = try {
    Class.forName("org.gradle.api.tasks.testing.CustomHtmlReportEntries")
    true
} catch (e: ClassNotFoundException) {
    false
}
if (hasCustomReportEntries) {
    includeBuild("report-entries")
}
