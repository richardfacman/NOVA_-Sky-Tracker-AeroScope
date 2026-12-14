package com.example.skytracker.astronomy.localization

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocalizationTest {

    @Test
    fun testBengaliTranslationsCoverageAndNoMissingKeys() {
        val engFile = File("../app/src/main/res/values/strings.xml")
        val bnFile = File("../app/src/main/res/values-bn/strings.xml")

        assertTrue("English strings.xml must exist", engFile.exists())
        assertTrue("Bengali strings.xml must exist", bnFile.exists())

        val engKeys = parseXmlStringKeys(engFile)
        val bnKeys = parseXmlStringKeys(bnFile)

        assertFalse("English string resources must not be empty", engKeys.isEmpty())
        assertFalse("Bengali string resources must not be empty", bnKeys.isEmpty())

        for ((key, value) in engKeys) {
            val bnVal = bnKeys[key]
            assertNotNull("Bengali translation missing for key '$key'", bnVal)
            assertTrue("Bengali translation value for key '$key' must not be blank", bnVal!!.isNotBlank())
            assertTrue("English value for key '$key' must not be blank", value.isNotBlank())
        }
    }

    private fun parseXmlStringKeys(file: File): Map<String, String> {
        val factory = DocumentBuilderFactory.newInstance()
        val builder = factory.newDocumentBuilder()
        val doc = builder.parse(file)
        doc.documentElement.normalize()

        val stringNodes = doc.getElementsByTagName("string")
        val map = mutableMapOf<String, String>()

        for (i in 0 until stringNodes.length) {
            val node = stringNodes.item(i)
            val nameAttr = node.attributes.getNamedItem("name")?.nodeValue
            if (nameAttr != null) {
                map[nameAttr] = node.textContent
            }
        }
        return map
    }
}
