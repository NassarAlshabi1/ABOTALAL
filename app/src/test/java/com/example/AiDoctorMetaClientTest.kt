package com.example

import com.example.data.repository.AiDoctorClient
import com.example.data.repository.AiDoctorDefaults
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Meta Muse provider: fixed destination, pure /v1/models parsing
 * (data[].id), and Arabic HTTP error messages that name 401/429 without
 * ever echoing the response body. Robolectric supplies the real org.json.
 */
@RunWith(RobolectricTestRunner::class)
class AiDoctorMetaClientTest {

    @Test
    fun `meta destination is fixed to api meta ai`() {
        assertEquals("https://api.meta.ai/v1", AiDoctorClient.META_ENDPOINT)
        assertEquals(
            "https://api.meta.ai/v1/chat/completions",
            AiDoctorClient.META_CHAT_COMPLETIONS_URL
        )
    }

    @Test
    fun `meta presets are the announced muse models`() {
        assertEquals(
            listOf(
                "muse-spark-1.3", "muse-spark-1.2", "muse-spark-1.1",
                "muse-ember-1.1", "muse-wonder-1.0",
            ),
            AiDoctorDefaults.metaModelPresets.map { it.id }
        )
        assertTrue(AiDoctorDefaults.metaModelPresets.any { it.id == AiDoctorDefaults.META_MODEL })
        // No embedded key for any provider.
        assertEquals("", AiDoctorDefaults.API_KEY)
    }

    @Test
    fun `parses meta models from data ids`() {
        val raw = """
            {"object":"list","data":[
              {"id":"muse-spark-1.3","object":"model","owned_by":"meta"},
              {"id":"muse-ember-1.1","object":"model"},
              {"id":"muse-wonder-1.0","object":"model"},
              {"id":"some-future-model","object":"model"}
            ]}
        """.trimIndent()
        val models = AiDoctorClient.parseMetaModels(raw)
        assertEquals(
            setOf("muse-spark-1.3", "muse-ember-1.1", "muse-wonder-1.0", "some-future-model"),
            models.map { it.id }.toSet()
        )
        // Known presets get their label; unknown ids are shown raw.
        assertEquals(
            "Muse Spark 1.3",
            models.first { it.id == "muse-spark-1.3" }.label
        )
        assertEquals(
            "some-future-model",
            models.first { it.id == "some-future-model" }.label
        )
    }

    @Test
    fun `meta model parsing drops blanks duplicates and non objects`() {
        val raw = """
            {"data":[
              {"id":" muse-spark-1.3 "},
              {"id":"muse-spark-1.3"},
              {"id":""},
              {"id":"   "},
              {"name":"no-id-here"},
              "not-an-object",
              null
            ]}
        """.trimIndent()
        assertEquals(
            listOf("muse-spark-1.3"),
            AiDoctorClient.parseMetaModels(raw).map { it.id }
        )
        assertTrue(AiDoctorClient.parseMetaModels("""{"object":"list"}""").isEmpty())
        assertTrue(AiDoctorClient.parseMetaModels("""{"data":[]}""").isEmpty())
    }

    @Test
    fun `malformed meta models body throws without echoing it`() {
        val secretish = "not json at all account-12345"
        val error = assertThrows(IllegalStateException::class.java) {
            AiDoctorClient.parseMetaModels(secretish)
        }
        assertFalse(error.message.orEmpty().contains("account-12345"))
    }

    @Test
    fun `meta http errors name 401 and 429 in arabic`() {
        val unauthorized = AiDoctorClient.metaHttpErrorMessage(401)
        assertTrue(unauthorized.contains("401"))
        assertTrue(unauthorized.contains("dev.meta.ai"))

        val rateLimited = AiDoctorClient.metaHttpErrorMessage(429)
        assertTrue(rateLimited.contains("429"))
        assertTrue(rateLimited.contains("الرصيد") || rateLimited.contains("حد الطلبات"))

        assertTrue(AiDoctorClient.metaHttpErrorMessage(403).contains("403"))
        assertTrue(AiDoctorClient.metaHttpErrorMessage(404).contains("404"))
        assertTrue(AiDoctorClient.metaHttpErrorMessage(503).contains("503"))
        assertTrue(AiDoctorClient.metaHttpErrorMessage(418).contains("418"))
    }

    @Test
    fun `meta calls reject blank key or model before any network`() {
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { AiDoctorClient.listMetaModels("  ") }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { AiDoctorClient.completeMeta("", "muse-spark-1.3", "s", "u") }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { AiDoctorClient.completeMeta("key", " ", "s", "u") }
        }
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { AiDoctorClient.testMeta("", "muse-spark-1.3") }
        }
    }
}
