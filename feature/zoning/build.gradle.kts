plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "at.fhooe.sail.cas.zoning"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 36
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":feature:poi"))
    implementation(project(":dsl-parser"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.geopackage.android)
    implementation(libs.uber.h3)
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
}
