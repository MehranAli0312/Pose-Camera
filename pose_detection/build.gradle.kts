plugins {
    alias(libs.plugins.android.dynamic.feature)
}

android {
    namespace = "com.aipose.camera.posematch.posedetection"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":app"))
    implementation(libs.mlkit.pose)
    implementation(libs.androidx.camera.core)
}
