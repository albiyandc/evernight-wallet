package com.ivy.base.legacy

import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream
import org.junit.Test

class ZipUtilsTest {
    @Test
    fun `zip writer produces a non-empty archive`() {
        val outputStream = ByteArrayOutputStream()
        val inputFile = File.createTempFile("backup-test", ".json")
        inputFile.writeText("synthetic backup")

        try {
            zipToOutputStream(outputStream, listOf(inputFile))

            val archive = outputStream.toByteArray()
            archive.size shouldBeGreaterThan 0
            ZipInputStream(archive.inputStream()).use { zipInputStream ->
                zipInputStream.nextEntry?.name shouldBe inputFile.name
            }
        } finally {
            inputFile.delete()
        }
    }
}
