buildscript {
    dependencies {
        classpath(libs.google.services)
        classpath(libs.androidx.navigation.safe.args.gradle.plugin)
    }
}


plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.gms.google.services) apply false
    alias(libs.plugins.google.firebase.crashlytics) apply false
    alias(libs.plugins.android.library) apply false
    kotlin("jvm") version "2.5.0" apply false
    id("com.google.devtools.ksp") version "2.3.9" apply false
    id("androidx.room3") version "3.0.3" apply false
//    id("com.google.dagger.hilt.android") version "2.61" apply false
}