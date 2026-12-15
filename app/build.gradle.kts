import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.roborazzi)
}

// Conta Google (spec 004, ADR 0014): o google-services.json é da autora e nunca vai para o git.
// Sem ele o app compila e a conta aparece como indisponível (BuildConfig.HAS_ACCOUNT).
val hasAccountConfig = file("google-services.json").exists()
if (hasAccountConfig) apply(plugin = "com.google.gms.google-services")

// Chaves dos serviços online (ADR 0011): só de local.properties ou do ambiente, nunca do git.
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun onlineKey(property: String, env: String): String =
    (localProperties.getProperty(property) ?: System.getenv(env) ?: "").trim()
        .replace("\\", "\\\\").replace("\"", "\\\"")

val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

// Versão dos APKs de teste: aumentar a cada envio (1.0.0, 1.0.1, 1.0.2...). O APK sai com ela
// no nome, ex.: cozy-little-corner-1.0.2-debug.apk.
val appVersionName = "1.0.6"
val appVersionCode = 7

base {
    archivesName.set("cozy-little-corner-$appVersionName")
}

android {
    namespace = "com.diariojaque"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.diariojaque"
        minSdk = 26
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Cada teste instrumentado começa com o app limpo (Test Orchestrator).
        testInstrumentationRunnerArguments["clearPackageData"] = "true"
        // Vazias quando ausentes: o serviço aparece como indisponível (FR-203, FR-204).
        buildConfigField("boolean", "HAS_ACCOUNT", hasAccountConfig.toString())
        buildConfigField("String", "TMDB_TOKEN", "\"${onlineKey("tmdb.token", "TMDB_TOKEN")}\"")
    }

    signingConfigs {
        create("release") {
            if (keystoreProperties.isNotEmpty()) {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    // Cenários de teste usados tanto no Robolectric quanto no aparelho (ex.: migração 1 → 2).
    sourceSets {
        getByName("test").kotlin.directories.add("src/sharedTest/java")
        getByName("androidTest").kotlin.directories.add("src/sharedTest/java")
        // MigrationTestHelper no Robolectric lê os esquemas exportados dos assets do app; por isso
        // eles entram só no build debug (nunca no release nem no smoke).
        getByName("debug").assets.directories.add("$projectDir/schemas")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
        // Igual ao release (R8 + recursos encolhidos), mas assinado com a chave de debug e com
        // outro pacote: serve só para o teste de fumaça local do R8 (T150), nunca para distribuir.
        create("smoke") {
            initWith(getByName("release"))
            applicationIdSuffix = ".smoke"
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
        unitTests {
            isIncludeAndroidResources = true
        }
    }

    lint {
        warningsAsErrors = true
        abortOnError = true
        checkDependencies = false
        // Pinned versions are chosen deliberately in libs.versions.toml (research.md §R1).
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi")
    }
}

// The release APK must never be signed with a debug key (research.md §R17).
tasks.matching { it.name == "packageRelease" || it.name == "assembleRelease" }.configureEach {
    doFirst {
        check(keystoreProperties.isNotEmpty()) {
            "keystore.properties ausente: copie keystore.properties.example e aponte para um keystore local."
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

roborazzi {
    outputDir.set(file("src/test/snapshots"))
}

// Capturas de referência fazem parte do portão de qualidade (Princípio IX).
tasks.named("check") { dependsOn("verifyRoborazziDebug") }

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
    implementation(project(":domain"))
    lintChecks(project(":lint-rules"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.androidx.test.ext.junit)
    debugImplementation(libs.compose.ui.test.manifest)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.espresso)
    androidTestUtil(libs.androidx.test.orchestrator)
    androidTestUtil(libs.androidx.test.services)
}
