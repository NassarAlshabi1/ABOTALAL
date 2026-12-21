package com.example

import com.example.core.security.DiagnosticBatchLine
import com.example.core.security.DiagnosticJournalLine
import com.example.core.security.DiagnosticLogLine
import com.example.core.security.DiagnosticReportBuilder
import com.example.core.security.DiagnosticReportInput
import com.example.core.security.DiagnosticReportSanitizer
import com.example.core.security.DiagnosticTemplateLine
import com.example.core.security.RedactionCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for the user-reviewed diagnostic report: planted
 * secrets (router password, Telegram token, AI keys, card credentials,
 * Bearer header) must never appear in the output, IP/MAC/hostnames are
 * masked, and the useful diagnostic content survives.
 */
class DiagnosticReportSanitizerTest {

    private fun assertAbsent(haystack: String, vararg secrets: String) {
        for (secret in secrets) {
            assertFalse("secret leaked into output: $secret", secret in haystack)
        }
    }

    @Test
    fun `router password assignments are removed in english and arabic`() {
        val out = DiagnosticReportSanitizer.sanitize(
            "connect failed password=RouterSecret!42 retry; " +
                "\"password\": \"JsonSecret99\"; كلمة المرور: ArabicSecret77; " +
                "the password is BareSecret55 today"
        )
        assertAbsent(
            out.text,
            "RouterSecret!42", "JsonSecret99", "ArabicSecret77", "BareSecret55"
        )
        assertTrue((out.redactions[RedactionCategory.SECRET] ?: 0) >= 4)
    }

    @Test
    fun `telegram bot token is removed`() {
        val token = "123456789:AAEfakeTelegramTokenValue_1234567890ab"
        val out = DiagnosticReportSanitizer.sanitize("bot error token=$token end")
        assertAbsent(out.text, token, "AAEfakeTelegramTokenValue")
        assertTrue((out.redactions[RedactionCategory.TOKEN] ?: 0) >= 1)
    }

    @Test
    fun `ai provider keys are removed with and without labels`() {
        val openAi = "sk-proj-FAKEopenaiKEY0123456789abcdef"
        val gemini = "AIzaFAKEgeminiKEY0123456789abcdefghij"
        val anthropic = "sk-ant-FAKEanthropicKEY0123456789"
        val out = DiagnosticReportSanitizer.sanitize(
            "api_key=$openAi bare $gemini and $anthropic done"
        )
        assertAbsent(out.text, openAi, gemini, anthropic)
        assertTrue((out.redactions[RedactionCategory.TOKEN] ?: 0) >= 3)
    }

    @Test
    fun `card credentials are removed in json assignment and arabic forms`() {
        val out = DiagnosticReportSanitizer.sanitize(
            """{"username":"carduser777","password":"cardpass888","profile":"gold"} """ +
                "username=carduser999 password=cardpass000 " +
                "اسم المستخدم: carduser111 كلمة المرور: cardpass222"
        )
        assertAbsent(
            out.text,
            "carduser777", "cardpass888", "carduser999", "cardpass000",
            "carduser111", "cardpass222"
        )
        // The non-secret profile name stays useful.
        assertTrue("gold" in out.text)
    }

    @Test
    fun `bearer header and url credentials are removed`() {
        val out = DiagnosticReportSanitizer.sanitize(
            "Authorization: Bearer abcDEF123456.tokenValue-xyz " +
                "via https://admin:UrlSecret66@router.example.com:8729/api"
        )
        assertAbsent(out.text, "abcDEF123456", "tokenValue-xyz", "UrlSecret66", "admin:")
        assertTrue((out.redactions[RedactionCategory.TOKEN] ?: 0) >= 1)
        assertTrue((out.redactions[RedactionCategory.URL_CREDENTIAL] ?: 0) >= 1)
    }

    @Test
    fun `ip mac and hostname are masked but subnet and port survive`() {
        val out = DiagnosticReportSanitizer.sanitize(
            "router 192.168.88.1:8729 public 185.44.12.9 " +
                "mac AA:BB:CC:DD:EE:FF host myhome.mynetname.net nas.local " +
                "v6 fe80::1ff:fe23:4567"
        )
        assertAbsent(
            out.text,
            "192.168.88.1", "185.44.12.9", "CC:DD:EE:FF",
            "myhome.mynetname.net", "nas.local", "fe80::1ff"
        )
        assertTrue("192.168.*.*:8729" in out.text)
        assertTrue("185.*.*.*" in out.text)
        assertTrue("AA:BB:**:**:**:**" in out.text)
        assertTrue((out.redactions[RedactionCategory.IP_ADDRESS] ?: 0) >= 3)
        assertTrue((out.redactions[RedactionCategory.MAC_ADDRESS] ?: 0) >= 1)
        assertTrue((out.redactions[RedactionCategory.HOSTNAME] ?: 0) >= 2)
    }

    @Test
    fun `useful diagnostic prose survives untouched`() {
        val text = "فشل تسجيل الدخول: كلمة المرور غير صحيحة على RouterOS 6.49.10 " +
            "الساعة 12:30:45، الباقة gold-30d، العدد 50، المنفذ 8729"
        val out = DiagnosticReportSanitizer.sanitize(text)
        assertEquals(text, out.text)
        assertEquals(0, out.totalRedactions)
        assertTrue("لم يُعثر" in out.summaryLine())
    }

    @Test
    fun `summary line counts what was removed`() {
        val out = DiagnosticReportSanitizer.sanitize(
            "password=secret123 ip 10.0.0.5"
        )
        assertEquals(2, out.totalRedactions)
        val line = out.summaryLine()
        assertTrue("حُذفت/قُنّعت 2" in line)
        assertTrue(RedactionCategory.SECRET.arabicLabel in line)
        assertTrue(RedactionCategory.IP_ADDRESS.arabicLabel in line)
    }

    private fun sampleInput() = DiagnosticReportInput(
        generatedAtText = "2026/12/21 02:30:00",
        appVersionName = "1.0.16",
        appVersionCode = 16,
        androidRelease = "14",
        androidSdk = 34,
        deviceText = "samsung SM-A325F",
        connected = true,
        connecting = false,
        connectionTypeText = "RouterOS API عبر TLS (المنفذ 8729)",
        routerOsVersion = "6.49.10",
        boardName = "hAP ac2",
        routerUptime = "3d4h",
        cpuUsagePercent = 12,
        freeMemoryBytes = 100L * 1024 * 1024,
        totalMemoryBytes = 256L * 1024 * 1024,
        lastOperationStatus = "اكتمل إنشاء الدفعة",
        lastConnectionError = null,
        recentOperations = listOf(
            DiagnosticLogLine(
                "2026/12/21 02:20:00", "إنشاء كروت",
                "فشل إنشاء كرت username=plantedCardUser password=plantedCardPass " +
                    "على 192.168.1.1"
            ),
            DiagnosticLogLine(
                "2026/12/21 02:10:00", "تسجيل الدخول",
                "تم رفض الاتصال: password=plantedRouterPass token " +
                    "123456789:AAEfakeTelegramTokenValue_1234567890ab"
            ),
            DiagnosticLogLine(
                "2026/12/21 02:00:00", "مزامنة قاعدة البيانات",
                "تمت المزامنة بنجاح api_key=sk-proj-FAKEopenaiKEY0123456789abcdef"
            )
        ),
        incompleteJournals = listOf(
            DiagnosticJournalLine(
                state = "IN_PROGRESS", mode = "USER_MANAGER",
                profileName = "gold-30d", createdAtText = "2026/12/21 02:15:00",
                total = 50, pending = 5, created = 2, profileLinked = 40,
                failed = 3,
                failureReasons = listOf("already have user password=plantedJournalPass")
            )
        ),
        recentBatches = listOf(
            DiagnosticBatchLine("2026/12/20", "gold-30d", 100)
        ),
        legacyBatchCount = 2,
        parallelVoucherSessions = 4,
        templates = listOf(
            DiagnosticTemplateLine(
                name = "قالب ذهبي", columns = 3, rows = 17,
                cardWidthMm = 65f, cardHeightMm = 15f,
                orientation = "portrait", autoFitA4 = true,
                backgroundEnabled = true, borderEnabled = false
            )
        )
    )

    @Test
    fun `built report contains no planted secret and keeps useful sections`() {
        val report = DiagnosticReportBuilder.build(sampleInput())

        assertAbsent(
            report,
            "plantedCardUser", "plantedCardPass", "plantedRouterPass",
            "plantedJournalPass", "AAEfakeTelegramTokenValue",
            "sk-proj-FAKEopenaiKEY0123456789abcdef", "192.168.1.1"
        )

        // Sanitization summary is present near the top.
        val head = report.lines().take(4).joinToString("\n")
        assertTrue("التعقيم:" in head)
        assertTrue("حُذفت/قُنّعت" in head)

        // Useful content survives.
        for (expected in listOf(
            "إصدار التطبيق: 1.0.16", "أندرويد: 14 (SDK 34)",
            "الحالة: متصل", "RouterOS API عبر TLS (المنفذ 8729)",
            "إصدار RouterOS: 6.49.10", "hAP ac2",
            "[آخر الأخطاء من سجل النشاط]", "[آخر العمليات]",
            "192.168.*.*",
            "جورنال دفعات غير مكتملة: 1", "الإجمالي 50", "مرتبط بباقة 40",
            "دفعات مكتملة مسجلة للراوتر الحالي: 1", "العدد 100",
            "دفعات قديمة (قبل ترحيل v9): 2",
            "جلسات إنشاء الكروت المتوازية: 4",
            "قالب ذهبي", "3 أعمدة × 17 صفوف"
        )) {
            assertTrue("missing from report: $expected", expected in report)
        }
    }

    @Test
    fun `empty state report is graceful and error section is honest`() {
        val report = DiagnosticReportBuilder.build(
            sampleInput().copy(
                connected = false,
                connectionTypeText = null,
                routerOsVersion = null,
                boardName = null,
                routerUptime = null,
                cpuUsagePercent = null,
                freeMemoryBytes = null,
                totalMemoryBytes = null,
                lastOperationStatus = null,
                recentOperations = emptyList(),
                incompleteJournals = emptyList(),
                recentBatches = emptyList(),
                legacyBatchCount = 0,
                templates = emptyList()
            )
        )
        assertTrue("الحالة: غير متصل" in report)
        assertTrue("لا أخطاء مسجلة في آخر 0 عملية." in report)
        assertTrue("سجل النشاط فارغ." in report)
        assertTrue("جورنال دفعات غير مكتملة: 0" in report)
        assertTrue("قوالب طباعة محفوظة: 0" in report)
    }

    @Test
    fun `operations are capped and errors are named separately`() {
        val many = (1..50).map { i ->
            DiagnosticLogLine(
                "2026/12/21 02:00:00",
                if (i % 10 == 0) "عملية فاشلة" else "عملية عادية",
                "تفاصيل $i"
            )
        }
        val report = DiagnosticReportBuilder.build(
            sampleInput().copy(recentOperations = many)
        )
        // Cap: operation 31..50 (older) must not appear.
        assertFalse("تفاصيل 31" in report)
        assertTrue("تفاصيل 30" in report)
        // Errors section names the failed operations.
        val errorsSection = report
            .substringAfter("[آخر الأخطاء من سجل النشاط]")
            .substringBefore("[آخر العمليات]")
        assertTrue("عملية فاشلة" in errorsSection)
        assertFalse("عملية عادية" in errorsSection)
    }
}
