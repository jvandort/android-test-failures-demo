plugins {
    id("com.android.application")
}

android {
    namespace = "demo.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "demo.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    flavorDimensions += "plan"
    productFlavors {
        create("free") {
            dimension = "plan"
        }
        create("paid") {
            dimension = "plan"
        }
    }

    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}

dependencies {
    implementation(project(":feature"))
    implementation(project(":core"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
