import java.util.Properties

plugins {
	alias(libs.plugins.android.application)
	alias(libs.plugins.kotlin.compose)
	alias(libs.plugins.kotlin.serialization)
	alias(libs.plugins.google.gms.google.services)
	alias(libs.plugins.google.firebase.crashlytics)
	id("com.google.devtools.ksp")
	id("kotlin-parcelize")
	id("androidx.navigation.safeargs")
	id("androidx.room3")
//	id("com.google.dagger.hilt.android")
}
room3 {
	schemaDirectory("$projectDir/schemas")
}
android {
	namespace = "com.miyuyan.sysuer"
	compileSdk = 37

	defaultConfig {
		val generation = "2"
		val major = "4"
		val minor = "0"
		val beta = false
		buildConfigField("int", "VERSION_GENERATION", generation)
		buildConfigField("int", "VERSION_MAJOR", major)
		buildConfigField("int", "VERSION_MINOR", minor)
		applicationId = "com.miyuyan.sysuer"
		minSdk = 26
		targetSdk = 37
		versionCode = 1946
		versionName = "${generation}.${major}.${minor}${if (beta) "-beta" else ""}"
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
	}

	val keystoreProperties = Properties()
	val keystorePropertiesFile = rootProject.file("keystore.properties")
	if (keystorePropertiesFile.exists()) {
		keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
	}
	val releaseStoreFile = keystoreProperties.getProperty("storeFile")
		?: System.getenv("SYSUER_STORE_FILE")
	val releaseStorePassword = keystoreProperties.getProperty("storePassword")
		?: System.getenv("SYSUER_STORE_PASSWORD")
	val releaseKeyAlias = keystoreProperties.getProperty("keyAlias")
		?: System.getenv("SYSUER_KEY_ALIAS")
	val releaseKeyPassword = keystoreProperties.getProperty("keyPassword")
		?: System.getenv("SYSUER_KEY_PASSWORD")
	val hasReleaseSigning = !releaseStoreFile.isNullOrBlank() &&
		!releaseStorePassword.isNullOrBlank() &&
		!releaseKeyAlias.isNullOrBlank() &&
		!releaseKeyPassword.isNullOrBlank()

	signingConfigs {
		if (hasReleaseSigning) {
			create("release") {
				storeFile = rootProject.file(releaseStoreFile)
				storePassword = releaseStorePassword
				keyAlias = releaseKeyAlias
				keyPassword = releaseKeyPassword
			}
		}
	}

	buildTypes {
		release {
			if (hasReleaseSigning) {
				signingConfig = signingConfigs.getByName("release")
			}
			isMinifyEnabled = true
			isShrinkResources = true
			proguardFiles(
					getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
			)
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_25
		targetCompatibility = JavaVersion.VERSION_25
	}
	buildFeatures {
		viewBinding = true
		dataBinding = true
		compose = true
		aidl = true
		buildConfig = true
	}
	buildToolsVersion = "37.0.0"
	packaging {
		jniLibs {
			pickFirsts += setOf("**/lib/**")
		}
	}
	compileSdkMinor = 2
}
dependencies {
	implementation(libs.androidx.activity.ktx)
	implementation(libs.androidx.adaptive.navigation3)
	implementation(libs.androidx.animation)
	implementation(libs.androidx.datastore.preferences.rxjava3)
	implementation(libs.androidx.lifecycle.viewmodel.navigation3)
	implementation(libs.androidx.material3)
	implementation(libs.androidx.navigation3.runtime)
	implementation(libs.androidx.navigation3.ui)
	implementation(libs.androidx.preference.ktx)
	implementation(libs.androidx.room3.runtime)
	implementation(libs.androidx.runtime.livedata)
	implementation(libs.glide)
	implementation(libs.kotlin.reflect)
	implementation(libs.kotlin.stdlib)
	implementation(libs.kotlinx.serialization.json)
//    implementation(libs.haze)
	implementation(libs.material.icons.extended)
	implementation(libs.multiplatform.markdown.renderer)
	implementation(libs.multiplatform.markdown.renderer.m3)
	implementation(libs.okhttp)
	implementation(libs.okio)
	implementation(libs.appcompat)
	implementation(libs.core.splashscreen)
	implementation(libs.constraintlayout)
	implementation(libs.lifecycle.livedata.ktx)
	implementation(libs.lifecycle.viewmodel.ktx)
	implementation(libs.navigation.fragment)
	implementation(libs.navigation.ui)
	implementation(libs.activity)
	implementation(libs.annotation)
	implementation(libs.lifecycle.runtime.ktx)
	implementation(libs.activity.compose)
	implementation(libs.coil.compose)
	implementation(libs.richtext.ui.material3)
	implementation(libs.rxandroid)
	implementation(libs.tink.android)
	implementation(libs.ui)
	implementation(libs.ui.graphics)
	implementation(libs.ui.tooling.preview)
	implementation(libs.foundation)
	implementation(libs.material3)
	implementation(libs.preference)
	implementation(libs.work.runtime)
	implementation(libs.material.preference) {
		exclude("dev.rikka.rikkax.appcompat", "appcompat")
	}
	implementation(libs.dev.material) {
		exclude("dev.rikka.rikkax.appcompat", "appcompat")
	}
	implementation(libs.firebase.crashlytics)
	implementation(libs.firebase.analytics)
//	implementation(libs.markwon)
//	implementation(libs.ext.tables)
//	implementation(libs.ext.strikethrough)
	implementation(libs.google.material)
	implementation(libs.recyclerview)
//	implementation(libs.recycler)
//	implementation(libs.recycler.table)
//	implementation(libs.inline.parser)
	implementation(libs.androidx.core.remoteviews)
	implementation(libs.androidx.fragment)
	implementation(libs.zxing.core)
	testImplementation(libs.junit)
	androidTestImplementation(libs.ext.junit)
	androidTestImplementation(libs.espresso.core)
	androidTestImplementation(platform(libs.compose.bom))
	androidTestImplementation(libs.ui.test.junit4)
	// debugImplementation(libs.leakcanary)
	debugImplementation(libs.ui.tooling)
	debugImplementation(libs.ui.test.manifest)
	implementation(libs.api)
	implementation(libs.provider)
//	implementation(libs.html)
	implementation(platform(libs.editor.bom))
	implementation(libs.editor)
	implementation(libs.language.textmate)
	implementation(project(":CalendarView"))
	implementation(project(":compose-preference"))
	implementation(libs.okhttp.java.net.cookiejar)
//	implementation(libs.miuix.blur.android)
	implementation(libs.miuix.ui)
	implementation(libs.miuix.preference)
	implementation(libs.miuix.icons)
	implementation(libs.miuix.blur)
	implementation(libs.miuix.glass)
	implementation(libs.miuix.material)
//	implementation(libs.miuix.navigation3.ui){
//		exclude(group = "androidx.navigation3")
//	}
	implementation(libs.miuix.squircle)
	implementation(libs.coui)
	implementation(libs.coui.material3)
	implementation(libs.coui.icons)
	implementation(libs.coui.preference)
	ksp(libs.androidx.room3.compiler)
	implementation(libs.richtext.commonmark)
	implementation(libs.hilt.android)
	ksp(libs.hilt.android.compiler)
	implementation(libs.hiddenapibypass)
	implementation(libs.ksoup)
	implementation(libs.ktor.client.cio)
	implementation(libs.androidx.webkit)
	implementation(libs.backdrop)  // 玻璃效果引擎
	implementation(libs.shapes)    // Capsule 等形状
//	implementation(libs.kotlin.metadata.jvm)
}