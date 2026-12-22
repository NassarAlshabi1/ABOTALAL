package com.example

import com.example.domain.operations.BackupStoragePolicy
import com.example.domain.operations.BackupStorageVerdict
import com.example.domain.operations.CardRepairCandidate
import com.example.domain.operations.CardRepairPolicy
import com.example.domain.operations.HotspotDisablePlan
import com.example.domain.operations.HotspotDisablePlanner
import com.example.domain.operations.HotspotServerRow
import com.example.domain.operations.InterfaceAddressRow
import com.example.domain.operations.MaintenanceStepPresentation
import com.example.domain.operations.MaintenanceStepState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Maintenance safety gaps: step-card states/progress, the pre-backup storage
 * gate with its confirmed skip, confirmation-bound repair of specific cards,
 * and the management-safe Hotspot-disable plan (refuse on ambiguity, verify
 * after execution) on RouterOS v6 evidence.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MaintenanceSafetyTest {

    // -- Step cards ---------------------------------------------------------

    @Test
    fun `step cards expose running done failed labels progress and busy disabling`() {
        assertEquals("جارٍ", MaintenanceStepPresentation.stateLabelAr(MaintenanceStepState.RUNNING))
        assertEquals("تم", MaintenanceStepPresentation.stateLabelAr(MaintenanceStepState.DONE))
        assertEquals("فشل", MaintenanceStepPresentation.stateLabelAr(MaintenanceStepState.FAILED))
        assertEquals(
            0.5f,
            MaintenanceStepPresentation.progressFraction(
                listOf(
                    MaintenanceStepState.DONE, MaintenanceStepState.RUNNING,
                    MaintenanceStepState.DONE, MaintenanceStepState.PENDING,
                ),
            ),
            0.001f,
        )
        assertFalse(MaintenanceStepPresentation.controlsEnabled(anyRunning = true, connected = true))
        assertFalse(MaintenanceStepPresentation.controlsEnabled(anyRunning = false, connected = false))
        assertTrue(MaintenanceStepPresentation.controlsEnabled(anyRunning = false, connected = true))
    }

    // -- Storage gate --------------------------------------------------------

    @Test
    fun `storage assessment requires headroom and never assumes unknown space`() {
        val mib = 1024L * 1024L
        assertEquals(
            BackupStorageVerdict.OK,
            BackupStoragePolicy.assess(8 * mib, 16 * mib, null).verdict,
        )
        assertEquals(
            BackupStorageVerdict.LOW,
            BackupStoragePolicy.assess(mib / 2, 16 * mib, null).verdict,
        )
        // A large existing backup raises the required headroom above the floor.
        assertEquals(
            BackupStorageVerdict.LOW,
            BackupStoragePolicy.assess(3 * mib, 16 * mib, 3 * mib).verdict,
        )
        assertEquals(
            BackupStorageVerdict.UNKNOWN,
            BackupStoragePolicy.assess(null, 16 * mib, null).verdict,
        )
        assertEquals(
            BackupStorageVerdict.UNKNOWN,
            BackupStoragePolicy.assess(8 * mib, null, null).verdict,
        )
        assertTrue(
            BackupStoragePolicy.isStorageBlock(
                BackupStoragePolicy.STORAGE_BLOCK_PREFIX + " سبب",
            ),
        )
        assertFalse(BackupStoragePolicy.isStorageBlock("خطأ آخر"))
    }

    @Test
    fun `low storage blocks the backup before any write and confirmed skip attempts it`() =
        runBlocking {
            val server = ScriptableMockServer()
            try {
                server.handler = { words ->
                    when (words.firstOrNull()) {
                        "/system/resource/print" -> listOf(
                            listOf(
                                "!re", "=version=6.49.21",
                                "=free-hdd-space=262144", "=total-hdd-space=16777216",
                            ),
                            listOf("!done"),
                        )
                        else -> listOf(listOf("!done"))
                    }
                }
                val repo = connectRepoToMockRouter(server)
                var error: String? = null
                repo.backupUserManagerDatabase(
                    onSuccess = { error = "unexpected success" },
                    onError = { error = it },
                )
                pumpMainUntil { error != null }
                assertTrue(
                    "storage block must be recognisable for the skip dialog: $error",
                    BackupStoragePolicy.isStorageBlock(error),
                )
                assertTrue(
                    "no backup write may be attempted while storage is blocked",
                    server.received.none {
                        it.firstOrNull()?.contains("database/save") == true
                    },
                )

                var saved: String? = null
                repo.backupUserManagerDatabase(
                    onSuccess = { saved = it },
                    onError = { saved = "ERR:$it" },
                    skipStorageCheck = true,
                )
                pumpMainUntil { saved != null }
                assertTrue(
                    "confirmed skip must attempt the backup itself: $saved",
                    saved?.endsWith(".umb") == true,
                )
                assertTrue(server.received.any {
                    it.firstOrNull()?.contains("database/save") == true
                })
            } finally {
                server.shutdown()
            }
        }

    // -- Hotspot plan (pure) --------------------------------------------------

    private fun hotspotServer(disabled: Boolean = false) = HotspotServerRow(
        id = "*hs1", name = "hs1", interfaceName = "wlan1", disabled = disabled,
    )

    private fun wlanAddress() = InterfaceAddressRow(
        interfaceName = "wlan1", cidr = "10.5.50.1/24", disabled = false,
    )

    @Test
    fun `hotspot plan refuses ambiguous or management-dependent evidence`() {
        // No management source identified.
        assertTrue(
            HotspotDisablePlanner.plan(
                listOf(hotspotServer()), emptyList(), emptyList(),
                emptyList(), listOf(wlanAddress()),
            ) is HotspotDisablePlan.Refused,
        )
        // Two candidate management sources.
        assertTrue(
            HotspotDisablePlanner.plan(
                listOf(hotspotServer()),
                listOf("192.168.88.50", "192.168.88.51"),
                emptyList(), emptyList(), listOf(wlanAddress()),
            ) is HotspotDisablePlan.Refused,
        )
        // Management source inside the Hotspot subnet.
        assertTrue(
            HotspotDisablePlanner.plan(
                listOf(hotspotServer()), listOf("10.5.50.77"),
                emptyList(), emptyList(), listOf(wlanAddress()),
            ) is HotspotDisablePlan.Refused,
        )
        // Management source holds a live Hotspot session.
        assertTrue(
            HotspotDisablePlanner.plan(
                listOf(hotspotServer()), listOf("192.168.88.50"),
                listOf("192.168.88.50"), emptyList(), listOf(wlanAddress()),
            ) is HotspotDisablePlan.Refused,
        )
        // ARP places management on the Hotspot interface itself.
        assertTrue(
            HotspotDisablePlanner.plan(
                listOf(hotspotServer()), listOf("192.168.88.50"),
                emptyList(), listOf("wlan1"), listOf(wlanAddress()),
            ) is HotspotDisablePlan.Refused,
        )
        // Hotspot interface subnet unreadable.
        assertTrue(
            HotspotDisablePlanner.plan(
                listOf(hotspotServer()), listOf("192.168.88.50"),
                emptyList(), emptyList(), emptyList(),
            ) is HotspotDisablePlan.Refused,
        )
        // Independent management source: ready, exact ids only.
        val ready = HotspotDisablePlanner.plan(
            listOf(hotspotServer(), hotspotServer(disabled = true).copy(id = "*hs2")),
            listOf("192.168.88.50"), emptyList(), listOf("bridge"),
            listOf(wlanAddress()),
        )
        assertTrue(ready is HotspotDisablePlan.Ready)
        assertEquals(listOf("*hs1"), (ready as HotspotDisablePlan.Ready).serverIds)
        // Nothing enabled: ready with no writes.
        val idle = HotspotDisablePlanner.plan(
            listOf(hotspotServer(disabled = true)), emptyList(),
            emptyList(), emptyList(), emptyList(),
        )
        assertEquals(emptyList<String>(), (idle as HotspotDisablePlan.Ready).serverIds)
    }

    @Test
    fun `hotspot verification flags missing or still enabled servers`() {
        assertEquals(
            listOf("*hs2"),
            HotspotDisablePlanner.unverifiedAfterDisable(
                listOf("*hs1", "*hs2"),
                listOf(hotspotServer(disabled = true)),
            ),
        )
        assertEquals(
            listOf("*hs1"),
            HotspotDisablePlanner.unverifiedAfterDisable(
                listOf("*hs1"), listOf(hotspotServer(disabled = false)),
            ),
        )
        assertEquals(
            emptyList<String>(),
            HotspotDisablePlanner.unverifiedAfterDisable(
                listOf("*hs1"), listOf(hotspotServer(disabled = true)),
            ),
        )
    }

    // -- Hotspot execution (mock router) --------------------------------------

    private fun hotspotEvidenceHandler(
        server: ScriptableMockServer,
        managementSource: String?,
        disabledState: AtomicBoolean,
        applyDisable: Boolean = true,
    ): (List<String>) -> List<List<String>> = { words ->
        when (words.firstOrNull()) {
            "/system/resource/print" -> listOf(
                listOf("!re", "=version=6.49.21"), listOf("!done"),
            )
            "/ip/hotspot/print" -> listOf(
                listOf(
                    "!re", "=.id=*hs1", "=name=hs1", "=interface=wlan1",
                    "=disabled=${disabledState.get()}",
                ),
                listOf("!done"),
            )
            "/ip/firewall/connection/print" -> if (managementSource == null) {
                listOf(listOf("!done"))
            } else {
                listOf(
                    listOf(
                        "!re", "=protocol=tcp", "=tcp-state=established",
                        "=src-address=$managementSource:51000",
                        "=dst-address=127.0.0.1:${server.port}",
                    ),
                    listOf("!done"),
                )
            }
            "/ip/address/print" -> listOf(
                listOf(
                    "!re", "=address=10.5.50.1/24", "=interface=wlan1",
                    "=disabled=false",
                ),
                listOf("!done"),
            )
            "/ip/hotspot/set" -> {
                if (words.contains("=disabled=yes") && applyDisable) {
                    disabledState.set(true)
                }
                if (words.contains("=disabled=no")) disabledState.set(false)
                listOf(listOf("!done"))
            }
            else -> listOf(listOf("!done"))
        }
    }

    @Test
    fun `hotspot disable refuses with zero writes when management evidence is ambiguous`() =
        runBlocking {
            val server = ScriptableMockServer()
            val disabled = AtomicBoolean(false)
            try {
                server.handler = hotspotEvidenceHandler(server, null, disabled)
                val repo = connectRepoToMockRouter(server)
                var error: String? = null
                var ids: List<String>? = null
                repo.disableHotspotForMaintenance(
                    onSuccess = { error = "unexpected success" },
                    onError = { message, still -> error = message; ids = still },
                )
                pumpMainUntil { error != null }
                assertTrue("refusal must explain itself: $error", error?.contains("رُفض") == true)
                assertEquals(emptyList<String>(), ids)
                assertTrue(
                    "ambiguous evidence must produce no hotspot writes",
                    server.received.none { it.firstOrNull() == "/ip/hotspot/set" },
                )
                assertFalse(disabled.get())
            } finally {
                server.shutdown()
            }
        }

    @Test
    fun `hotspot disable executes the safe plan and verifies afterwards`() = runBlocking {
        val server = ScriptableMockServer()
        val disabled = AtomicBoolean(false)
        try {
            server.handler = hotspotEvidenceHandler(server, "192.168.88.50", disabled)
            val repo = connectRepoToMockRouter(server)
            var result: List<String>? = null
            var error: String? = null
            repo.disableHotspotForMaintenance(
                onSuccess = { result = it },
                onError = { message, _ -> error = message },
            )
            pumpMainUntil { result != null || error != null }
            assertTrue("safe disable failed: $error", result != null)
            assertEquals(listOf("*hs1"), result)
            assertTrue(disabled.get())
            val setIndex = server.received.indexOfFirst {
                it.firstOrNull() == "/ip/hotspot/set" && it.contains("=disabled=yes")
            }
            val verifyIndex = server.received.indexOfLast {
                it.firstOrNull() == "/ip/hotspot/print"
            }
            assertTrue(
                "servers must be re-read after disabling",
                setIndex >= 0 && verifyIndex > setIndex,
            )
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun `failed post-disable verification rolls the server back`() = runBlocking {
        val server = ScriptableMockServer()
        val disabled = AtomicBoolean(false)
        try {
            // Router accepts the write but the server still reads enabled.
            server.handler = hotspotEvidenceHandler(
                server, "192.168.88.50", disabled, applyDisable = false,
            )
            val repo = connectRepoToMockRouter(server)
            var error: String? = null
            var ids: List<String>? = null
            repo.disableHotspotForMaintenance(
                onSuccess = { error = "unexpected success" },
                onError = { message, still -> error = message; ids = still },
            )
            pumpMainUntil { error != null }
            assertTrue(
                "verification failure must be reported: $error",
                error?.contains("لم يتحقق تعطيل") == true,
            )
            assertEquals(emptyList<String>(), ids)
            assertTrue(
                "rollback re-enable must be attempted",
                server.received.any {
                    it.firstOrNull() == "/ip/hotspot/set" &&
                        it.contains("=numbers=*hs1") && it.contains("=disabled=no")
                },
            )
        } finally {
            server.shutdown()
        }
    }

    // -- Card repair ------------------------------------------------------------

    @Test
    fun `repair selection is confirmation bound and skips expired or active cards`() {
        val selection = CardRepairPolicy.select(
            confirmedUsernames = listOf("a", "b", "c", "missing", "a"),
            freshCandidates = listOf(
                CardRepairCandidate("a", active = false, profileExpired = false),
                CardRepairCandidate("b", active = false, profileExpired = true),
                CardRepairCandidate("c", active = true, profileExpired = false),
                CardRepairCandidate("other", active = false, profileExpired = false),
            ),
        )
        assertEquals(listOf("a"), selection.repairable)
        assertEquals(listOf("b", "c", "missing"), selection.skipped)
        assertTrue(
            CardRepairPolicy.confirmationSummaryAr(listOf("a", "b")).contains("a، b"),
        )
    }

    @Test
    fun `repair re-enables only confirmed repairable cards and verifies`() = runBlocking {
        val server = ScriptableMockServer()
        val repairedEnabled = AtomicBoolean(false)
        try {
            server.handler = { words ->
                when (words.firstOrNull()) {
                    "/system/resource/print" -> listOf(
                        listOf("!re", "=version=6.49.21"), listOf("!done"),
                    )
                    "/tool/user-manager/user/print" -> listOf(
                        listOf(
                            "!re", "=.id=*a", "=name=card-a",
                            "=disabled=${!repairedEnabled.get()}",
                            "=profile=p1", "=actual-profile=p1", "=uptime-used=0s",
                        ),
                        listOf(
                            "!re", "=.id=*b", "=name=card-b", "=disabled=true",
                            "=profile=p1", "=actual-profile=", "=uptime-used=2h",
                        ),
                        listOf(
                            "!re", "=.id=*c", "=name=card-c", "=disabled=false",
                            "=profile=p1", "=actual-profile=p1", "=uptime-used=0s",
                        ),
                        listOf("!done"),
                    )
                    "/tool/user-manager/user/set" -> {
                        if (words.contains("=numbers=*a") &&
                            words.contains("=disabled=no")
                        ) {
                            repairedEnabled.set(true)
                        }
                        listOf(listOf("!done"))
                    }
                    else -> listOf(listOf("!done"))
                }
            }
            val repo = connectRepoToMockRouter(server)
            var repaired: Int? = null
            var skipped: Int? = null
            var error: String? = null
            repo.repairSelectedCards(
                listOf("card-a", "card-b", "card-c", "card-missing"),
                onSuccess = { r, s -> repaired = r; skipped = s },
                onError = { error = it },
            )
            pumpMainUntil { repaired != null || error != null }
            assertTrue("repair failed: $error", repaired != null)
            assertEquals(1, repaired)
            assertEquals(3, skipped)
            val sets = server.received.filter {
                it.firstOrNull() == "/tool/user-manager/user/set"
            }
            assertEquals("exactly one confirmed card may be written", 1, sets.size)
            assertTrue(sets.single().contains("=numbers=*a"))
        } finally {
            server.shutdown()
        }
    }
}
