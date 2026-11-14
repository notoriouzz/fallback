package io.github.notoriouzz.fallback

import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

/** Fast local check that the source manifest never declares forbidden permissions. */
class ManifestSourceTest {

    @Test
    fun `source manifest has no internet camera or call permission`() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertFalse("INTERNET permission must not be present", manifest.contains("android.permission.INTERNET"))
        assertFalse("CAMERA permission must not be present", manifest.contains("android.permission.CAMERA"))
        assertFalse("CALL_PHONE permission must not be present", manifest.contains("android.permission.CALL_PHONE"))
    }
}
