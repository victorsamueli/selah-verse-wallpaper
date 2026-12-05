package church.rlcf.versewallpaper.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class PlanPackageManagerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `extractZipSafely extracts normal files`() {
        val bytes = ByteArrayOutputStream().apply {
            ZipOutputStream(this).use { zos ->
                zos.putNextEntry(ZipEntry("01_verse.webp"))
                zos.write("webpdata".toByteArray())
                zos.closeEntry()
            }
        }.toByteArray()

        val dest = tempFolder.newFolder("dest")
        val count = PlanPackageManager.extractZipSafely(ByteArrayInputStream(bytes), dest)
        assertEquals(1, count)
        assertTrue(File(dest, "01_verse.webp").exists())
    }

    @Test(expected = SecurityException::class)
    fun `extractZipSafely blocks zip slip traversal`() {
        val bytes = ByteArrayOutputStream().apply {
            ZipOutputStream(this).use { zos ->
                zos.putNextEntry(ZipEntry("../../evil.txt"))
                zos.write("bad".toByteArray())
                zos.closeEntry()
            }
        }.toByteArray()

        val dest = tempFolder.newFolder("dest2")
        PlanPackageManager.extractZipSafely(ByteArrayInputStream(bytes), dest)
    }
}
