package com.example

import com.example.domain.tools.FirewallCopyEntry
import com.example.domain.tools.FirewallSection
import com.example.domain.tools.FirewallViewerLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirewallViewerLogicTest {

    @Test
    fun `every section is a read-only print with a safe proplist`() {
        assertEquals(13, FirewallViewerLogic.sections.size)
        for (section in FirewallViewerLogic.sections) {
            assertTrue(section.key, section.command.endsWith("/print"))
            // Segment check, not substring: "/address-list" contains "/add".
            assertFalse(
                section.key,
                section.command.split("/").any {
                    it in setOf("add", "set", "remove", "enable", "disable")
                },
            )
            assertTrue(section.key, section.proplist.isNotBlank())
            for (field in section.proplist.split(",")) {
                assertFalse(
                    "${section.key} must not request $field",
                    FirewallViewerLogic.isSecretKey(field),
                )
            }
            assertTrue(section.key, section.rowLimit in 1..1000)
        }
        // IPv6 sections and the count-only tracking section exist.
        assertTrue(FirewallViewerLogic.sections.any { it.command.startsWith("/ipv6/firewall/") })
        assertTrue(FirewallSection.CONNECTION_TRACKING.isSettings)
        assertEquals(
            "/ip/firewall/connection/tracking/print",
            FirewallSection.CONNECTION_TRACKING.command,
        )
        // The full connection table is never a section.
        assertFalse(
            FirewallViewerLogic.sections.any {
                it.command == "/ip/firewall/connection/print"
            }
        )
        assertEquals(
            FirewallViewerLogic.ADDRESS_LIST_ROW_LIMIT,
            FirewallSection.ADDRESS_LIST.rowLimit,
        )
    }

    @Test
    fun `row mapping orders fields drops secrets and blanks and caps rows`() {
        val rows = (1..3).map { i ->
            mapOf(
                "comment" to "قاعدة $i",
                "action" to "accept",
                "chain" to "input",
                ".id" to "*$i",
                "password" to "must-not-leak",
                "api-token" to "must-not-leak",
                "src-address" to "",
                "disabled" to if (i == 2) "yes" else "no",
                "dynamic" to if (i == 3) "yes" else "no",
            )
        }
        val data = FirewallViewerLogic.mapRows(FirewallSection.FILTER, rows)
        assertEquals(3, data.totalRows)
        assertFalse(data.truncated)
        val first = data.rules.first()
        assertEquals("*1", first.id)
        assertEquals(
            listOf("chain", "action", "comment", "disabled", "dynamic"),
            first.fields.map { it.key },
        )
        assertFalse(first.fields.any { it.value.contains("must-not-leak") })
        assertEquals("input ← accept", FirewallViewerLogic.headline(FirewallSection.FILTER, first))
        assertEquals("مفعّلة", FirewallViewerLogic.statusLabel(first))
        assertEquals("معطّلة", FirewallViewerLogic.statusLabel(data.rules[1]))
        assertEquals("ديناميكية", FirewallViewerLogic.statusLabel(data.rules[2]))
        assertTrue(data.rules[1].disabled)
        assertTrue(data.rules[2].dynamic)

        val many = (1..1200).map { mapOf("list" to "blocked", "address" to "10.0.0.$it") }
        val capped = FirewallViewerLogic.mapRows(FirewallSection.ADDRESS_LIST, many)
        assertEquals(1200, capped.totalRows)
        assertEquals(FirewallViewerLogic.ADDRESS_LIST_ROW_LIMIT, capped.rules.size)
        assertTrue(capped.truncated)
    }

    @Test
    fun `search matches headline keys and values only inside retained rows`() {
        val data = FirewallViewerLogic.mapRows(
            FirewallSection.NAT,
            listOf(
                mapOf(
                    "chain" to "srcnat", "action" to "masquerade",
                    "out-interface" to "ether1",
                ),
                mapOf(
                    "chain" to "dstnat", "action" to "dst-nat",
                    "dst-port" to "8291", "to-addresses" to "192.168.1.10",
                ),
            ),
        )
        assertEquals(2, FirewallViewerLogic.filterRules(data, "").size)
        assertEquals(1, FirewallViewerLogic.filterRules(data, "MASQUERADE").size)
        assertEquals(1, FirewallViewerLogic.filterRules(data, "8291").size)
        assertEquals(1, FirewallViewerLogic.filterRules(data, "to-addresses").size)
        assertEquals(0, FirewallViewerLogic.filterRules(data, "غير موجود").size)
    }

    @Test
    fun `copy text for rule and section states counts and truncation`() {
        val data = FirewallViewerLogic.mapRows(
            FirewallSection.FILTER,
            listOf(
                mapOf(
                    ".id" to "*1", "chain" to "input", "action" to "drop",
                    "src-address" to "10.0.0.5", "comment" to "حظر",
                )
            ),
        )
        val ruleText = FirewallViewerLogic.ruleCopyText(
            FirewallSection.FILTER,
            data.rules.first(),
        )
        assertTrue(ruleText.contains("قاعدة 1"))
        assertTrue(ruleText.contains("chain=input"))
        assertTrue(ruleText.contains("action=drop"))
        assertTrue(ruleText.contains(".id=*1"))

        val sectionText = FirewallViewerLogic.sectionCopyText(data)
        assertTrue(sectionText.contains("/ip/firewall/filter/print"))
        assertTrue(sectionText.contains("العدد على الراوتر: 1"))
        assertFalse(sectionText.contains("تنبيه قصّ"))

        val truncated = FirewallViewerLogic.mapRows(
            FirewallSection.ADDRESS_LIST,
            (1..1001).map { mapOf("list" to "l", "address" to "10.0.1.$it") },
        )
        val truncatedText = FirewallViewerLogic.sectionCopyText(truncated)
        assertTrue(truncatedText.contains("تنبيه قصّ"))
        assertTrue(truncatedText.contains("1001"))

        val empty = FirewallViewerLogic.mapRows(FirewallSection.RAW, emptyList())
        assertTrue(
            FirewallViewerLogic.sectionCopyText(empty)
                .contains("لا عناصر في هذا القسم")
        )
    }

    @Test
    fun `tracking copy explains count only and never claims a full list`() {
        val data = FirewallViewerLogic.mapRows(
            FirewallSection.CONNECTION_TRACKING,
            listOf(
                mapOf(
                    "enabled" to "yes",
                    "max-entries" to "65536",
                    "total-entries" to "1234",
                )
            ),
        )
        val text = FirewallViewerLogic.sectionCopyText(data)
        assertTrue(text.contains("total-entries=1234"))
        assertTrue(text.contains("عدد الاتصالات الحالي فقط"))
        assertTrue(text.contains("قائمة الاتصالات الكاملة لا تُجلب"))
    }

    @Test
    fun `copy everything names loaded failed unloaded and truncated sections`() {
        val loaded = FirewallViewerLogic.mapRows(
            FirewallSection.FILTER,
            listOf(mapOf("chain" to "input", "action" to "accept")),
        )
        val truncated = FirewallViewerLogic.mapRows(
            FirewallSection.ADDRESS_LIST,
            (1..1001).map { mapOf("list" to "l", "address" to "10.0.2.$it") },
        )
        val text = FirewallViewerLogic.allCopyText(
            listOf(
                FirewallCopyEntry.Loaded(loaded),
                FirewallCopyEntry.Loaded(truncated),
                FirewallCopyEntry.Failed(
                    FirewallSection.V6_FILTER,
                    "no such command",
                ),
                FirewallCopyEntry.NotLoaded(FirewallSection.MANGLE),
            )
        )
        assertTrue(text.contains("الأقسام المحمّلة والمنسوخة: 2 من 4"))
        assertTrue(text.contains("أقسام فشل تحميلها"))
        assertTrue(text.contains(FirewallSection.V6_FILTER.titleAr))
        assertTrue(text.contains("no such command"))
        assertTrue(text.contains("أقسام لم تُحمّل بعد"))
        assertTrue(text.contains(FirewallSection.MANGLE.titleAr))
        assertTrue(text.contains("أقسام مقصوصة عند حد العرض"))
        assertTrue(text.contains("chain=input"))
    }
}
