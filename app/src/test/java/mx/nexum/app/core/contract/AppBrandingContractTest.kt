package mx.nexum.app.core.contract

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AppBrandingContractTest {
    private val projectRoot: File = run {
        var current: File? = File(System.getProperty("user.dir") ?: ".")
        while (current != null && !File(current, "settings.gradle.kts").exists()) {
            current = current.parentFile
        }
        current ?: File(".")
    }

    private fun source(path: String) = File(projectRoot, path).readText()

    @Test
    fun adaptiveIconUsaSoloRecursosNexum() {
        val launcher = source("app/src/main/res/mipmap-anydpi/ic_launcher.xml")
        val round = source("app/src/main/res/mipmap-anydpi/ic_launcher_round.xml")
        val foreground = source("app/src/main/res/drawable/nexum_icon_foreground.xml")
        val background = source("app/src/main/res/drawable/nexum_icon_background.xml")

        listOf(launcher, round).forEach { icon ->
            assertTrue(icon.contains("android:drawable=\"@drawable/nexum_icon_background\""))
            assertTrue(icon.contains("android:drawable=\"@drawable/nexum_icon_foreground\""))
            assertFalse(icon.contains("ic_launcher_foreground"))
            assertFalse(icon.contains("ic_launcher_background"))
            assertFalse(icon.contains("<monochrome"))
        }
        assertTrue(foreground.contains("android:insetLeft=\"21dp\""))
        assertTrue(foreground.contains("android:insetRight=\"21dp\""))
        assertTrue(foreground.contains("android:insetTop=\"15dp\""))
        assertTrue(foreground.contains("android:insetBottom=\"15dp\""))
        assertTrue(foreground.contains("android:gravity=\"fill\""))
        assertTrue(foreground.contains("android:src=\"@drawable/nexum_icon\""))
        assertFalse(Regex("""<bitmap[^>]*android:gravity="center"""").containsMatchIn(foreground))
        assertTrue(background.contains("@color/black"))
    }

    @Test
    fun temaConfiguraSplashConLogoNexum() {
        val theme = source("app/src/main/res/values-v31/themes.xml")
        val splash = source("app/src/main/res/drawable/splash_icon.xml")

        assertTrue(theme.contains("android:windowSplashScreenBackground"))
        assertTrue(theme.contains("android:windowSplashScreenAnimatedIcon"))
        assertTrue(theme.contains("@drawable/splash_icon"))
        assertTrue(theme.contains("android:windowSplashScreenIconBackgroundColor"))
        assertTrue(theme.contains("@color/black"))
        assertTrue(splash.contains("android:shape=\"oval\""))
        assertTrue(splash.contains("android:width=\"183dp\""))
        assertTrue(splash.contains("android:height=\"212dp\""))
        assertTrue(splash.contains("android:width=\"159dp\""))
        assertTrue(splash.contains("android:height=\"188dp\""))
        assertTrue(splash.contains("android:src=\"@drawable/nexum_icon\""))
        val bitmapGravity = Regex("""<bitmap[^>]*android:gravity="([^"]+)"""")
            .find(splash)?.groupValues?.get(1)
        assertEquals("fill", bitmapGravity)
        assertFalse(theme.contains("ic_launcher_foreground"))
        assertFalse(splash.contains("ic_launcher_foreground"))
    }

    @Test
    fun temaBaseNoDeclaraAtributosSplashSinCalificador() {
        val baseTheme = source("app/src/main/res/values/themes.xml")
        val v31Theme = source("app/src/main/res/values-v31/themes.xml")

        assertTrue(baseTheme.contains("parent=\"android:Theme.Material.Light.NoActionBar\""))
        assertTrue(baseTheme.contains("android:windowBackground"))
        assertTrue(baseTheme.contains("@color/black"))
        assertFalse(baseTheme.contains("windowSplashScreen"))
        assertTrue(v31Theme.contains("parent=\"android:Theme.Material.Light.NoActionBar\""))
    }

    @Test
    fun loginMuestraLogoRasterNexum() {
        val login = source("app/src/main/java/mx/nexum/app/auth/ui/LoginScreen.kt")

        assertTrue(login.contains("NexumBrandHeader("))
        assertTrue(source("app/src/main/java/mx/nexum/app/core/ui/NexumForms.kt").contains("painterResource(R.drawable.nexum_icon)"))
        assertTrue(source("app/src/main/java/mx/nexum/app/core/ui/NexumForms.kt").contains("contentDescription = \"Logo Nexum\""))
        val forms = source("app/src/main/java/mx/nexum/app/core/ui/NexumForms.kt")
        assertTrue(forms.contains("ContentScale.Crop"))
        assertTrue(forms.contains("RoundedCornerShape(15.dp)"))
        assertFalse(login.contains("ic_launcher_foreground"))
    }

    @Test
    fun manifestConservaReferenciasMipmapDelLauncher() {
        val manifest = source("app/src/main/AndroidManifest.xml")

        assertTrue(manifest.contains("android:icon=\"@mipmap/ic_launcher\""))
        assertTrue(manifest.contains("android:roundIcon=\"@mipmap/ic_launcher_round\""))
    }
}
