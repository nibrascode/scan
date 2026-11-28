package com.nibras.scan

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Every string in the default (az) file must exist in all 30 UI languages, with the same placeholders. */
class StringsCompletenessTest {

    private val locales = listOf(
        "values-en", "values-en-rGB", "values-tr", "values-ru", "values-ar", "values-de", "values-fr", "values-es",
        "values-b+es+419", "values-pt", "values-pt-rBR", "values-pt-rPT", "values-it", "values-in", "values-ms", "values-uk",
        "values-kk", "values-uz", "values-hi", "values-ur", "values-zh", "values-zh-rCN", "values-zh-rTW", "values-zh-rHK",
        "values-ja", "values-ko", "values-pl", "values-nl", "values-ro", "values-vi", "values-th"
    )

    private fun res(dir: String): File =
        listOf(File("src/main/res/$dir/strings.xml"), File("app/src/main/res/$dir/strings.xml")).first { it.exists() }

    private fun strings(dir: String): Map<String, String> =
        Regex("<string name=\"([^\"]+)\"[^>]*>(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
            .findAll(res(dir).readText()).associate { it.groupValues[1] to it.groupValues[2] }

    private fun placeholders(s: String) = Regex("%\\d\\$[sd]").findAll(s).map { it.value }.sorted().toList()

    @Test fun allLocalesComplete() {
        val base = strings("values")
        for (l in locales) {
            val tr = strings(l)
            val missing = base.keys - tr.keys
            assertTrue("$l missing $missing", missing.isEmpty())
            for ((k, v) in base) assertEquals("$l/$k placeholders", placeholders(v), placeholders(tr.getValue(k)))
        }
    }

    @Test fun localeConfigListsThirtyLanguages() {
        val f = listOf(File("src/main/res/xml/locales_config.xml"), File("app/src/main/res/xml/locales_config.xml")).first { it.exists() }
        assertEquals(30, Regex("<locale ").findAll(f.readText()).count())
    }
}
