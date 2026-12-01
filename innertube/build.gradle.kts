import java.util.Properties

plugins {
    id("com.android.library")
    alias(libs.plugins.kotlin.serialization)
}

val localConfig = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val innerTubeApiKey = localConfig.getProperty("INNERTUBE_API_KEY")?.takeIf { it.isNotBlank() }
    ?: providers.gradleProperty("INNERTUBE_API_KEY").orNull?.takeIf { it.isNotBlank() } ?: System.getenv("INNERTUBE_API_KEY") ?: ""
val quotedInnerTubeKey = "\"" + innerTubeApiKey.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.music.innertube"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        buildConfigField("String", "INNERTUBE_API_KEY", quotedInnerTubeKey)
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.json)
    implementation(libs.ktor.client.encoding)
    implementation(libs.brotli)
    // implementation("com.github.bravepipeproject:extractor") {
    //     exclude(group = "com.google.protobuf", module = "protobuf-java")
    // }
    implementation(libs.newpipeextractor) {
        exclude(group = "com.google.protobuf", module = "protobuf-java")
    }
    implementation(libs.pipepipe.extractor) {
        exclude(group = "com.google.protobuf", module = "protobuf-java")
    }
    implementation("com.github.TeamNewPipe:nanojson:c7a6c1c08d16b6d5ecded34758e6415e07be2166")
    testImplementation(libs.junit)

    coreLibraryDesugaring(libs.desugaring)
}
