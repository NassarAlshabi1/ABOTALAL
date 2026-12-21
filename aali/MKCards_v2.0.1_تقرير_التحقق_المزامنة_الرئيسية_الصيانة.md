# تقرير التحقق (2): المزامنة والشاشة الرئيسية والصيانة مقابل MKCards الأصلي

**المنهجية:** نفس منهجية التقرير الأول — تحليل **البايت كود الفعلي** (`unpacked/pyc/`، Python 3.12) عبر تعليمات `ctrl.t('key')` واستخراج الأصناف والدوال والثوابت. لا تخمين.
**النطاق:** 20 وحدة (الشاشة الرئيسية بأقسامها، المزامنة بمؤشراتها وحواراتها، الصيانة ببوابتها وخطواتها).

---

## 1) الشاشة الرئيسية (Dashboard)

**البنية المعمارية المثبتة:**
- نقطة الدخول `build_dashboard_view()` → التنفيذ الكامل في `dashboard_content.py` («الواجهة الرئيسية المختصرة بأسلوب تطبيق محفظة»)
- **طبقة بيانات منفصلة** `DashboardSnapshot` (`dashboard_snapshot.py`): «الحسابات والاستعلامات تتم في الخلفية. شاشة Dashboard تقرأ Snapshot جاهزاً بدلاً من تنفيذ DB أثناء build()» — حقول Snapshot المثبتة: `loaded_at, selected_router_id/name, preferred_system, router_map, plan_map, recent_batches, total_card_count, recent_batch_window_count, recent_card_window_count, router_panel_state, needs_overview_refresh`
- `RouterPanelState` المثبتة: `selected_router_name, overview_error, router_status_text/tone/icon, router_type_value, version_value, temperature_value, temperature_requires_cooling, cpu_value, active_count_value, neighbor_count_value, neighbor_rows, usermanager_cards_total, hotspot_cards_total, usermanager_plan_count, hotspot_plan_count, host_value, identity_value, uptime_value, memory_value, memory_note, memory_progress`
- عتبات مثبتة: تحديث نظرة عامة كل 45 ثانية، شبابيك دفعات 30/90 يوماً، سقف جلب 200، تنبيه تبريد عند تجاوز حرارة الراوتر العتبة (`dashboard_temperature_requires_cooling`)
- سياق السمة `DashboardThemeCtx`: `is_rtl, dark_theme, compact_view, narrow_view` + درجات ثابتة `#2DD4BF / #0F766E / #FBBF24 / #B7791F / #34D399 / #047857` + نقاط توقف 920/560 و1280/1540

**التركيب (المثبت من `_build_dashboard_loaded_view`):** شريط إحصاءات + بانر إعلانات + بطاقة محفظة جوال + لوحة معلومات الراوتر + لوحة الجيران + خدمات + أنشطة حديثة + إرشاد ومساعدة + شراء نسخة + حول التطبيق + إدارة الكلاود + محور إدارة ميكروتك (Winbox/NetWatch/IP Bindings/إعادة تشغيل) + تفاصيل جوال لكل قسم + سحب للتحديث («اسحب للأسفل لتحديث» / «جارٍ التحديث ...»)

**شريط الإحصاءات (مفاتيح مثبتة):** `dashboard_last_update` / `last_sync_dt`، `dashboard_data_status` / `dashboard_data_ready`، `accounting_total_sale` / `total_sale`، `dashboard_card_total`، `dashboard_cards_last_30_days` / `dashboard_cards_sold` / `sold_cards`، `dashboard_usermanager_cards`، `dashboard_cards_remaining` / `remaining_cards`، `dashboard_hotspot_cards`، `dashboard_active_users` / `active_count_value`، `dashboard_router_status` — بأيقونات `INVENTORY_2_OUTLINED`/`INVENTORY`

**لوحة معلومات الراوتر (17 مفتاحاً):** `router_info_select_router, dashboard_manage_routers, refresh, cloud_create, dashboard_host, dashboard_identity, dashboard_last_update, router_version, dashboard_uptime, dashboard_memory, dashboard_router_health, router_cpu, router_temperature, dashboard_active_users, dashboard_usermanager_cards, dashboard_hotspot_cards, dashboard_plan_mix`

**لوحة الجيران:** `router_neighbors_title/total/select_router/empty/table_hint` + إجراءات NetWatch (`netwatch_monitor_neighbor_actions/choose/alias`) + ترقيم بنمط جداول الكروت (`pagination_first/previous/next/last`, `batch_show/batch_total`). عناوين أعمدة الجدول **نصوص ثنائية مضمّنة حرفياً**: Interface/الواجهة، Address/العنوان، IPv4/IPv6/MAC، Identity/الهوية، Platform/المنصة، Version/الإصدار، Board/اللوحة، Uptime/وقت التشغيل، Age/العمر، Discovered by/اكتُشف بواسطة

**لوحة الخدمات (نصوص مضمّنة حرفياً):** «موزعين الكروت — الدفعات والأرصدة والتحصيلات»، «دفتر حساب بقالات — له وعليه وكشف حركة الحساب»، «النسخ الاحتياطية — settings_backups_subtitle»، «معلومات الراوتر»، «الأنشطة الحديثة»، «الإرشاد والمساعدة — الدعم عبر واتساب وتليجرام وشرح الاستخدام في فيسبوك» (`SUPPORT_AGENT`)، «شراء نسخة — حسابات الدفع وتعليمات التحويل»

**الأنشطة الحديثة:** `dashboard_recent_activity, dashboard_batch_cards, dashboard_card_total, dashboard_no_recent_batches, refresh`

**بانر الإعلانات:** شريط متحرك (ticker) بقياس عرض النص، ألوان `#FBBF24/#B7791F`، نص احتياطي «سيُفعّل الرابط بعد ربط السيرفر»، أيقونة `CAMPAIGN_OUTLINED`

**إدارة الكلاود (تدفق كامل بنصوص مضمّنة):** لا راوتر محدد → «اختر الراوتر أولاً ثم افتح صفحة الكلاود» → مرتبط: «لن يُنشأ عنوان أو منفذ جديد...» → إنشاء `cloud_create` «سيحجز الخادم عنوان VPN ومنفذاً فريدين...» → انتظار الخادم → `cloud_router_not_found` → إعادة جلب → نجاح «تم إنشاء الكلاود بنجاح» + تحقق L2TP → عرض بيانات الدخول (بوابة الكلاود / بورت API الداخلي / اسم المستخدم)

**حول التطبيق (نصوص مضمّنة حرفياً):** «حل متكامل لإنشاء وإدارة وطباعة بطاقات MikroTik لأنظمة اليوزرمنجر والهوتسبوت.» + «إصدار التطبيق» (من MKCARDS_VERSION) + «التطوير والصيانة — فريق MKCards — تطوير مستمر لتحسين الأداء وتجربة الاستخدام.» + «حقوق النشر — MKCards. جميع الحقوق محفوظة.»

**طلب شراء نسخة (نصوص مضمّنة):** رفع الطلب + صورة الإيداع (اختيار/تم اختيار صورة الإيداع) + حالات «قيد المراجعة/مكتمل/مرفوض» + «ملاحظة الإدارة:» + «تم تحديث الحالة تلقائيًا بعد تجديد الحساب.»

---

## 2) المزامنة

**أ. لافتة حالة المزامنة المالية** (`views_ledger_sync_status` — مشتركة لكل الحسابات «Shared, customer-facing status for durable financial synchronization»):
- `_SyncStatusBanner` يبقي تقدم الخلفية محصوراً في الصف المُحمَّل حالياً (`did_mount/will_unmount/is_current`)
- `preserve_ledger_sync_details` يحمل حالة كشف التفاصيل `_sync_details` بين إعادة البناء
- `_guarded_sync_action` يفوض نية واجهة واحدة دون تغيير عملية المزامنة الجارية

**ب. رسائل تعارض المالك (نصوص ثنائية مضمّنة `_tr` — 74 زوجاً في هذا الملف، حرفية):**
- `bootstrap_requires_empty_stream`: «يوجد سجل سحابي سابق لهذا الحساب. الحركات المحلية محفوظة وتحتاج مراجعة قبل مزامنتها.»
- `linked_distributor_readonly`: «تم تفعيل الوصول المشترك إلى حساب الموزع. الحركات المحلية محفوظة...»
- `assigned_shop_readonly`: «حساب البقالة مسند إلى موزع...» / `custody_closed`: «تخص إحدى الحركات عهدة مقفلة...» / `distributor_balance_insufficient` + عدم تطابق الحساب/الحركة — 8 رسائل مثبتة
- أنواع الحركات (`_item_label`): «حركة حساب بقالة، تعديل قيد بقالة، تسليم عهدة للموزع، تحصيل من الموزع، طلب تسجيل تحويل للمالك، تصحيح حركة موزع، حركة حساب»

**ج. حوار مراجعة الربط وتهيئة المزامنة:** «يبقى تاريخ الحسابات المرتبطة محفوظاً على هذا الجهاز...» + إحصاء: حسابات موزعين مرتبطة يبقى تاريخها محلياً / الحسابات المستقلة (X موزع، Y بقالة) / طلبات سابقة ستُحفظ للمراجعة / عناصر الحسابات المستقلة → تأكيد «جارٍ تهيئة سجل الإرسال…» → «تمت تهيئة سجل الإرسال. راجع حالة المزامنة بعد إغلاق المراجعة.» مع رسائل فشل محفوظة

**د. حوار إلغاء حركة غير معتمدة:** «إلغاء الحركة غير المعتمدة؟ — تبقى الحركة محفوظة في سجل المراجعة ولن تُرسل مجددًا. لا يتغير أي قيد معتمد.»

**هـ. مؤشر مزامنة الحركات** (`views_movement_sync_indicator`): حالات مثبتة `unknown / _pending_local (tag_pending_local) / failed / pending / local / synced` تُقرأ من `owner_movement_sync_states` بصفحة ظاهرة واحدة («Read one scoped batch for the visible page, never one query per card») — رمز أسهم قابل لإعادة الاستخدام لكل الحالات بألوان `SYNC_PENDING_DARK/LIGHT`

**و. حوار مزامنة الراوتر المحلي** (`dialogs_local_router_sync`): «تقدم مرئي للحفظ المحلي بعد دخول الراوتر — المتصل ينفذ كل العمل، وهذه الواجهة لا تنفذ عمليات DB/مصادقة/راوتر/ملفات» — مراحل `local_router_sync_stage_*` + نتائج معلّلة بأسباب محصورة: `conflict / storage / busy / account` فقط (لا تُعرض رسائل استثناءات أبداً) + عناوين `local_router_sync_title/counter/result/continue/success/success_hint/account_required/account_title/account_hint/deferred_hint`، عرض الحوار 460

---

## 3) الصيانة

**أ. بوابة صيانة النظام (client API)** — في `AppController`:
- نبضة تتحقق من `reason == 'system_maintenance'` مع `client_api_admin_contact_on_maintenance`
- رسالة الصيانة تُبنى من حقول الخادم `maintenance_message_ar` / `maintenance_message_en` + «الوقت المتوقع للانتهاء:» (`client_api_maintenance_expected_end`)
- حوار الحجب يفرق بين عنوانين: `client_api_maintenance_title` «النظام متوقف للصيانة» + `client_api_maintenance_subtitle` «تم إيقاف MKCards مؤقتًا حتى تكتمل أعمال الصيانة والتحديثات. سيعيد المسؤول تشغيله يدويًا بعد انتهاء العمل.» — مقابل `client_api_access_denied_title/subtitle` للحجب العادي

**ب. صيانة الكروت المنتهية (User Manager)** — `views_usermanager_system` (شاشة جوال `expired_maintenance`):
- **الخطوات المثبتة:** حذف الكروت المنتهية (`delete_expired` بميزة أعمال `cards.delete_expired`) ← الترحيل المالي ← النسخة الاحتياطية ← إعادة بناء القاعدة ← إعادة تشغيل الراوتر — كل خطوة بطاقة بحالة «معلّق/جارٍ/تم/فشل» (`expired_maintenance_pending/running/done/failed`) وزر `expired_maintenance_run_step`
- تأكيد لكل خطوة: `expired_maintenance_confirm_step_action` «تأكيد وتنفيذ» + `expired_maintenance_confirm_step_prompt` «هل تريد تنفيذ هذه الخطوة: {step}؟»
- خيار `delete_with_sales` «تنظيف السجلات المحلية مع حفظ الحسابات» + تحذير ذروة الأداء `expired_maintenance_peak_warning` + جاهزية `expired_maintenance_ready` + عدّاد المنتهي `expired_maintenance_load_count`
- حماية التنفيذ: `expired_maintenance_busy_blocked` «انتظر حتى تنتهي خطوة الحذف الحالية.» + `expired_maintenance_no_router` + فحص اتصال `expired_maintenance_connection_check/failed` + فحص تخزين النسخة `expired_backup_storage_check/skipped` + بطء إعادة البناء `expired_maintenance_rebuild_slow_wait`
- تقرير النتيجة: `delete_expired_cards_report` «الراوتر: تم حذف {deleted}، غير موجود {missing}، فشل {failed}. تم حفظ سجل الحسابات المالي.» + انتقال `expired_maintenance_last_done`
- سكربتات الهوتسبوت على الراوتر مثبتة بأوامر حرفية: `/ip hotspot enable [find];` / `/ip/hotspot` مع مراحل `__mkcards_stage:expired_hotspot_disable/enable` وتحققها (`expired_maintenance_hotspot_missing`, `..._enable_not_confirmed`) + شبكة أمان إعادة تفعيل الهوتسبوت مع إعادة محاولة (`enable_expired_um_hotspot_safety`)

**ج. الصيانة العميقة المتقدمة** (`views_usermanager_advanced` — «Advanced User Manager tools with date-time based deep maintenance»، بميزة `cards.maintenance`): خطوات: حذف المحدد (`um_deep_delete_selected` + تقرير `um_deep_delete_report`)، تنظيف السجلات (`expired_maintenance_step_log_cleanup_title`)، إعادة بناء القاعدة + انتظار جاهزية سجل الإعادة (`delete_expired_cards_stage_db_rebuild_wait_ready`, `delete_expired_cards_stage_rebuild_log_wait_ready`)، إعادة التشغيل — مع حمايات `um_deep_select_cards_first` / `um_deep_selection_stale` (تعتيم على remote_id)

**د. تدفق حذف المنتهي المُدرَج** (مفاتيح الكتالوج المثبتة 24+): مراحل التنفيذ `delete_expired_cards_stage_financial_migration / delete_ids / db_rebuild / db_optimize / db_rebuild_wait_ready / reboot / hotspot_disable / hotspot_enable` + `delete_expired_cards_steps_title` «مسار التنفيذ» + `delete_expired_cards_start_process` «بدء العملية» + `delete_expired_cards_execution_note` «أبقِ هذه النافذة مفتوحة حتى يتم إرسال أمر إعادة تشغيل الراوتر.» + حذف بنطاق تاريخ `delete_by_date_range_*` (من/إلى/تحقق/تحميل/تأكيد {batches} دفعة ({cards} كرت)) + `delete_local_anyway` «حذف من النظام على أي حال» + شرط RouterOS `delete_expired_cards_domain_condition_done`

---

## 4) نتيجة التحقق — الأرقام

فحصتُ **427 مفتاح i18n حقيقياً** عبر 20 وحدة:

| الوحدة | المفاتيح | CSV | Strings.kt (بعد التحديث) |
|---|---|---|---|
| views_dashboard_content | 51 | 51/51 | 51/51 |
| dashboard_sections_router_panel | 17 | 17/17 | 17/17 |
| dashboard_sections_services/activity/announcement/base/mikrotik | 14 | 14/14 | 14/14 |
| dashboard_snapshot | 4 | 4/4 | 4/4 |
| views_usermanager_system (الصيانة) | 51 | 51/51 | 51/51 |
| views_usermanager_advanced (العميقة) | 68 | 68/68 | 68/68 |
| views_hotspot_system | 10 | 10/10 | 10/10 |
| views_batches (حذف المنتهي/النطاق) | 248 | 246/248 | 246/248 |
| dialogs_local_router_sync | 7 | 6/7 | 6/7 |
| controller_pages_navigation | 19 | 19/19 | 19/19 |

**النتائج:**
1. **3 مفاتيح فقط خارج الكتالوج** (لا نص أصلي لها حتى في MKCards نفسه): `preparing` (استدعاء حرفي في `LocalRouterSyncDialog.__init__`)، `error` و`label_key` (في `views_batches`) — **لم تُضف** إلى Strings.kt ولم يُختلق لها نص؛ سلوك النسخة الأصلية هو fallback
2. **314 مفتاحاً كانت مفقودة من Strings.kt وأُضيفت** — الطبقة الآن **1223 سلسلة** (نسختا `kotlin_app` و`ABOTALAL` متزامنتان)
3. لافتة المزامنة المالية تعتمد **74 نصاً ثنائياً مضمّناً** (`_tr(ar, en)` يختار حسب `ctrl.state.lang`) وأقسام اللوحة الرئيسية نصوص مضمّنة عربية/إنجليزية — هذه ليست في الكتالوج ويجب نسخها **حرفياً** في Kotlin (مذكورة أعلاه بالعربية كما في الكود)
4. كل النصوص والبنى أعلاه هي المرجع الرسمي لبناء الشاشات الثلاث في Kotlin — لا يُسمح بإضافة أو صياغة غير واردة في الكود الأصلي
