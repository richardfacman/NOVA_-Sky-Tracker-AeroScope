package com.example.skytracker.presentation.localization

import com.example.skytracker.astronomy.localization.BanglaNumberFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class LocalizationTest {

    @Test
    fun testBanglaDigitFormatting() {
        val westernInput = "1234567890"
        val banglaOutput = BanglaNumberFormatter.formatString(westernInput, isBangla = true)
        val expected = "১২৩৪৫৬৭৮৯০"

        assertEquals(expected, banglaOutput)

        val unformattedOutput = BanglaNumberFormatter.formatString(westernInput, isBangla = false)
        assertEquals(westernInput, unformattedOutput)
    }

    @Test
    fun testEnglishAndBanglaStringResourceCompleteness() {
        val rootDir = File("src/main/res")
        val englishStringsFile = File(rootDir, "values/strings.xml")
        val banglaStringsFile = File(rootDir, "values-bn/strings.xml")

        assertTrue("English strings.xml must exist", englishStringsFile.exists())
        assertTrue("Bengali strings.xml must exist", banglaStringsFile.exists())

        val dbFactory = DocumentBuilderFactory.newInstance()
        val dBuilder = dbFactory.newDocumentBuilder()

        val docEnglish = dBuilder.parse(englishStringsFile)
        val docBangla = dBuilder.parse(banglaStringsFile)

        val englishNodes = docEnglish.getElementsByTagName("string")
        val banglaNodes = docBangla.getElementsByTagName("string")

        val englishKeys = mutableSetOf<String>()
        for (i in 0 until englishNodes.length) {
            val node = englishNodes.item(i)
            val key = node.attributes.getNamedItem("name")?.nodeValue
            if (key != null) englishKeys.add(key)
        }

        val banglaKeys = mutableSetOf<String>()
        for (i in 0 until banglaNodes.length) {
            val node = banglaNodes.item(i)
            val key = node.attributes.getNamedItem("name")?.nodeValue
            if (key != null) banglaKeys.add(key)
        }

        val missingInBangla = englishKeys - banglaKeys
        assertTrue(
            "Every English string key must have a corresponding Bengali key in values-bn/strings.xml. Missing keys: $missingInBangla",
            missingInBangla.isEmpty()
        )
    }
}
