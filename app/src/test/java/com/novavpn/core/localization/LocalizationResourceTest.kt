package com.novavpn.core.localization

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the translation drafts against drift: every string in the English
 * resources must exist in each translated file (and vice versa). It does not
 * judge translation quality - fluent review is still required.
 */
class LocalizationResourceTest {

    private val englishKeys = readStringKeys(File("src/main/res/values/strings.xml"))

    @Test
    fun `english resources are not empty`() {
        assertTrue(englishKeys.size > 100)
    }

    @Test
    fun `arabic translation defines the same keys`() {
        assertSameKeys("src/main/res/values-ar/strings.xml")
    }

    @Test
    fun `kurdish sorani translation defines the same keys`() {
        assertSameKeys("src/main/res/values-b+ckb/strings.xml")
    }

    private fun assertSameKeys(path: String) {
        val keys = readStringKeys(File(path))
        assertEquals(
            "Missing in $path: ${englishKeys - keys}. Extra: ${keys - englishKeys}",
            englishKeys,
            keys,
        )
    }

    private fun readStringKeys(file: File): Set<String> {
        assertTrue("Expected resource file ${file.absolutePath}", file.exists())
        val document = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(file)
        val nodes = document.getElementsByTagName("string")
        return (0 until nodes.length).mapTo(mutableSetOf()) {
            nodes.item(it).attributes.getNamedItem("name").nodeValue
        }
    }
}
