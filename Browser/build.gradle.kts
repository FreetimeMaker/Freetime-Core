plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

// The Compose plugin leaves this device-test-only task's output unconfigured.
// Browser's device tests have no Compose resources; revisit when adding any.
tasks
    .matching {
        it.name == "copyAndroidDeviceTestComposeResourcesToAndroidAssets"
    }
    .configureEach { enabled = false }

kotlin {
    androidLibrary {
        namespace = "com.freetime.browser"
        compileSdk {
            version =
                release(libs.versions.compileSdk.get().toInt()) {
                    minorApiLevel = libs.versions.compileSdkMinor.get().toInt()
                }
        }
        minSdk = libs.versions.minSdk.get().toInt()
        testNamespace = "com.freetime.browser.test"
        withHostTestBuilder {}.configure {}
        withDeviceTestBuilder {}
            .configure {
                applicationId = "com.freetime.browser.test"
                instrumentationRunner =
                    "androidx.test.runner.AndroidJUnitRunner"
            }
    }
    jvm("desktop")
    jvmToolchain(17)
    sourceSets {
        commonMain.dependencies {
            api(project(":Core"))
            implementation(compose.runtime)
            implementation(compose.ui)
            implementation(compose.foundation)
            implementation(project(":Design"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
        commonTest.dependencies { implementation(kotlin("test")) }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.runner)
            implementation(libs.androidx.test.ext.junit)
            implementation(
                project.dependencies.platform(libs.androidx.compose.bom),
            )
            implementation("androidx.compose.ui:ui-test-junit4")
            implementation("androidx.compose.ui:ui-test-manifest")
        }
    }
}
