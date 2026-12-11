plugins {
    `java-gradle-plugin`
}

group = "demo"

gradlePlugin {
    plugins {
        create("screenshotReport") {
            id = "demo.screenshot-report"
            implementationClass = "demo.report.ScreenshotReportPlugin"
        }
    }
}
