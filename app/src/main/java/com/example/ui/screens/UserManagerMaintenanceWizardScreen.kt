package com.example.ui.screens
import com.example.ui.theme.Radii

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.MaintenanceStateEntity
import com.example.domain.operations.BackupStoragePolicy
import com.example.domain.operations.CardRepairPolicy
import com.example.domain.operations.MaintenanceGate
import com.example.domain.operations.MaintenanceStepPresentation
import com.example.domain.operations.MaintenanceReport
import com.example.domain.operations.MaintenanceStepId
import com.example.domain.operations.MaintenanceStepState
import com.example.domain.operations.MaintenanceWizardPolicy
import com.example.domain.operations.SafeFailure
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.Spacing
import com.example.ui.theme.netCraftColors
import com.example.ui.viewmodel.MikroTikViewModel

private data class WizardStepUi(
    val id: MaintenanceStepId,
    val title: String,
    val description: String,
    val confirmBody: String,
    val confirmLabel: String,
)

/**
 * Expired-card maintenance, written for this app over its own repository
 * operations. Nine operator-confirmed steps run strictly in order on a weak
 * RouterOS v6 box: archive locally, pause Hotspot, store a User Manager
 * backup on the router, delete only router-confirmed expired cards, purge
 * sessions/log, rebuild, restore Hotspot, and only then reboot. Every step
 * needs an explicit confirmation, shows its own state and counted result,
 * and failures surface as bounded safe reasons — never raw exception text.
 * Date-range deletion is intentionally absent: v6 rows read here carry no
 * verified expiry timestamp, so nothing is deleted by date guesswork.
 */
private val WIZARD_STEPS = listOf(
    WizardStepUi(
        MaintenanceStepId.ARCHIVE_LOCAL,
        "أرشفة المنتهية في الحسابات المحلية",
        "ينقل الكروت المنتهية المؤكدة وجلساتها المحفوظة على الهاتف إلى سجلات الحسابات المالية. إعادة التنفيذ تحدّث السجلات نفسها دون تكرار.",
        "ستُرحّل الكروت المنتهية المؤكدة إلى الحسابات المحلية على الهاتف. لن يُحذف شيء من الراوتر في هذه الخطوة.",
        "ترحيل محلي",
    ),
    WizardStepUi(
        MaintenanceStepId.DISABLE_HOTSPOT,
        "إيقاف خوادم Hotspot مؤقتاً",
        "يعطّل خوادم Hotspot العاملة فقط بعد إثبات أن اتصال الإدارة الحالي لا يعتمد عليها، ويتحقق بعد التعطيل. عند غموض الأدلة يُرفض التعطيل دون أي كتابة، ويحفظ قائمة الخوادم لاستعادتها لاحقاً.",
        "سيتوقف Hotspot مؤقتاً وينقطع المستخدمون المتصلون به حتى خطوة إعادة التفعيل. إن كان اتصال الإدارة عبر Hotspot أو تعذّر إثبات استقلاله ستُرفض الخطوة حمايةً لاتصالك. نفّذ خارج أوقات الذروة.",
        "إيقاف مؤقت",
    ),
    WizardStepUi(
        MaintenanceStepId.BACKUP_UM,
        "حفظ نسخة من قاعدة User Manager",
        "يفحص مساحة تخزين الراوتر أولاً، ثم يخزّن نسخة احتياطية من قاعدة User Manager على الراوتر نفسه قبل أي حذف، ويعرض اسم الملف المحفوظ في التقرير.",
        "ستُحفظ نسخة احتياطية من قاعدة User Manager على الراوتر. لا حذف قبل نجاح هذه الخطوة.",
        "حفظ النسخة",
    ),
    WizardStepUi(
        MaintenanceStepId.DELETE_EXPIRED,
        "حذف الكروت المنتهية المؤكدة",
        "يحذف فقط الكروت التي أكّد RouterOS انتهاء باقتها بعد استخدامها. المعطلة يدوياً لا تُمس، ولا حذف بنطاق تاريخ بلا تاريخ انتهاء موثق.",
        "حذف نهائي لا يمكن التراجع عنه من التطبيق؛ النسخة الاحتياطية في الخطوة السابقة هي وسيلة الرجوع. تأكد أن العدد يطابق آخر مزامنة حديثة.",
        "حذف المنتهية",
    ),
    WizardStepUi(
        MaintenanceStepId.PURGE_SESSIONS,
        "إغلاق جلسات User Manager ومسح سجلها",
        "يغلق جلسات User Manager ويحذفها ويمسح سجل الاستخدام على RouterOS v6 بعد الحذف.",
        "ستُغلق كل جلسات User Manager وتُحذف مع سجل الاستخدام؛ قد يقطع ذلك خدمات أخرى تعتمد User Manager/RADIUS.",
        "تنظيف الجلسات والسجل",
    ),
    WizardStepUi(
        MaintenanceStepId.REBUILD_DATABASE,
        "إعادة بناء قاعدة User Manager",
        "يطلب من الراوتر إعادة بناء قاعدة User Manager ثم يحدّث النسخة المحلية في التطبيق. قد يستغرق على راوتر ضعيف.",
        "إعادة البناء عملية ثقيلة نسبياً على راوتر ضعيف؛ لا تقطع الاتصال أثناءها وانتظر اكتمالها.",
        "إعادة البناء",
    ),
    WizardStepUi(
        MaintenanceStepId.REBUILD_LOG,
        "إعادة بناء سجل الاستخدام",
        "يطلب من الراوتر إعادة بناء سجل استخدام User Manager ثم يحدّث مخزن الجلسات المحلي ويعرض عدد السجلات.",
        "إعادة بناء السجل عملية على الراوتر؛ لا تقطع الاتصال أثناءها وانتظر اكتمالها.",
        "إعادة بناء السجل",
    ),
    WizardStepUi(
        MaintenanceStepId.RESTORE_HOTSPOT,
        "إعادة تفعيل Hotspot والتحقق منه",
        "يعيد تشغيل خوادم Hotspot التي أوقفها هذا المعالج فقط. متاحة أيضاً كاستعادة طارئة عند فشل أي خطوة سابقة.",
        "ستُعاد خوادم Hotspot التي أوقفها المعالج إلى العمل. إن كانت الصيانة لم تكتمل فسيعود التسلسل إلى خطوة الإيقاف.",
        "إعادة التفعيل",
    ),
    WizardStepUi(
        MaintenanceStepId.REBOOT,
        "إعادة تشغيل الراوتر",
        "يتحقق أولاً أن خوادم Hotspot المستعادة تعمل، ثم يطلب إعادة تشغيل الراوتر. إن فشل التحقق لا يُعاد التشغيل.",
        "سيعيد الراوتر تشغيل نفسه وينقطع كل المستخدمين دقائق. لا تنفّذ إلا بعد اكتمال الخطوات السابقة بنجاح.",
        "إعادة التشغيل",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagerMaintenanceWizardScreen(
    viewModel: MikroTikViewModel,
    onBack: () -> Unit = {},
) {
    val colors = netCraftColors()
    val connection by viewModel.currentConnection.collectAsStateWithLifecycle()
    val userManagerUsers by viewModel.userManagerUsers.collectAsStateWithLifecycle()
    val expiredCount = remember(userManagerUsers) {
        userManagerUsers.count { it.isConfirmedExpired }
    }
    val connected = connection != null

    val statuses = remember {
        mutableStateListOf(*Array(WIZARD_STEPS.size) { MaintenanceStepState.PENDING })
    }
    val messages = remember { mutableStateListOf(*Array<String?>(WIZARD_STEPS.size) { null }) }
    val counts = remember { mutableStateListOf(*Array<Int?>(WIZARD_STEPS.size) { null }) }
    var backupName by remember { mutableStateOf<String?>(null) }
    var rebootRequested by remember { mutableStateOf(false) }
    var runningIndex by remember { mutableStateOf(-1) }
    var disabledHotspotIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var pendingConfirmIndex by remember { mutableStateOf<Int?>(null) }
    var restoredFromDisk by remember { mutableStateOf(false) }
    var pendingStorageSkip by remember { mutableStateOf<String?>(null) }
    var repairSelected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var repairBusy by remember { mutableStateOf(false) }
    var repairMessage by remember { mutableStateOf<String?>(null) }
    var pendingRepairConfirm by remember { mutableStateOf(false) }
    var restoreChecked by remember { mutableStateOf(false) }

    // Restore persisted progress so leaving/killing the app after pausing
    // Hotspot still shows exactly where recovery stands.
    var restoredForHost by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(connection?.host) {
        val host = connection?.host ?: return@LaunchedEffect
        if (host == restoredForHost) return@LaunchedEffect
        restoreChecked = false
        val saved = runCatching { viewModel.loadMaintenanceState() }.getOrNull()
        if (saved != null && saved.routerHost.isNotBlank() && saved.routerHost != host) {
            // Progress from another router must never unlock destructive
            // steps (expired delete, hotspot ids) on this one.
            viewModel.clearMaintenanceState()
            for (i in statuses.indices) {
                statuses[i] = MaintenanceStepState.PENDING
                messages[i] = null
            }
            disabledHotspotIds = emptyList()
            restoredFromDisk = false
            repairMessage = "وُجدت حالة صيانة محفوظة لراوتر آخر (${saved.routerHost}) فأُلغيت ولم تُطبق على هذا الراوتر."
        } else if (saved != null && restoredForHost == null) {
            saved.statusesCsv.split(",").forEachIndexed { i, name ->
                if (i < statuses.size) {
                    statuses[i] = when (name) {
                        "DONE" -> MaintenanceStepState.DONE
                        "FAILED" -> MaintenanceStepState.FAILED
                        // A step RUNNING when the app died did not finish.
                        "RUNNING" -> {
                            messages[i] =
                                "توقفت الخطوة بسبب إغلاق التطبيق؛ تحقق من حالة الراوتر ثم أعدها"
                            MaintenanceStepState.FAILED
                        }
                        else -> MaintenanceStepState.PENDING
                    }
                }
            }
            disabledHotspotIds =
                saved.disabledHotspotIdsCsv.split(",").filter { it.isNotBlank() }
            restoredFromDisk = statuses.any { it != MaintenanceStepState.PENDING } ||
                disabledHotspotIds.isNotEmpty()
        }
        restoredForHost = host
        restoreChecked = true
    }

    LaunchedEffect(statuses.toList(), disabledHotspotIds, restoreChecked) {
        if (!restoreChecked) return@LaunchedEffect
        if (statuses.all { it == MaintenanceStepState.PENDING } &&
            disabledHotspotIds.isEmpty()
        ) {
            viewModel.clearMaintenanceState()
        } else if (statuses.last() == MaintenanceStepState.DONE) {
            viewModel.clearMaintenanceState()
        } else {
            viewModel.saveMaintenanceState(
                MaintenanceStateEntity(
                    routerHost = connection?.host ?: "",
                    statusesCsv = statuses.joinToString(",") { it.name },
                    disabledHotspotIdsCsv = disabledHotspotIds.joinToString(","),
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun gateFor(index: Int): MaintenanceGate = MaintenanceWizardPolicy.gate(
        step = WIZARD_STEPS[index].id,
        states = statuses.toList(),
        busy = runningIndex != -1 || repairBusy,
        connected = connected,
        expiredConfirmedCount = expiredCount,
        disabledHotspotCount = disabledHotspotIds.size,
    )

    fun run(index: Int, action: (onDone: (Boolean?, String?) -> Unit) -> Unit) {
        // Busy + gate re-checked at execution time, not only at tap time:
        // connection or counts may have changed while the dialog was open.
        if (runningIndex != -1 || repairBusy) return
        val gate = gateFor(index)
        if (gate is MaintenanceGate.Blocked) {
            messages[index] = gate.reasonAr
            return
        }
        runningIndex = index
        statuses[index] = MaintenanceStepState.RUNNING
        messages[index] = null
        action { success, message ->
            runningIndex = -1
            statuses[index] = when (success) {
                true -> MaintenanceStepState.DONE
                false -> MaintenanceStepState.FAILED
                // Blocked before any write (storage gate): back to pending
                // while the operator decides on the confirmed skip dialog.
                null -> MaintenanceStepState.PENDING
            }
            messages[index] = message
        }
    }

    fun executeStep(index: Int, skipStorageCheck: Boolean = false) {
        when (WIZARD_STEPS[index].id) {
            MaintenanceStepId.ARCHIVE_LOCAL -> run(index) { done ->
                viewModel.archiveExpiredCardsLocally(
                    onSuccess = { n ->
                        counts[index] = n
                        done(true, "رُحّل $n كرت منتهٍ إلى الحسابات المحلية")
                    },
                    onError = { done(false, SafeFailure.messageAr(it)) },
                )
            }
            MaintenanceStepId.DISABLE_HOTSPOT -> run(index) { done ->
                viewModel.disableHotspotForMaintenance(
                    onSuccess = { ids ->
                        disabledHotspotIds = ids
                        counts[index] = ids.size
                        done(true, "أُوقف ${ids.size} خادم Hotspot مؤقتاً")
                    },
                    onError = { err, ids ->
                        disabledHotspotIds = ids
                        counts[index] = ids.size
                        done(
                            false,
                            if (err.contains("رُفض")) err.take(240)
                            else SafeFailure.messageAr(err),
                        )
                    },
                )
            }
            MaintenanceStepId.BACKUP_UM -> run(index) { done ->
                viewModel.backupUserManagerDatabase(
                    onSuccess = { name ->
                        backupName = name
                        done(true, "حُفظت النسخة على الراوتر: ${SafeFailure.safeBackupName(name)}")
                    },
                    onError = { raw ->
                        if (BackupStoragePolicy.isStorageBlock(raw)) {
                            // No backup was attempted yet: offer the confirmed
                            // skip of the storage check, step stays pending.
                            pendingStorageSkip = raw
                                .removePrefix(BackupStoragePolicy.STORAGE_BLOCK_PREFIX)
                                .trim().take(240)
                            done(null, "توقف قبل النسخ لفحص التخزين؛ بانتظار قرارك")
                        } else {
                            done(false, SafeFailure.messageAr(raw))
                        }
                    },
                    skipStorageCheck = skipStorageCheck,
                )
            }
            MaintenanceStepId.DELETE_EXPIRED -> run(index) { done ->
                viewModel.cleanExpiredUserManagerUsers(
                    onSuccess = { n ->
                        counts[index] = n
                        done(true, "حُذف $n كرت منتهٍ مؤكد")
                    },
                    onError = { raw ->
                        val partial = SafeFailure.partialCountHint(raw)
                        if (partial != null) counts[index] = partial.first
                        done(
                            false,
                            (partial?.let {
                                "حُذف ${it.first} من ${it.second} قبل التوقف. "
                            } ?: "") + SafeFailure.messageAr(raw),
                        )
                    },
                )
            }
            MaintenanceStepId.PURGE_SESSIONS -> run(index) { done ->
                viewModel.cleanStaleUserManagerSessions(
                    onSuccess = { n ->
                        counts[index] = n
                        done(true, "أُغلق $n جلسة وحُذفت سجلات الاستخدام")
                    },
                    onError = { done(false, SafeFailure.messageAr(it)) },
                )
            }
            MaintenanceStepId.REBUILD_DATABASE -> run(index) { done ->
                viewModel.rebuildUserManagerLocalDatabase(
                    onSuccess = { done(true, "اكتملت إعادة البناء وحُدّثت النسخة المحلية") },
                    onError = { done(false, SafeFailure.messageAr(it)) },
                )
            }
            MaintenanceStepId.REBUILD_LOG -> run(index) { done ->
                viewModel.rebuildUserManagerLocalRecords(
                    onSuccess = { n ->
                        counts[index] = n
                        done(true, "حُدّث $n سجل جلسة محلي")
                    },
                    onError = { done(false, SafeFailure.messageAr(it)) },
                )
            }
            MaintenanceStepId.RESTORE_HOTSPOT -> run(index) { done ->
                val maintenanceFinished =
                    statuses[MaintenanceStepId.REBUILD_LOG.ordinal] ==
                        MaintenanceStepState.DONE
                val restoring = disabledHotspotIds.size
                viewModel.restoreHotspotAfterMaintenance(
                    disabledHotspotIds,
                    onSuccess = {
                        counts[index] = restoring
                        if (maintenanceFinished) {
                            disabledHotspotIds = emptyList()
                            restoredFromDisk = false
                            done(true, "أُعيد تفعيل $restoring خادم Hotspot")
                        } else {
                            // Emergency recovery: service is back, sequence
                            // restarts from the pause step with a clean slate.
                            disabledHotspotIds = emptyList()
                            for (i in 1 until statuses.size) {
                                statuses[i] = MaintenanceStepState.PENDING
                                counts[i] = null
                                messages[i] = null
                            }
                            backupName = null
                            done(true, "استعادة طارئة مكتملة؛ أعد التسلسل من خطوة إيقاف Hotspot")
                            counts[index] = restoring
                            statuses[index] = MaintenanceStepState.PENDING
                            messages[index] =
                                "استُعيد Hotspot ($restoring خادم) قبل اكتمال الصيانة؛ أعد التسلسل"
                        }
                    },
                    onError = { done(false, SafeFailure.messageAr(it)) },
                )
            }
            MaintenanceStepId.REBOOT -> run(index) { done ->
                viewModel.verifyHotspotAndRebootRouter(
                    disabledHotspotIds,
                    onSuccess = {
                        rebootRequested = true
                        done(true, "تُحقق من Hotspot وطُلبت إعادة تشغيل الراوتر")
                    },
                    onError = { done(false, SafeFailure.messageAr(it)) },
                )
            }
        }
    }

    pendingConfirmIndex?.let { idx ->
        val step = WIZARD_STEPS[idx]
        AlertDialog(
            onDismissRequest = { if (runningIndex == -1) pendingConfirmIndex = null },
            icon = {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (step.id.destructive) colors.error else colors.warning,
                )
            },
            title = {
                Text(
                    "تأكيد: ${step.title}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    buildString {
                        append(step.confirmBody)
                        if (step.id == MaintenanceStepId.DELETE_EXPIRED) {
                            append("\n\nالعدد المؤكد حالياً من آخر قراءة: $expiredCount كرت.")
                        }
                        if (step.id == MaintenanceStepId.BACKUP_UM) {
                            append("\n\nستُخزّن النسخة على الراوتر ويظهر اسمها في تقرير النتيجة.")
                        }
                        append(
                            "\n\nالاتصال: " +
                                if (connected) {
                                    "${connection?.name ?: ""} ${connection?.host ?: ""}:${connection?.port ?: ""}"
                                } else {
                                    "غير متصل"
                                },
                        )
                    },
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingConfirmIndex = null
                        executeStep(idx)
                    },
                    enabled = runningIndex == -1,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (step.id.destructive) colors.error else colors.primary,
                    ),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text(
                        step.confirmLabel,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingConfirmIndex = null },
                    enabled = runningIndex == -1,
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            },
        )
    }


    // Confirmed skip of the pre-backup storage check. Skipping the check
    // never skips the backup itself: deletion still requires a saved copy.
    pendingStorageSkip?.let { storageReason ->
        AlertDialog(
            onDismissRequest = { if (runningIndex == -1) pendingStorageSkip = null },
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = colors.warning)
            },
            title = {
                Text(
                    "فحص التخزين قبل النسخ",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    storageReason + "\n\nلم تُحفظ أي نسخة بعد. يمكنك إلغاء الخطوة " +
                        "وتحرير مساحة، أو تأكيد تخطي فحص التخزين ومحاولة النسخ رغم ذلك؛ " +
                        "إن رفض الراوتر لامتلاء المساحة ستفشل الخطوة ولن يُحذف شيء.",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingStorageSkip = null
                        executeStep(
                            MaintenanceStepId.BACKUP_UM.ordinal,
                            skipStorageCheck = true,
                        )
                    },
                    enabled = runningIndex == -1 && !repairBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text(
                        "تخطي الفحص والمحاولة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingStorageSkip = null },
                    enabled = runningIndex == -1,
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("إلغاء الخطوة", fontFamily = CairoFontFamily)
                }
            },
        )
    }

    // Confirmation for repairing specifically named cards. The exact list is
    // shown; execution re-reads the router and repairs only cards still
    // disabled with a valid profile.
    if (pendingRepairConfirm) {
        val confirmedNames = repairSelected.sorted()
        AlertDialog(
            onDismissRequest = { if (!repairBusy) pendingRepairConfirm = false },
            icon = {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = colors.warning)
            },
            title = {
                Text(
                    "تأكيد إصلاح كروت محددة",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    CardRepairPolicy.confirmationSummaryAr(confirmedNames) +
                        "\n\nالاتصال: " +
                        if (connected) {
                            "${connection?.name ?: ""} ${connection?.host ?: ""}:${connection?.port ?: ""}"
                        } else {
                            "غير متصل"
                        },
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingRepairConfirm = false
                        if (!repairBusy && runningIndex == -1 && connected) {
                            repairBusy = true
                            repairMessage = null
                            viewModel.repairSelectedCards(
                                confirmedNames,
                                onSuccess = { repaired, skipped ->
                                    repairBusy = false
                                    repairSelected = emptySet()
                                    repairMessage =
                                        "تم إصلاح $repaired كرت محدد والتحقق من تفعيله" +
                                            if (skipped > 0) "؛ تُخطي $skipped لعدم قابليته الآن" else ""
                                },
                                onError = { raw ->
                                    repairBusy = false
                                    repairMessage = if (raw.contains("أُصلح")) {
                                        raw.take(240)
                                    } else {
                                        SafeFailure.messageAr(raw)
                                    }
                                },
                            )
                        }
                    },
                    enabled = !repairBusy && runningIndex == -1 && connected &&
                        confirmedNames.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primarySolid, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text(
                        "إصلاح الكروت المحددة",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingRepairConfirm = false },
                    enabled = !repairBusy,
                    modifier = Modifier.heightIn(min = Spacing.touchTarget),
                ) {
                    Text("إلغاء", fontFamily = CairoFontFamily)
                }
            },
        )
    }

    val report = MaintenanceReport(
        archivedLocally = counts[MaintenanceStepId.ARCHIVE_LOCAL.ordinal],
        hotspotDisabled = counts[MaintenanceStepId.DISABLE_HOTSPOT.ordinal],
        backupName = backupName,
        expiredDeleted = counts[MaintenanceStepId.DELETE_EXPIRED.ordinal],
        sessionsPurged = counts[MaintenanceStepId.PURGE_SESSIONS.ordinal],
        recordsRefreshed = counts[MaintenanceStepId.REBUILD_LOG.ordinal],
        hotspotRestored = counts[MaintenanceStepId.RESTORE_HOTSPOT.ordinal],
        rebootRequested = rebootRequested,
        stepsDone = statuses.count { it == MaintenanceStepState.DONE },
        stepsFailed = statuses.count { it == MaintenanceStepState.FAILED },
    )
    val showReport = report.stepsDone > 0 || report.stepsFailed > 0 ||
        backupName != null || rebootRequested

    Scaffold(
        containerColor = colors.screenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "صيانة الكروت المنتهية",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        enabled = runningIndex == -1 && !repairBusy,
                        modifier = Modifier.size(Spacing.touchTarget),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.cardBg,
                    titleContentColor = colors.textPrimary,
                    navigationIconContentColor = colors.textPrimary,
                ),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.screenBg)
                .padding(padding)
                .padding(horizontal = Spacing.lg),
            contentPadding = PaddingValues(vertical = Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(Radii.md),
                    color = colors.cardBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = colors.primary,
                                modifier = Modifier.size(36.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Build,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Text(
                                "صيانة المنتهية خطوة بخطوة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = colors.textPrimary,
                            )
                        }
                        Text(
                            "كل خطوة بتأكيد صريح وبالترتيب، وخطوة واحدة فقط في كل مرة. " +
                                "الكروت المنتهية المؤكدة من آخر قراءة: $expiredCount. " +
                                "لا حذف بنطاق تاريخ: لا تاريخ انتهاء موثقاً من RouterOS v6 لكل كرت.",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                        )
                        LinearProgressIndicator(
                            progress = {
                                MaintenanceStepPresentation.progressFraction(statuses.toList())
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.primary,
                        )
                        Text(
                            "أنجزت ${report.stepsDone} من ${WIZARD_STEPS.size} خطوات" +
                                if (report.stepsFailed > 0) {
                                    " • فاشلة: ${report.stepsFailed} (أعدها بعد معالجة السبب)"
                                } else {
                                    ""
                                },
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = colors.textSecondary,
                        )
                        WizardBanner(
                            text = if (connected) {
                                "متصل بـ${connection?.name ?: "الراوتر"} " +
                                    "${connection?.host ?: ""}:${connection?.port ?: ""} — " +
                                    "نفّذ خارج الذروة؛ Hotspot سيتوقف مؤقتاً أثناء الصيانة."
                            } else {
                                "غير متصل بالراوتر: كل الخطوات معطلة حتى الاتصال، " +
                                    "ولا يُحذف شيء بناءً على بيانات قديمة."
                            },
                            container = if (connected) colors.warningContainer
                            else colors.errorContainer,
                            content = if (connected) colors.onWarningContainer
                            else colors.onErrorContainer,
                        )
                        if (restoredFromDisk) {
                            WizardBanner(
                                text = if (disabledHotspotIds.isNotEmpty()) {
                                    "حالة صيانة سابقة مستعادة: ${disabledHotspotIds.size} خوادم Hotspot " +
                                        "أوقفها المعالج ولم تُستعد بعد. أكمل الخطوات أو نفّذ إعادة التفعيل للاستعادة الطارئة."
                                } else {
                                    "حالة صيانة سابقة مستعادة من آخر جلسة؛ أكمل من الخطوة التالية غير المكتملة."
                                },
                                container = colors.warningContainer,
                                content = colors.onWarningContainer,
                            )
                        }
                        backupName?.let { name ->
                            Text(
                                "النسخة الاحتياطية المخزنة على الراوتر: " +
                                    SafeFailure.safeBackupName(name),
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.success,
                            )
                        }
                    }
                }
            }

            itemsIndexed(WIZARD_STEPS) { index, step ->
                val status = statuses[index]
                val gate = gateFor(index)
                val accent = when {
                    step.id.destructive -> colors.error
                    status == MaintenanceStepState.DONE -> colors.success
                    else -> colors.primary
                }
                Surface(
                    shape = RoundedCornerShape(Radii.md),
                    color = colors.cardBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Surface(
                                shape = RoundedCornerShape(Radii.sm),
                                color = accent.copy(alpha = 0.15f),
                                modifier = Modifier.size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    when (status) {
                                        MaintenanceStepState.DONE -> Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = colors.success,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        MaintenanceStepState.FAILED -> Icon(
                                            Icons.Filled.Error,
                                            contentDescription = null,
                                            tint = colors.error,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        MaintenanceStepState.RUNNING ->
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = accent,
                                            )
                                        MaintenanceStepState.PENDING -> Text(
                                            "${index + 1}",
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = accent,
                                            fontSize = 13.sp,
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(Spacing.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    step.title,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = colors.textPrimary,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    if (step.id == MaintenanceStepId.DELETE_EXPIRED) {
                                        step.description + " العدد الحالي: $expiredCount."
                                    } else {
                                        step.description
                                    },
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.textSecondary,
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { pendingConfirmIndex = index },
                                enabled = gate is MaintenanceGate.Allowed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(
                                    horizontal = 16.dp, vertical = 8.dp,
                                ),
                                modifier = Modifier.heightIn(min = Spacing.touchTarget),
                            ) {
                                if (status == MaintenanceStepState.RUNNING) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                } else {
                                    Text(
                                        if (status == MaintenanceStepState.FAILED) {
                                            "إعادة الخطوة"
                                        } else {
                                            "تنفيذ الخطوة"
                                        },
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = MaintenanceStepPresentation.stateLabelAr(status),
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (status) {
                                    MaintenanceStepState.DONE -> colors.success
                                    MaintenanceStepState.FAILED -> colors.error
                                    MaintenanceStepState.RUNNING -> colors.primary
                                    else -> colors.textSecondary
                                },
                            )
                        }
                        if (status == MaintenanceStepState.RUNNING) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = accent,
                            )
                        }
                        messages[index]?.let { message ->
                            Text(
                                message,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = when (status) {
                                    MaintenanceStepState.DONE -> colors.success
                                    MaintenanceStepState.FAILED -> colors.error
                                    else -> colors.textSecondary
                                },
                            )
                        }
                        if (gate is MaintenanceGate.Blocked &&
                            status != MaintenanceStepState.DONE &&
                            status != MaintenanceStepState.RUNNING &&
                            (index == statuses.indexOfFirst {
                                it != MaintenanceStepState.DONE
                            } || !connected)
                        ) {
                            Text(
                                gate.reasonAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = colors.warning,
                            )
                        }
                    }
                }
            }


            item {
                // Repair of specifically selected cards: disabled cards whose
                // profile is still valid. Selection is by exact username and
                // execution needs the confirmation dialog above.
                val repairable = userManagerUsers
                    .filter { !it.active && !it.profileExpired && it.username.isNotBlank() }
                    .sortedBy { it.username }
                val shownRepairable = repairable.take(CardRepairPolicy.MAX_CARDS_PER_RUN)
                val repairControlsEnabled = MaintenanceStepPresentation.controlsEnabled(
                    anyRunning = runningIndex != -1 || repairBusy,
                    connected = connected,
                )
                Surface(
                    shape = RoundedCornerShape(Radii.md),
                    color = colors.cardBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Text(
                            "إصلاح كروت محددة",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = colors.textPrimary,
                        )
                        Text(
                            "كروت معطلة وباقتها ما زالت صالحة من آخر قراءة: ${repairable.size}. " +
                                "حدّد كروتاً بالاسم ثم أكّد؛ يُعاد قراءتها من الراوتر قبل أي كتابة، " +
                                "والمنتهية الباقة لا تُصلح بإعادة التفعيل. " +
                                "الحد الأقصى ${CardRepairPolicy.MAX_CARDS_PER_RUN} كرت في المرة.",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = colors.textSecondary,
                        )
                        if (repairable.isEmpty()) {
                            Text(
                                "لا كروت معطلة قابلة للإصلاح حالياً.",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = colors.textSecondary,
                            )
                        }
                        shownRepairable.forEach { card ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = card.username in repairSelected,
                                    onCheckedChange = { checked ->
                                        repairSelected = if (checked) {
                                            if (repairSelected.size >=
                                                CardRepairPolicy.MAX_CARDS_PER_RUN
                                            ) {
                                                repairSelected
                                            } else {
                                                repairSelected + card.username
                                            }
                                        } else {
                                            repairSelected - card.username
                                        }
                                    },
                                    enabled = repairControlsEnabled,
                                    modifier = Modifier.size(Spacing.touchTarget),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        card.username,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = colors.textPrimary,
                                    )
                                    Text(
                                        "الباقة: ${card.profile.ifBlank { "—" }} • معطّل",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = colors.textSecondary,
                                    )
                                }
                            }
                        }
                        if (repairable.size > shownRepairable.size) {
                            Text(
                                "تُعرض أول ${shownRepairable.size} كرت فقط؛ أصلحها ثم عد للباقي.",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = colors.warning,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = { pendingRepairConfirm = true },
                                enabled = repairControlsEnabled && repairSelected.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primarySolid,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(
                                    horizontal = 16.dp, vertical = 8.dp,
                                ),
                                modifier = Modifier.heightIn(min = Spacing.touchTarget),
                            ) {
                                if (repairBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White,
                                    )
                                } else {
                                    Text(
                                        "مراجعة وتأكيد الإصلاح (${repairSelected.size})",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = when {
                                    repairBusy -> MaintenanceStepPresentation
                                        .stateLabelAr(MaintenanceStepState.RUNNING)
                                    repairMessage?.startsWith("تم") == true ->
                                        MaintenanceStepPresentation
                                            .stateLabelAr(MaintenanceStepState.DONE)
                                    repairMessage != null ->
                                        MaintenanceStepPresentation
                                            .stateLabelAr(MaintenanceStepState.FAILED)
                                    else -> MaintenanceStepPresentation
                                        .stateLabelAr(MaintenanceStepState.PENDING)
                                },
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textSecondary,
                            )
                        }
                        if (repairBusy) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = colors.primary,
                            )
                        }
                        repairMessage?.let { message ->
                            Text(
                                message,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = if (message.startsWith("تم")) {
                                    colors.success
                                } else {
                                    colors.error
                                },
                            )
                        }
                    }
                }
            }

            if (showReport) {
                item {
                    Surface(
                        shape = RoundedCornerShape(Radii.md),
                        color = colors.cardBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(Spacing.lg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                        ) {
                            Text(
                                "تقرير نتيجة الصيانة",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = colors.textPrimary,
                            )
                            report.linesAr.forEach { line ->
                                Text(
                                    "• $line",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.textPrimary,
                                )
                            }
                            if (disabledHotspotIds.isNotEmpty() &&
                                statuses[MaintenanceStepId.RESTORE_HOTSPOT.ordinal] !=
                                MaintenanceStepState.DONE
                            ) {
                                Text(
                                    "تنبيه: ما زالت ${disabledHotspotIds.size} خوادم Hotspot موقوفة " +
                                        "بفعل المعالج؛ لا تغلق الصيانة قبل إعادة تفعيلها.",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardBanner(text: String, container: Color, content: Color) {
    Surface(
        shape = RoundedCornerShape(Radii.sm),
        color = container,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.sm),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Icon(
                Icons.Filled.Warning,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text,
                fontFamily = CairoFontFamily,
                fontSize = 11.sp,
                color = content,
            )
        }
    }
}
