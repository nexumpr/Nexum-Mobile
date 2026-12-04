import java.io.File

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
} else {
    // Sin este archivo la app compila sin configuración de Firebase y FCM no puede obtener token
    // (defecto de 1.1.1 en Google Play). Los artefactos de release nunca deben generarse así.
    val releaseArtifactRequested = gradle.startParameter.taskNames.any {
        (it.contains("Release", ignoreCase = true) || it.contains("bundle", ignoreCase = true)) &&
            !it.contains("Sbom", ignoreCase = true)
    }
    if (releaseArtifactRequested) {
        throw GradleException("Falta app/google-services.json: un release sin configuración de Firebase no puede recibir push.")
    }
}

android {
    namespace = "mx.nexum.app"

    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    val runNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()
    val computedVersionCode = if (runNumber != null) {
        100 + runNumber
    } else {
        138
    }

    defaultConfig {
        applicationId = "com.nexum.nexum"
        minSdk = 26
        targetSdk = 36
        versionCode = computedVersionCode
        versionName = "1.1.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Configuración de firma para Google Play
    val keystoreFile = System.getenv("KEYSTORE_FILE")

    if (keystoreFile != null) {
        signingConfigs {
            create("release") {
                storeFile = file(keystoreFile)

                storePassword = requireNotNull(
                    System.getenv("KEYSTORE_PASSWORD")
                ) {
                    "Falta la variable KEYSTORE_PASSWORD"
                }

                keyAlias = requireNotNull(
                    System.getenv("KEY_ALIAS")
                ) {
                    "Falta la variable KEY_ALIAS"
                }

                keyPassword = requireNotNull(
                    System.getenv("KEY_PASSWORD")
                ) {
                    "Falta la variable KEY_PASSWORD"
                }
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            if (keystoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.composeIcons.tabler)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

afterEvaluate {
    val sbomTaskRequested = gradle.startParameter.taskNames.any { taskName ->
        taskName.contains("Sbom", ignoreCase = true)
    }
    val releaseSbomCoordinates = if (sbomTaskRequested) {
        val sbomConfiguration = configurations.findByName("releaseRuntimeClasspath")
            ?: configurations.findByName("runtimeClasspath")
            ?: error("No se encontró configuración resoluble para SBOM.")
        sbomConfiguration.resolvedConfiguration.resolvedArtifacts
            .asSequence()
            .map { artifact ->
                val id = artifact.moduleVersion.id
                "${id.group}|${id.name}|${id.version}"
            }
            .distinct()
            .sorted()
            .toList()
    } else {
        emptyList()
    }
    val sbomOutputFile = File(layout.buildDirectory.file("reports/sbom-release.json").get().asFile.absolutePath)

    tasks.register("generateReleaseSbom") {
        outputs.file(sbomOutputFile)
        doLast {
            fun escape(value: String): String = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
            val componentsJson = releaseSbomCoordinates
                .map { coordinate ->
                    val parts = coordinate.split("|", limit = 3)
                    Triple(parts[0], parts[1], parts[2])
                }
                .joinToString(separator = ",\n    ", prefix = "    ", postfix = "") { (group, name, version) ->
                    val purl = "pkg:maven/${group.replace('.', '/')}/$name@$version"
                    "{\"type\":\"library\",\"bom-ref\":\"${escape(purl)}\",\"name\":\"${escape(name)}\",\"version\":\"${escape(version)}\",\"purl\":\"${escape(purl)}\"}"
                }
            val json = buildString {
                appendLine("{")
                appendLine("  \"bomFormat\": \"CycloneDX\",")
                appendLine("  \"specVersion\": \"1.5\",")
                appendLine("  \"version\": 1,")
                appendLine("  \"metadata\": {")
                appendLine("    \"component\": {")
                appendLine("      \"type\": \"application\",")
                appendLine("      \"bom-ref\": \"pkg:generic/nexum-mobile@1.1.2\",")
                appendLine("      \"name\": \"Nexum-Mobile\",")
                appendLine("      \"version\": \"1.1.2\"")
                appendLine("    }")
                appendLine("  },")
                appendLine("  \"components\": [")
                append(componentsJson)
                appendLine()
                appendLine("  ]")
                appendLine("}")
            }
            sbomOutputFile.parentFile.mkdirs()
            sbomOutputFile.writeText(json)
        }
    }

    tasks.register("verifyReleaseSbom") {
        inputs.file(sbomOutputFile)
        mustRunAfter("generateReleaseSbom")
        doLast {
            require(sbomOutputFile.length() > 0) { "SBOM vacío." }
            val text = sbomOutputFile.readText()
            require(text.contains("\"bomFormat\": \"CycloneDX\"")) { "SBOM sin bomFormat CycloneDX." }
            require(text.contains("\"components\"")) { "SBOM sin componentes." }
        }
    }
}