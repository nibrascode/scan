package com.nibras.scan

import com.nibras.scan.ocr.DocxWriter
import com.nibras.scan.util.DocCategory
import com.nibras.scan.util.SmartCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.ZipFile

class ProFeaturesTest {
    @Test fun docxIsAValidPackageWithEscapedTextAndPageBreaks() {
        val f = File.createTempFile("test", ".docx")
        DocxWriter.write(f, "Title & Co", "Hello <b> & world\n— 2 —\nSecond page")
        ZipFile(f).use { z ->
            val names = z.entries().toList().map { it.name }
            assertTrue("[Content_Types].xml" in names && "word/document.xml" in names && "_rels/.rels" in names)
            val doc = z.getInputStream(z.getEntry("word/document.xml")).bufferedReader().readText()
            assertTrue(doc.contains("Title &amp; Co"))
            assertTrue(doc.contains("Hello &lt;b&gt; &amp; world"))
            assertTrue(doc.contains("w:type=\"page\""))
            assertTrue(doc.contains("Second page"))
            // well-formed XML
            javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(doc.byteInputStream())
        }
        f.delete()
    }

    @Test fun arabicWithHarakatIsRightToLeftAndKept() {
        val ar = "بِسْمِ اللَّهِ"   // harakat must survive
        assertTrue(DocxWriter.isRtl(ar))
        assertFalse(DocxWriter.isRtl("Hello"))
        val xml = DocxWriter.documentXml(null, ar)
        assertTrue(xml.contains("<w:bidi/>") && xml.contains("<w:rtl/>"))
        assertTrue(xml.contains(ar))
    }

    @Test fun invalidXmlCharactersAreDropped() {
        val xml = DocxWriter.documentXml(null, "a\u0000b\u000Bc")
        javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())
        assertTrue(xml.contains("abc"))
    }

    @Test fun categories() {
        assertEquals(DocCategory.ID, SmartCategory.classify("ID_2026_12_03", ""))
        assertEquals(DocCategory.BOOK, SmartCategory.classify("Book_Atomic Habits", ""))
        assertEquals(DocCategory.BOOK, SmartCategory.classify("x", "", "book"))
        assertEquals(DocCategory.RECEIPT, SmartCategory.classify("Senad", "MARKET\nSubtotal 10.50\nVAT 1.89\nTotal 12.39"))
        assertEquals(DocCategory.RECEIPT, SmartCategory.classify("Senad", "Mağaza\nÜmumi məbləğ 12.39 AZN\nQəbz № 14"))
        assertEquals(DocCategory.ID, SmartCategory.classify("Senad", "PASSPORT\nSurname IVANOV\nDate of birth 01.01.1990"))
        assertEquals(DocCategory.ID, SmartCategory.classify("Senad", "P<AZEALIYEV<<MAHIR<<<<<<<<<<<<<<<<<<<<<<<<<"))
        assertEquals(DocCategory.DOCUMENT, SmartCategory.classify("Senad", "Dear Sir, the meeting is on Monday."))
        assertEquals(DocCategory.DOCUMENT, SmartCategory.classify("Senad", ""))
    }
}
