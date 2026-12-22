# تقرير التحقق: مطابقة شاشات إنشاء الكروت والمعاينة والباقات والمزامنة والرئيسية والصيانة مع MKCards الأصلية

> **المرجع:** البايت كود الفعلي لتطبيق MKCards v2.0.1 (build 26111103) بعد فك التشفير —
> `unpacked/pyc/mkcards_ui_flet_views_{hotspot,usermanager}_add_cards*.pyc` و `views_plans.pyc`
> و `views_card_designs.pyc` و `views_hotspot_pages.pyc`
> **المقارَن:** تطبيق NetCraft على فرع `devin/1792165659-netcraft-rebrand` (حزمة `com.example`)
> **تاريخ التحقق:** 2026-12-22

## 1) البنية الأصلية المؤكدة من البايت كود

### شاشة إضافة كروت الهوتسبوت (`_HotspotAddCardsView`)
التعليق الحرفي في الكود الأصلي: «تجميع شاشة إضافة كروت الهوتسبوت مع غلاف بصري موحّد»
والتخطيط موزّع كما يلي (من docstrings المكونات الحرفية):

| المكوّن | الموضع الأصلي | الملف الأصلي |
|---|---|---|
| `_PlanOptionsForm` | يمين الشاشة — القسم الأول «نموذج خيارات الباقة» | `plan_options_form.py` (±90 دالة) |
| `_RegisterBox` | يمين الشاشة — القسم الثاني «التسجيل + إجراءات فتح/طباعة PDF» | `register_box.py` |
| `_PrintBox` | يمين الشاشة — القسم الثالث «خيارات الطباعة + إنشاء الدفعة» | `print_box.py` |
| `_RecentBatchesTable` | يسار أعلى الشاشة «جدول آخر الدفعات» | `recent_batches_table.py` |
| `_TemplatePreview` | يسار أسفل الشاشة «معاينة بسيطة لشكل الكرت النهائي» | `template_preview.py` |
| `_SectionHeader` | عنوان قسم صغير مع خط سفلي | `section_header.py` |
| `_ComponentBase` | حوار موحد (Header+Body+Actions) + زر أيقوني مربع + أيقونة إيحاء (AMBER_400) | `component_base.py` |

شاشة اليوزرمنجر `_UserManagerAddCardsView` تعليقها الحرفي: «تجميع شاشة إضافة كروت اليوزرمنجر (Layout فقط)» — نفس التخطيط تماماً مع `usermanager_print_mode` وفروقات نصية فقط.

### حقول نموذج خيارات الباقة (بترتيب build الأصلي)
الباقة (منتقي `MANAGE_SEARCH`) → نقطة البيع (`STORE`) + إظهارها على الكرت (`sale_point_show_on_card` = «إظهار نقطة البيع على الكرت») → عدد الصفحات + عدد الكروت (عدّاد ±، مع `cards_count_pages_empty_hint` = «اجعل حقل عدد الصفحات فارغ لتغير») → بداية الكرت + نهاية الكرت → نمط الاسم + طوله + حالته (أعلى/أدنى) → صنف الكرت/نمط المرور (`PASSWORD`) + طوله → كلمة مرور ثابتة (`batch_fixed_password`) → استبعاد حرف/رقم + تفعيل + تلميح → الانتقال إلى تصاميم الكروت + إضافة باقة + إضافة راوتر.

### أصناف الكرت الرسمية (من `_open_password_style_picker`)
`pwd_same_as_username` = **نفس اسم المستخدم** · `pwd_random` = **عشوائي** · `pwd_fixed` = **ثابت** · `hotspot_pwd_empty` = **كلمة سر فارغة** — والحقل يستخدم تسمية `hotspot_card_format` = «صنف الكرت».

### تدفق إنشاء الدفعة (`_PrintBox`)
1. زر «اضافة +» (`hotspot_add_btn`) — مع منع `err_hotspot_plan_has_no_ending_limit` عندما لا تملك الباقة تحميلاً أو صلاحية أو وقتاً.
2. حوار طريقة الإنشاء (`_show_add_mode_dialog`): «اختر طريقة إنشاء الدفعة» — «توليد وإضافة للمايكروتك» / «توليد محلي دون إضافة» (+ `add_mode_local_only_free_unavailable` للنسخة المجانية).
3. حوار التأكيد `_confirm_create_hotspot_batch`: «تأكيد إنشاء الدفعة» + «سيتم إنشاء الدفعة وبدء التحقق. هل تريد المتابعة؟» + صفوف: الباقة، بروفايل السيرفر، عدد الكروت، عدد الصفحات، بداية/نهاية الكرت، طول الكود، بداية/نهاية الكود، السرعة (Rate Limit)، عدد المستخدمين المتزامنين، التحميل، الوقت، الصلاحية، سعر البيع، كلمة مرور ثابتة، تفعيل تلقائي، تأكيد الموزع/البقالة.
4. مراحل التنفيذ: `batch_create_loading` → `provision_connecting` → `provision_adding` (تم إضافة {done}/{total}) → `provision_finishing` → `msg_batch_created` / `advanced_batch_created` (دفعة مؤجلة).
5. طلب الإنشاء `_build_create_request` يشمل: `username_alphabet` و `password_alphabet` منفصلين، الأطوال، الحالات، `password_mode`، `fixed_password`، `exclude_char`، `code_length`، `code_starts_with`، `code_ends_with`، `sequence_start/end`، `count`، `defer_provisioning`.
6. تبويب الاستيراد: «طباعة سريعة اكثر من 5000 كرت عبر ملف استيراد» (`excel_import_*` — PDF/Excel/CSV/TXT مع فحص تكرار محلي وحد 100,000 صف).

### شاشة الباقات (`views_plans`) — تعليقها الحرفي: «شاشة عرض الباقات (Plans)»
شريط: تحديث + إضافة باقة + **استيراد باقات الهوتسبوت** + **استيراد باقات اليوزرمنجر** (لكل منها loading/result/success/failed/no_changes/empty). بطاقة الباقة: الاسم + رقائق «السعر/الوقت/التحميل/الصلاحية/عدد الكروت المرتبطة/قالب الطباعة» + شارة الوضع (`plan_mode_hotspot` = هوتسبوت، `plan_mode_usermanager` = User Manager، `plan_mode_external` = RADIUS خارجي) + تعديل/حذف (`RED_500`) مع تأكيد `plan_delete_confirm` = «حذف الباقة "{name}"؟ سيتم حذف الدفعات والكروت المرتبطة.» وترقيم صفحات.

### المعاينة
- `_TemplatePreview`: عناصر التصميم القابلة للسحب (`design_el_username/password/sale_point/serial_number/batch_number/print_date/qr/login_url`) + جدول المعلومات (الوقت/الصلاحية/التحميل/السعر) + القالب الافتراضي: «اسم الدخول» + «الوقت» + «السعر» + سطر «للتواصل والاستفسار الاتصال على : 770168083» + قيم العينة `100001 / PASS001`.
- شاشة التصاميم `_build_card_designs_loaded_view`: معاينة حية مع سحب العناصر، ملاءمة A4 تلقائية (`a4_auto_fit`)، أبعاد المليمتر، ربط الباقة بالقالب، اختيار التصميم.

## 2) نتيجة المقارنة مع تطبيق NetCraft الحالي

### أ) إنشاء الكروت — `UserManagerBatchDialog.kt`
| العنصر الأصلي | الحالة | الدليل |
|---|---|---|
| صنف الكرت (التسمية) | ✅ مطابق | سطر 743 «صنف الكرت» |
| أصناف الكرت الأربعة | ✅ **مُصلَح في هذا الالتزام** — كانت («اسم المستخدم = كلمة السر»، «كلمة سر عشوائية منفصلة»، «أرقام وحروف مدمجة») وأصبحت («نفس اسم المستخدم»، «عشوائي»، «ثابت»، «كلمة سر فارغة») حرفياً كالأصل | سطر 118 |
| كلمة مرور ثابتة (حقل عند «ثابت») | ✅ **مُضاف في هذا الالتزام** + تحقق `err_batch_fixed_password_required` | سطر 1026 و1052 |
| نقطة البيع + إظهارها على الكرت | ✅ مطابق | سطر 709 |
| عدد الصفحات/الكروت/بداية/نهاية الكرت/نمط الاسم/استبعاد حرف | ✅ موجود | سطور 915-999 |
| قالب الطباعة المرتبط بالباقة | ✅ موجود | سطر 558 |
| **طريقة الطباعة** (افتراضية/متسلسلة/كرت واحد/استيراد +5000) | ❌ غير موجودة — لا يوجد منتقي `hotspot_print_mode` | بحث 0 نتائج |
| **حوار طريقة إنشاء الدفعة** (مايكروتك/محلي) | ❌ غير موجود — يذهب التوليد مباشرة للراوتر | لا يوجد `add_mode_*` |
| **حوار تأكيد إنشاء الدفعة** بصفوف k/v | ❌ غير موجود (يوجد إشعارات AppFeedback فقط) | 0 نتائج لـ«تأكيد إنشاء الدفعة» |
| بداية/نهاية الكود كحقول منفصلة | ⚠️ جزئي — يوجد بادئة/لاحقة بدل `code_starts_with/ends_with` منفصلة عن الطول | سطور 969-987 |
| النصوص عبر جدول i18n | ⚠️ نصوص مباشرة في الكود — جدول MkStrings الحالي 519 مفتاحاً فقط (النسخة الموسعة 886 جاهزة في `kotlin_app/`) | `i18n/MkStrings.kt` |

### ب) المعاينة — `VoucherPrinterScreen.kt` + `CardDesignsScreen`
| العنصر الأصلي | الحالة | الدليل |
|---|---|---|
| معاينة حية لصفحات الطباعة | ✅ موجود | سطر 1117+ |
| باقة وسعر في المعاينة | ✅ موجود | سطر 730 |
| تعديل موضع/محاذاة العناصر | ✅ موجود | سطر 751 |
| عناصر التصميم الستة بأسمائها (الرقم التسلسلي/رقم الدفعة/تاريخ الطبعة/نقطة البيع/رابط الدخول/الباركود) | ⚠️ جزئي — تُطبع في PDF لكنها ليست عناصر قابلة للتحكم بأسمائها الأصلية | `design_el_*` |
| القالب الافتراضي بسطر «للتواصل والاستفسار الاتصال على : …» | ❌ غير موجود | 0 نتائج |
| ملاءمة A4 التلقائية (a4_auto_fit) | ❌ غير موجودة | — |
| تقييد مواضع العناصر داخل الكرت (تنبيه الخروج عن الحدود) | ❌ غير موجود — موثق أيضاً في SCREEN_REVIEW_AR.md (P1) | — |

### ج) الباقات — `UserManagerProfilesScreen.kt` / `HotspotScreen.kt`
| العنصر الأصلي | الحالة | الدليل |
|---|---|---|
| استيراد باقات اليوزرمنجر | ✅ موجود | سطر 191-221 |
| إضافة باقة | ✅ موجود | سطر 273-298 |
| رقائق البطاقة (السعر/الوقت/التحميل/الصلاحية/الكروت المرتبطة/قالب الطباعة) | ✅ موجودة | سطور 696-748 |
| **استيراد باقات الهوتسبوت** | ❌ غير موجود في شاشة الهوتسبوت | بحث 0 نتائج في HotspotScreen |
| **شارة وضع الباقة** (هوتسبوت/User Manager/RADIUS خارجي) | ❌ غير موجودة | — |
| **تأكيد حذف الباقة** «حذف الباقة "{name}"؟ سيتم حذف الدفعات والكروت المرتبطة.» | ❌ غير موجود | — |
| **ترقيم الصفحات** للقائمة | ❌ غير موجود | — |

## 3) لوحة الألوان الأصلية (مستخرجة من co_consts)
`#FBFCFE` أسطح الحقول · `#B8C4D2`/`#D9E1EA` حدود · `#142238` شاشة التصاميم الداكنة · `AMBER_400` إيحاء · `RED_500` حذف · مع `#00897B/#00ACC1/#1E88E5/#43A047/#E53935/#D81B60/#F4511E/#FB8C00/#FDD835/#8E24AA/#6D4C41` في التصاميم.
التطبيق الحالي يستخدم لوحة Teal/Green مخصصة قريبة لكن ليس بنفس الثوابت.

## 4) سجل الإصلاحات المنفذة في هذا الالتزام
1. **أصناف الكرت** مطابقة حرفياً للأصل: «نفس اسم المستخدم / عشوائي / ثابت / كلمة سر فارغة» مع تحديث توليد كلمة المرور (`when` block) لكل صنف.
2. **كلمة مرور ثابتة**: حقل جديد يظهر عند اختيار «ثابت» + منع المتابعة برسالة الأصل «أدخل كلمة المرور الثابتة، أو اختر كلمة مرور فارغة.».
3. **مشروع Kotlin مرجعي كامل** في `kotlin_app/` (14 ملفاً) يعيد بناء الشاشات الثلاث بنفس التخطيط والترتيب والنصوص من البايت كود، مع `Strings.kt` موسّع بـ886 نصاً يغطي 424/424 مفتاحاً مستخدَماً في هذه الشاشات — جاهز لدمج التسميات تدريجياً في تطبيق NetCraft.

## 5) الفجوات المتبقية المطلوبة للمطابقة الكاملة (بالأولوية)
1. حوار «اختر طريقة إنشاء الدفعة» (توليد وإضافة للمايكروتك / توليد محلي دون إضافة) قبل التنفيذ — ويشترط `defer_provisioning` للخيار المحلي.
2. حوار «تأكيد إنشاء الدفعة» بصفوف k/v بنفس ترتيب الأصل، ثم مراحل التقدم (الاتصال → الإضافة {done}/{total} → الإنهاء).
3. منتقي «طريقة الطباعة» الأربعة + تبويب الاستيراد السريع (>5000 كرت) بمسار `excel_import_*`.
4. «استيراد باقات الهوتسبوت» في شاشة الهوتسبوت + شارة وضع الباقة + تأكيد حذف الباقة بنص الأصل + ترقيم الصفحات.
5. عناصر المعاينة الستة القابلة للتحكم + القالب الافتراضي بسطر التواصل + ملاءمة A4 + تقييد المواضع.
6. توصيل النصوص بجدول i18n بدل النصوص المباشرة (استبدل تدريجياً من `kotlin_app/.../Strings.kt` الموسّع).

> **ملاحظة تحقق:** كل نصوص الأصل في هذا التقرير منقولة حرفياً من جدول i18n الداخلي للتطبيق (`i18n_dump.json` — 3322 مفتاحاً) ومن ثوابت البايت كود، وليست من إعادة صياغة.

---

## 6) الشاشة الرئيسية والمزامنة والصيانة — تحقق على مستوى الدوال (من البايت كود)

الوحدات الأصلية محل الفحص لهذه الشاشات (22 وحدة منفكّة + 16 وحدة سابقة = 38):
- **الرئيسية**: `views/main.py` + `views/dashboard_content.py` + `dashboard_sections/*` (8 وحدات) + `dashboard_snapshot.py` + `dashboard_announcement.py`
- **المزامنة**: `views/ledger_sync_status.py` + `views/movement_sync_indicator.py` + `controller/pages/owner_ledger_sync.py` + `owner_distributor_sync.py` + `dialogs/local_router_sync.py` + `um_sync_policy.py`
- **الصيانة**: `views/usermanager_system.py` (`_build_mobile_maintenance_view`) + `dialogs/selected_um_repairs.py`

### 6-1) مطابقة الدوال (اسم الدالة الأصلي ← التنفيذ Kotlin)

| الدالة الأصلية (من البايت كود) | التنفيذ في `kotlin_app/` | الحالة |
| --- | --- | --- |
| `_build_dashboard_stat_strip(ctx, snapshot, current_system_name)` | `DashboardScreen.StatStrip` + `StatCard` | مطابق |
| `_build_mobile_wallet_card(...)` + `_router_metric(label, value, icon, progress_value, ...)` | `WalletCard` + `RouterMetric` | مطابق |
| `_build_router_info_panel` (dashboard_sections/router_panel) | `RouterInfoPanel` + `InfoItem` | مطابق |
| `_build_neighbor_panel(...)` + `_build_neighbor_pagination_footer` + `_neighbor_column_keys/_label` | `NeighborsPanel` + ترقيم الجيران | مطابق |
| `_build_support_help_panel(ctx)` + `_open_link/_contact_button` | `SupportHelpPanel` | مطابق |
| `_build_about_app_panel(ctx)` | `AboutAppPanel` | مطابق |
| `_build_theme_ctx(ctrl)` — ألوان الأقسام `#2DD4BF/#0F766E/#FBBF24/#B7791F/#34D399/#047857` | ثوابت القسم في `DashboardScreen` | مطابق حرفياً |
| `_dashboard_fmt_money/_fmt_number` | `formatMoney` | مطابق |
| `_build_mobile_detail_header/_loading_panel` | `MobileDetailPage` | مطابق |
| `_SyncStatusBanner.__init__/did_mount/will_unmount/is_current` | `LedgerSyncStatusBanner` (`detailsOpen` = `_sync_details`) | مطابق |
| `_guarded_sync_action(callback, can_run)` | زر «مزامنة الآن» `enabled = canSync && !busy` | مطابق |
| `preserve_ledger_sync_details(previous, replacement)` | حفظ حالة الكشف بين إعادة البناء | مطابق |
| `_tr(ctrl, ar, en)` | `tr(isArabic, ar, en)` — النصوص الثنائية مضمّنة حرفياً | مطابق |
| `_show_owner_reconciliation_review(ctrl, tokens, review_current)` + `current/dispose/close/update/apply` | `LedgerReconciliationReviewDialog` + `ReviewResult` | مطابق |
| `_confirm_conflict_dismissal(ctrl, item, context, tokens, callback)` + `submit` | `LedgerConflictDismissalDialog` | مطابق |
| `_queue_dialog(...)` + `page_changed/render` — صفحة بحجم 50 | `LedgerQueueDialog` (50 لكل صفحة) | مطابق |
| `received_movement_sync_state(ctrl, row, collection)` — أولوية: `_pending_local`/`tag_pending_local` → status failed/pending → `_portal_snapshot.role` → `_sync.local_mode` → synced → unknown | `receivedMovementSyncState(row)` بنفس ترتيب الأولوية حرفياً | مطابق |
| `build_movement_sync_indicator(ctrl, state, key)` — «نفس رمز الأسهم لكل الحالات» + 18 فونت | `MovementSyncIndicator` (18dp) | مطابق |
| `read_owner_movement_sync_states(ctrl, record_type, entries, router_id)` | `MovementRow` + قراءة دفعة واحدة للصفحة المرئية | مطابق |
| `LocalRouterSyncDialog.__init__/update_stage/finish_success/finish_deferred/_continue/_dismissed` | `LocalRouterSyncDialog` + `LocalRouterSyncStage/UiState/Terminal` | مطابق |
| `build_usermanager_system_view(ctrl)` + `_expired_maintenance_*` (9 دوال مساعدة) | `ExpiredMaintenanceScreen` + `ExpiredMaintenanceState` | مطابق |
| `_build_mobile_maintenance_view` — الخطوات بألوانها الحرفية `#C4B5FD/#6D28D9` … | `MaintenanceStep` (ألوان مطابقة من co_consts) | مطابق حرفياً |
| `_format_expired_maintenance_stage(ctrl, label, total)` | تنسيق مراحل الخطوة `{stage} {label} {total}` | مطابق |

### 6-2) الثوابت الحرجة المثبتة من co_consts (وفُحصت آلياً)

| الثابت | القيمة في البايت كود | الاستخدام |
| --- | --- | --- |
| نقاط توقف الرئيسية | `920 / 560 / 1280 / 1540` | compact/narrow/wide/large-desktop |
| مهلة تسوية التحميل | `15` ثانية (`_schedule_loading_settle`) | build_dashboard_view |
| تأجيل تحديث النظرة العامة | `0.35` ثانية | `_deferred_overview_refresh` |
| السحب للتحديث | مسافة الزناد `2.0` ومهلة `1.15` ثانية | `_on_mobile_dashboard_scroll` |
| ألوان خطوات الصيانة | `#C4B5FD/#6D28D9/#38BDF8/#0369A1/#F87171/#B91C1C/#93C5FD/#1D4ED8` | بطاقات الخطوات (مؤكد من co_consts) |
| حجم صفحة حوار الإرسال | `50` | `_queue_dialog` |
| فونت مؤشر الحركة | `18` | `build_movement_sync_indicator` |
| ألوان SYNC_PENDING | داكن `#A16207` / فاتح `#FBBF24` | مؤشر الحركات |

### 6-3) مفاتيح i18n المستخرجة آلياً (126 مفتاحاً)

استخراج آلي بـ `dis.get_instructions()` (نمط `LOAD_ATTR t` + `LOAD_CONST` خلال 4 تعليمات) من 22 وحدة للشاشات الثلاث → **126 مفتاحاً فريداً**، **0 مفقود** في `MkStrings` (1690 مدخلاً). وحدات المزامنة تستخدم `_tr` بنصوص مضمّنة بدل الكتالوج — وهذا مطابق في التنفيذ.

منطق حوار المزامنة المحلية المثبت من الفك (`update_stage/finish_success/finish_deferred`):
- `_STAGE_KEYS`: `preparing/checking/preserving/updating/finishing` → نصوص `local_router_sync_stage_*`
- `update_stage`: `done = min(total, max(0, completed))` — `progress = done/total` — العدّاد `t('local_router_sync_counter').format(done, total)`
- `finish_success`: `_terminal='success'`، `progress=1` بلون النجاح، `result_text=t(local_router_sync_success_hint)`
- `finish_deferred(reason)`: `account=(reason=='account')` — `stage_text=t(account ? local_router_sync_account_required : local_router_sync_failed)` بلون الخطأ؛ عند الحساب يتغير العنوان إلى `t(local_router_sync_account_title)`؛ `reason_text=t('local_router_sync_reason_<reason>')` مرئي فقط عند وجود المفتاح (`_REASON_KEYS: conflict/storage/busy/account`)؛ `result_text=t(account ? local_router_sync_account_hint : local_router_sync_deferred_hint)`

### 6-4) حالة بيانات الرئيسية (dashboard_snapshot.py من البايت كود)

`DashboardSnapshot`: `key / loaded_at / selected_router_id / selected_router_name / preferred_system / router_map / plan_map / recent_batches / total_card_count / recent_batch_window_count / recent_card_window_count / router_panel_state / needs_overview_refresh` — و`RouterPanelState`: `router_status_text/tone/icon / router_type_value / version_value / temperature_value(+requires_cooling) / cpu_value / active_count_value / neighbor_count_value / neighbor_rows / usermanager_cards_total / hotspot_cards_total / usermanager_plan_count / hotspot_plan_count / host_value / identity_value / uptime_value / memory_value(+note/progress) / last_update_value / overview_error` — منفذة في `ui/dashboard/DashboardModels.kt` بنفس الحقول.

### 6-5) إصلاحات الترجمة المكتشفة بالبناء الفعلي

البناء الكامل (`./gradlew :app:assembleDebug`) كشف انحدارات سابقة أُصلحت:
1. `Modifier.scrollable(..., reverseDirection = true)` — الاسم الصحيح للمعامل (كان `reverseScrolling` خطأً).
2. إعادة `import androidx.compose.material3.Icon` في `PlanOptionsForm` و`RegisterBox` (كان محذوفاً مع بقاء الاستخدام).
3. استدعاءات الدوال المحلية `usermanagerPrintModeLabel()/cardWidthMmLabel()/cardHeightMmLabel()` بدون بادئة `MkStrings.` (ليست أعضاء في الكائن).
4. إضافة `overviewError` إلى `RouterPanelState` (حقل `overview_error` المثبت) و`DashboardModels.kt` بأنواع `DashboardSnapshot/MkDashBatch/RouterPanelState/NeighborRow`.
5. إنشاء `ui/sync/LocalRouterSyncDialog.kt` بالمنطق المفكوك أعلاه (كان مُستوردًا من MainActivity دون تعريف).

**نتيجة البناء النهائية: `BUILD SUCCESSFUL` — `app-debug.apk` (16MB)** بعد إضافة الشاشات الثلاث (DashboardScreen 722 سطراً + DashboardModels 79 / LedgerSyncStatus 513 + LocalRouterSyncDialog 197 / ExpiredMaintenanceScreen 469) و`Strings.kt` بـ1690 مدخلاً (1944 سطراً).
