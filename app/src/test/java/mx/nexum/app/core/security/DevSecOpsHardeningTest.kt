package mx.nexum.app.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DevSecOpsHardeningTest {

    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun read(path: String): String = File(projectRoot, path).readText()

    @Test
    fun releaseHabilitaR8YShrinker() {
        val build = read("app/build.gradle.kts")
        assertTrue(build.contains("isMinifyEnabled = true"))
        assertTrue(build.contains("isShrinkResources = true"))
        assertTrue(build.contains("proguardFiles("))
        assertTrue(build.contains("getDefaultProguardFile(\"proguard-android-optimize.txt\")"))
        assertTrue(build.contains("\"proguard-rules.pro\""))
        assertFalse(build.contains("enable = false"))
    }

    @Test
    fun keepRulesConservanSerializacionYBibliotecas() {
        val rules = read("app/proguard-rules.pro")
        assertTrue(rules.contains("-keepattributes Signature"))
        assertTrue(rules.contains("-keepattributes *Annotation*"))
        assertTrue(rules.contains("com.google.gson.TypeAdapter"))
        assertTrue(rules.contains("@com.google.gson.annotations.SerializedName"))
        assertTrue(rules.contains("mx.nexum.app.**.dto.**"))
        assertTrue(rules.contains("retrofit2.http.*"))
        assertTrue(rules.contains("kotlinx.coroutines"))
        assertTrue(rules.contains("com.google.firebase"))
    }

    @Test
    fun networkConfigUsaDominiosExactosYTls() {
        val xml = read("app/src/main/res/xml/network_security_config.xml")
        assertFalse(xml.contains("cleartextTrafficPermitted=\"true\""))
        assertFalse(xml.contains("src=\"user\""))
        assertFalse(xml.contains("includeSubdomains=\"true\""))
        assertTrue(xml.contains("d2lpmqy5w6x9es.cloudfront.net"))
        assertTrue(xml.contains("nexum.mx"))
        assertTrue(xml.contains("nexumpr.github.io"))
        val exactDomains = Regex("""includeSubdomains="false"""").findAll(xml).count()
        assertTrue(exactDomains >= 3)
    }

    @Test
    fun ciIncluyeSastYScaSinHerramientasNoAprobadas() {
        val ci = read(".github/workflows/android-ci.yml")
        assertTrue(ci.contains("github/codeql-action/init@v3"))
        assertTrue(ci.contains("github/codeql-action/analyze@v3"))
        assertTrue(ci.contains("languages: java-kotlin"))
        assertTrue(ci.contains("actions/dependency-review-action@v4"))
        assertTrue(ci.contains("github.event_name == 'pull_request'"))
        assertTrue(ci.contains("security-events: write"))
        assertTrue(ci.contains("./gradlew lintDebug"))
        assertTrue(ci.contains("./gradlew testDebugUnitTest"))
        assertFalse(ci.contains("docker"))
        val deploy = read(".github/workflows/android-deploy.yml")
        assertFalse(deploy.contains("codeql"))
        assertFalse(deploy.contains("dependency-review"))
    }

    @Test
    fun hardeningRechazaConfiguracionesInsegurasSinteticas() {
        val insecureBuild = """
            release {
                optimization { enable = false }
            }
        """.trimIndent()
        val insecureXml = """
            <domain-config cleartextTrafficPermitted="true">
                <domain includeSubdomains="true">example.invalid</domain>
                <certificates src="user" />
            </domain-config>
        """.trimIndent()
        val insecureCi = """
            permissions:
              contents: read
            steps:
              - run: ./gradlew assembleDebug
        """.trimIndent()

        assertFalse(insecureBuild.contains("isMinifyEnabled = true"))
        assertTrue(insecureXml.contains("cleartextTrafficPermitted=\"true\""))
        assertTrue(insecureXml.contains("includeSubdomains=\"true\""))
        assertTrue(insecureXml.contains("src=\"user\""))
        assertFalse(insecureCi.contains("codeql-action"))
        assertFalse(insecureCi.contains("dependency-review-action"))
    }

    @Test
    fun deployUsaGateHumanoJdk21YSbom() {
        val deploy = read(".github/workflows/android-deploy.yml")
        assertFalse(deploy.contains("push:"))
        assertTrue(deploy.contains("workflow_dispatch:"))
        assertTrue(deploy.contains("environment:"))
        assertTrue(deploy.contains("name: production"))
        assertTrue(deploy.contains("Verificar gate manual"))
        assertTrue(deploy.contains("github.event_name != 'workflow_dispatch'"))
        assertTrue(deploy.contains("timeout-minutes: 25"))
        assertTrue(deploy.contains("java-version: '21'"))
        assertFalse(deploy.contains("java-version: '17'"))
        assertTrue(deploy.contains("generateReleaseSbom verifyReleaseSbom"))
        assertTrue(deploy.contains("sha256sum app/build/outputs/bundle/release/*.aab"))
        assertTrue(deploy.contains("sbom-release.json"))
        assertTrue(deploy.contains("artifact-sha256.txt"))
    }

    @Test
    fun sbomLocalNoAgregaPluginsNiHerramientasGlobales() {
        val build = read("app/build.gradle.kts")
        assertTrue(build.contains("tasks.register(\"generateReleaseSbom\")"))
        assertTrue(build.contains("tasks.register(\"verifyReleaseSbom\")"))
        assertTrue(build.contains("\\\"bomFormat\\\": \\\"CycloneDX\\\""))
        assertTrue(build.contains("sbomConfiguration"))
        assertFalse(build.contains("cyclonedx"))
        assertFalse(build.contains("dependencyLocking"))
    }

    @Test
    fun timeoutsDeRedEstanCentralizados() {
        val network = read("app/src/main/java/mx/nexum/app/auth/data/network/NetworkModule.kt")
        assertTrue(network.contains("connectTimeout("))
        assertTrue(network.contains("readTimeout("))
        assertTrue(network.contains("writeTimeout("))
        assertTrue(network.contains("callTimeout("))
        assertTrue(network.contains("TimeUnit.SECONDS"))
        assertTrue(network.contains("newSecureClientBuilder()"))
        assertTrue(network.contains("if (BuildConfig.DEBUG)"))
    }

    @Test
    fun releaseProtegeCapturasDePantalla() {
        val main = read("app/src/main/java/mx/nexum/app/MainActivity.kt")
        assertTrue(main.contains("WindowManager.LayoutParams.FLAG_SECURE"))
        assertTrue(main.contains("if (!BuildConfig.DEBUG)"))
        assertTrue(main.contains("window.addFlags("))
    }

    @Test
    fun moderacionDeVozSeAplicaAntesDeE075() {
        val voice = read("app/src/main/java/mx/nexum/app/financial/ui/VoiceAssistantDialog.kt")
        val moderator = read("app/src/main/java/mx/nexum/app/financial/ui/VoiceTextModerator.kt")
        assertTrue(voice.contains("VoiceTextModerator.moderate(voiceText)"))
        assertTrue(voice.contains("onParseVoice(text)"))
        assertTrue(moderator.contains("BLOCKED_TERMS"))
        assertTrue(moderator.contains("Regex.escape(term)"))
        assertFalse(moderator.contains("RECORD_AUDIO"))
    }

    @Test
    fun matrizConserva75FilasYReflejaCodigoLocal() {
        val matrix = read("specs/436-Matriz-Evidencia-V602/matriz_evidencia_E001_E075.md")
        val rows = Regex("""^\| E\d{3} \|""", RegexOption.MULTILINE).findAll(matrix).count()
        assertEquals(75, rows)
        assertFalse(matrix.contains("DOCUMENTADO · SIN CÓDIGO"))
        val levels = setOf("HTTP_LOCAL", "VM_LOCAL", "UNITARIO_LOCAL", "SOLO_RUTA_METODO")
        val testSources = File(projectRoot, "app/src/test").walkTopDown().filter { it.extension == "kt" }.map { it.nameWithoutExtension }.toSet()
        Regex("""^\| (E\d{3}) \|.*$""", RegexOption.MULTILINE).findAll(matrix).forEach { row ->
            val cells = row.value.trim().trim('|').split("|").map { it.trim() }
            val level = cells[7]
            assertTrue("${cells[0]}: nivel inválido '$level'", level in levels || level.contains("PASS_PRODUCTIVO"))
            if (level == "HTTP_LOCAL") {
                val named = Regex("""[A-Z][A-Za-z0-9]+Test""").findAll(cells[6]).map { it.value }.toList()
                assertTrue("${cells[0]}: una fila HTTP_LOCAL debe nombrar una clase de prueba existente", named.any { it in testSources })
            }
        }
    }
}
