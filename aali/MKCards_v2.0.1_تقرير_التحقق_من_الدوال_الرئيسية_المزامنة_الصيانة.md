# تقرير التحقق من الدوال (3): الشاشة الرئيسية والمزامنة والصيانة — مطابقة MKCards

**المنهجية:** مستوى أعمق من التقريرين السابقين — لا نكتفي بمفاتيح i18ن بل نستخرج **عقد كل دالة** (الدالة، وسائطها، ثوابتها الرقمية والنصية، الحقول التي تكتبها، والدوال التي تستدعيها) من تعليمات البايت كود الفعلية لـ Python 3.12.
**الأداة:** `scripts/function_inventory.py` → **500 عقد دالة** عبر 21 وحدة في `scripts/function_inventory.tsv`.
**التحقق الصارم للمفاتيح:** `scripts/verify_keys3.py` — مستخرج يجتاز حتى `CALL` الفعلي بدل نافذة 4 تعليمات (يستبعد مفاتيح القواميس ومفاتيح التحكم Flet).
**إثبات البناء:** `assembleDebug` ناجح — APK حقيقي 16MB (أول بناء ناجح كامل للمشروع).

---

## 1) تصحيح جوهري: مفاتيح لم تكن ترجمة أصلاً (إيجابيات كاذبة مثبتة)

بتعقب `LOAD_ATTR t(m)` حتى `CALL` المقابل تبين أن 14 مفتاحاً تسببت فيه نافذة الاستخراج القديمة **ليست استدعاءات t() حقيقية**:

| السلسلة | الحقيقة المثبتة من تفكيك التعليمات |
|---|---|
| `sold_cards` / `remaining_cards` | مفاتيح قاموس `snapshot.get('sold_cards')` في `_build_dashboard_stat_strip` (offsets 848/1154) — ليست ترجمة |
| `mikrotik_management_services` | وسط ResponsiveRow في `build_mikrotik_management_hub` (offset 472) |
| `mikrotik_workspace_open` / `netwatch_telegram_open` / `mikrotik_ip_bindings_open` / `mikrotik_router_reboot_open` | مفاتيح تحكم Flet (وسيط `key` في `card(key, title, subtitle, icon, callback)`) |
| `netwatch_monitor_choose` / `netwatch_monitor_alias` | مفاتيح تحكم في `_neighbor_actions` (لا تمر عبر t()) |
| `expired_maintenance_load_count` | اسم قيد عملية تحميل العدد في `_load_expired_count` — نص الفشل الحقيقي `expired_maintenance_count_failed` |

**الدالة `card()` نفسها** تترجم داخلياً: `t(title)` (offset 438) و`t(subtitle)` (offset 1168) وتستخدم `t(subtitle)` كتلميح (offset 24). إذن المفاتيح الحقيقية في محور الميكروتك هي: `mikrotik_management_title`, `mikrotik_management_workspace(+_hint)`, `netwatch_monitor_title`, `mikrotik_management_monitoring_hint`, `ip_bindings_title(+_subtitle)`, `router_reboot_title(+_hint)`.

## 2) نتيجة الاستخراج الصارم — 189 مفتاحاً، تغطية 100%

`verify_keys3.py` عبر 26 وحدة (الثلاث شاشات + الجيران + winbox + snapshot + الإعلانات + سياسات UM):

- **188 مفتاحاً في كتالوج CSV + `preparing`** (المفتاح الاحتياطي الوحيد)
- **صفر مفاتيح ناقصة من Strings.kt** بعد الإضافات
- **المفاتيح الديناميكية** لا تظهر كنص حرفي في `t()` لكنها مثبتة بخرائطها:
  - `_STAGE_KEYS = ('preparing','checking','preserving','updating','finishing') → 'local_router_sync_stage_'`
  - `_REASON_KEYS = ('conflict','storage','busy','account') → 'local_router_sync_reason_'`
  - `__mkcards_stage:expired_{financial_migration, backup_database, delete_ids, db_rebuild, db_optimize, db_rebuild_wait_ready, reboot}` (frozenset من الوحدة)
- **إكمال المجموعات:** أضيفت 464 مفتاح كتالوج لمجموعات الشاشات الثلاث (`cloud_*`, `purchase_*`, `expired_maintenance_*`, `expired_backup_*`, `delete_expired_cards_*`, `delete_by_date_range_*`, `local_router_sync_*`, `um_router_cards_repair_*`, `ip_bindings_*`, `router_reboot_*`, `netwatch_monitor*` …) — **Strings.kt الآن 1690 ثابتاً** مع ترميز الأسطر الجديدة `\n` في القيم متعددة الأسطر.
- قيم fallback المثبتة من `t()` في `mkcards_ui_flet_i18n.pyc`: `STRINGS.get(lang, base).get(key, base.get(key, key))` — أي أن المفتاح الغائب **يُعرض كاسم المفتاح نفسه** (`preparing` = "preparing" كما في الأصل).

## 3) الشاشة الرئيسية — عقد الدوال المثبتة

### views/main.py (4 دوال)
| الدالة | العقد المثبت |
|---|---|
| `build_main_root(ctrl)` | غلاف بدون قائمة جانبية؛ Overlay `main_navigation_loading_overlay` بشفافية 0.96/0.99 وشعار 90؛ `_active_view_signature`؛ تبعيات `is_compact_view/is_large_desktop_view/laptop_layout_tier/is_mobile_platform/adaptive_page_margin/adaptive_spacing/is_android_platform` |
| `_main_view_name(ctrl, idx, settings_idx, profile_idx)` | خريطة التنقل 0..6: `dashboard, usermanager_system, hotspot_system, hotspot_actives, card_designs, accounting, expenses, profile, settings, settings_fallback` |
| `build_main_content(ctrl)` | حسب `nav_index`؛ حواجز الوصول: `reason_code=daily_card_limit_exceeded → access_policy_quota_title`، `paid_feature_required → access_policy_paid_feature_title`، `access_policy_unavailable_title` + `LOCK_OUTLINE`؛ قياس بطء البناء 1000ms/150ms |
| `<lambda>(_e)` | معالج تحميل فقط |

### dashboard_snapshot.py (12) — طبقة بيانات معزولة
- `DashboardSnapshot` (dataclass، الحقول 13 حرفاً كما في التقرير 2) + `RouterPanelState` (23 حقل)
- **`build_dashboard_snapshot(ctrl)`**: يقرأ `router_info_select_router` → `router_id` → فشل/تجديد/نجاح (`router_info_refresh_failed/refreshing/refreshed`)، ثم 20 قيمة حالة الراوتر (`router_status_text/tone/icon, router_type_value, version_value, temperature_value(+requires_cooling), cpu_value, active_count_value, neighbor_count_value, neighbor_rows, host/identity/uptime/memory_value(+note/progress), last_update_value`) و4 عدّادات كروت/باقات؛ ثوابت: نافذة 30/90 يوم، سقف 200، مهلة 45.0
- **`dashboard_temperature_requires_cooling(value)`** — عتبة **40.0** حرفياً؛ النمط `[-+]?\d+(?:[.,]\d+)?` في `_DASHBOARD_TEMPERATURE_NUMBER_RE`
- **`compact_dashboard_byte_value` / `format_dashboard_memory_value`** — ترتيب used / total بفاصل `' / '`

### views/dashboard_content.py (130) — القلب
**سياق السمة `_build_theme_ctx`** (ثوابت حرفية): ألوان الأقسام `#2DD4BF/#0F766E/#FBBF24/#B7791F/#34D399/#047857`، نقاط التوقف **920/560/1280/1540**، معاملات الظل `0.035/0.025/0.018`، مسافات `section_spacing=18, card_spacing=14` و`hero_padding/panel_padding` عبر `adaptive_spacing`.

**البناء الرئيسي `_build_dashboard_loaded_view`** — 50 دالة داخلية، أهم عقد:
- `_build_dashboard_stat_strip(ctx)`: قاموس `last_update_value/last_sync_dt` → 10 بطاقات بالمفاتيح: `dashboard_data_ready, accounting_total_sale, dashboard_card_total, dashboard_cards_last_30_days, dashboard_cards_sold, dashboard_usermanager_cards, dashboard_cards_remaining, dashboard_hotspot_cards, dashboard_active_users, dashboard_router_status, dashboard_last_update, dashboard_data_status` — أيقونات `INVENTORY_2_OUTLINED/INVENTORY` وألوان `#67E8F9/#0E7490`؛ القيم من `snapshot.get('total_sale'|'sold_cards'|'remaining_cards'|...)`
- `_build_mobile_wallet_card`: `router_info_select_router, refresh, router_neighbors_title, router_version, dashboard_uptime, router_temperature, dashboard_temperature_cooling_warning, router_cpu, dashboard_active_users, dashboard_memory, cloud_short, appbar_internet_connected` — درجات `#A7F3D0/#FCA5A5`
- `_build_neighbor_panel` + `_build_neighbor_pagination_footer` + `_neighbor_column_keys/_neighbor_column_label`: أعمدة الجدول **نصوص ثنائية مضمّنة 12 عموداً** (Interface/الواجهة … Discovered by/اكتُشف بواسطة)؛ ترقيم بنمط جداول الكروت `pagination_first/previous/next/last + batch_show/batch_total`؛ أفعال NetWatch مع `router.settings.manage`
- `_build_mobile_detail_header`: زر «رجوع» بارتفاع 44 + `_build_mobile_detail_loading_panel` (loading_data، ارتفاع 190)
- **السحب للتحديث `_on_mobile_dashboard_scroll`**: تتبع `event_type/value/pixels/min_scroll_extent/distance/overscroll`؛ الرسائل الثلاث المضمّنة بالترتيب: «اسحب للأسفل لتحديث» → «اسحب أكثر لتحديث» → «جارٍ التحديث ...»؛ **مسافة الزناد 2.0**؛ `_trigger_mobile_pull_refresh` يستدعي `invalidate_dashboard_interface_card_data + start_load_dashboard_snapshot + start_load_accounting_snapshot + start_refresh_selected_router_overview` مع مهلة 1.15
- `_deferred_overview_refresh`: تأجيل 0.35s مع حراسة `nav_index/selected_router_id`
- تفاصيل الجوال `_open_dashboard_detail/_close_dashboard_detail`: مفاتيح التفاصيل `grocery_sale, distributor_sale, grocery_ledger, neighbors, purchase_copy, purchase, cloud, winbox(hub/monitoring), ip_bindings` مع ترميز انتقالات `_dashboard_detail_transition_token/_dashboard_detail_loading/_dashboard_detail_closing`
- محاور الميكروتك: `_open_mikrotik_monitoring` (بحراسة `router.settings.manage` + `err_select_router_first`)، `_set_winbox_interface_page` (صفحات 49/50!)، `_run_winbox_interface_action` → `start_dashboard_winbox_interface_action`

**الأقسام** (sections/base+hero+services+activity+announcement):
- `DashboardThemeCtx` — dataclass الحقول 24 حرفاً
- `build_dashboard_hero`: 1280/1540 breakpoints، ألوان التدرج عبر `_preserve_text_color`
- `build_service_panels`: 6 بطاقات بالنصوص المضمّنة (موزعين الكروت/دفتر البقالات/النسخ الاحتياطية→`settings_tab_backups, dashboard_backups_settings, settings_backups_subtitle`/معلومات الراوتر/الأنشطة الحديثة/الإرشاد والمساعدة/شراء نسخة) + بطاقة إدارة الميكروتك `MikroTik management/إدارة المايكروتك` (`_quick_action_control`)
- `build_recent_activity_panel`: `dashboard_recent_activity, dashboard_batch_cards, dashboard_card_total, dashboard_no_recent_batches, refresh` + `_recent_batch_item` (نمط `name • prefix count created_at` مع `dashboard_batch_prefix`)
- **بنر الإعلانات** `build_dashboard_announcement_banner`: قياس عرض النص بخط Cairo نفسه (`_measure_ticker_text_width` — PIL/RAQM، rtl/ltr)، حلقة ticker 60fps، مدد المكتبي 16000–70000ms والجوال 7000–90000ms، حواف 1.0/0.52/2.0، ألوان `#FBBF24/#B7791F`، نص الرابط الاحتياطي «سيُفعّل الرابط بعد ربط السيرفر»، أيقونة `CAMPAIGN_OUTLINED`
- عقد `DashboardAnnouncement` (client contract): `text_ar/text_en/url/button_text_ar('عرض')/button_text_en('View')/enabled/preview` + مرادفات الخادم `message_*/title_*/action_*/link` + `_safe_web_url` يقبل https فقط

## 4) المزامنة — عقد الدوال المثبتة

### controller/pages/owner_ledger_sync.py (63 دالة!) — محرك المزامنة
- **الزناد التلقائي** `_schedule_owner_ledger_sync(trigger)`: دمج الأحداث على حلقة Flet بلا مؤقت؛ حراسة `_owner_ledger_sync_active, _owner_distributor_delete_busy, session_token`
- **زنادات** `_owner_ledger_connectivity_changed`(reconnect) / `_on_foreground`(foreground) / `_entitlement_refreshed`(entitlement) / `_owner_accounting_heartbeat_completed` (تجديد التصريح بعد نبضة ناجحة → `refresh_accounting_storage_entitlement`)
- **`_owner_ledger_automatic_context`**: screen=main + app_edition=owner + `_client_api_session` + `_accounting_storage_identity` + `_require_grocery_paid_access` + `accounting_storage_state=activated`
- **`owner_ledger_sync_status`** (القاموس للعرض): `mode: cloud|local|unavailable, can_sync, local_mode, pending, conflicts, sync_error, session, recovery_status, last_synced_at` + دمج `_merge_owner_distributor_sync_status` (`portal_can_sync && !local_mode`, يحفظ `portal_pending/portal_conflicts/custody_pending`)
- **`_owner_distributor_pending_sync_status`**: قراءة طابورين بلا شبكة — outbox + عهدة مخزون؛ عدّ pending/conflicts عبر `operation_id` مع `custody.add`
- **`sync_owner_ledgers`**: `unavailable` عند قطع مؤكد؛ ثم `refresh_accounting_storage_entitlement` + `_enforce_accounting_cloud_visibility` + نقل الطوابير + `_defer_owner_ledger_view_update`/`flush_owner_ledger_view_update` مع `_active_view_generation` (0/3/1)
- **فئة الفشل** `_sync_failure_category`: `code/error_code/session/portal_cloud_storage_` → `access/review/retryable/unavailable/failed` (شرح محدود بلا الاحتفاظ بحمولة الاستثناء)
- مراجعة الربط: `preview_owner_ledger_reconciliation_async` («تقرأ دليلاً جديداً وتُرجع عدّادات؛ لا ترسل ولا تغير دفتراً») ثم `confirm_owner_ledger_reconciliation_async(review_token)` (تطبيق انتقال واحد معتمد) — مع حراسة `_owner_ledger_reconciliation_scope_changed` و`capture_active_view_guard`

### controller/pages/owner_distributor_sync.py (4)
- **`sync_owner_accounting`**: «إرسال الطوابير التي عدّها ترويسة المزامنة — إجراء صريح من المستخدم؛ نوايا إضافة كروت المخزون تبقى يدوية ولا تستنزفها الأحداث التلقائية» — حراسة `_owner_distributor_sync_busy/_owner_ledger_sync_busy/_portal_busy/_portal_sync_busy` ثم `portal_pending/shared:/pending/conflicts`

### views/ledger_sync_status.py (46) — اللافتة المشتركة
- `_SyncStatusBanner` (did_mount/will_unmount/is_current) + `preserve_ledger_sync_details` (حمل `_sync_details` فقط) + `_guarded_sync_action`
- **نص زر المزامنة المضمّن**: `_tr(ctrl, 'مزامنة الآن', 'Synchronize now')` (offset 4544) — ليس مفتاح كتالوج
- **عناوين الحالة المضمّنة**: «محفوظ على هذا الجهاز»، «لم تكتمل المزامنة»، «تحتاج الحسابات إلى استكمال الاستعادة»، «تعمل محليًا دون تسجيل الدخول»، «أنت تعمل دون اتصال»، «تمت مزامنة هذا الجهاز»، «الحسابات جاهزة للمزامنة»، «تعذر قراءة حالة المزامنة» + 5 رسائل sync_error (login/entitlement/confirm/unavailable/عام) + عدّادات «N حركة تحتاج مراجعة»/«N حركة بانتظار الإرسال»
- **`_owner_conflict_message`**: 8 رسائل تعارض حسب `conflict_kind`: `bootstrap_requires_empty_stream / linked_distributor_readonly / assigned_shop_readonly / custody_closed / (تسوية العهدة) / distributor_balance_insufficient / (اختلاف الحساب) / (اختلاف الحركة) / (عدم مطابقة السجل)`
- **`_show_owner_reconciliation_review`**: حوار المراجعة بإحصاء `handed_over_distributors / independent_distributors / independent_groceries / original_operations / replacement_records` + تدفق preview→apply («جارٍ تهيئة سجل الإرسال…» → «تمت تهيئة سجل الإرسال. …») + عرض 480 وعرض النص 220
- **`_queue_dialog`**: «حالة إرسال الحركات» بترقيم «من X من Y» (50/صف، ارتفاعان 200/520، عرض 500) + إلغاء حركة غير معتمدة (`ledger-conflict-cancel-*`)
- **`_item_label`**: أنواع الحركات السبعة المضمّنة (حركة حساب بقالة … حركة حساب)

### views/movement_sync_indicator.py (6)
- **`received_movement_sync_state(ctrl,row,collection)`**: أولوية القراءة المثبتة: `_pending_local` أو tag=`tag_pending_local` → PENDING_LOCAL؛ ثم `status: failed|pending`؛ ثم `_portal_snapshot.role`؛ ثم `_sync.local_mode` → LOCAL؛ ثم synced؛ وإلا unknown — «Read shared-book receipt evidence separately from approval/posting state»
- **`build_movement_sync_indicator`**: رمز أسهم واحد لكل الحالات + 18 فونت + ألوان `SYNC_PENDING_DARK #A16207 / SYNC_PENDING_LIGHT #FBBF24`
- **`read_owner_movement_sync_states`**: «قراءة صفحة ظاهرة واحدة دفعةً واحدة، لا استعلام لكل بطاقة» عبر `owner_movement_sync_states`

### dialogs/local_router_sync.py (14)
- **`__init__`**: عرض الحوار 460، زر المتابعة 48، خطوط 14/12/13/15؛ النص الابتدائي `t('preparing')` (fallback يعرض اسم المفتاح)
- **`update_stage(stage)`**: إن كان stage قيمة خرائط جاهزة يستخدمه، وإلا `_STAGE_KEYS.get(stage,'preparing')` ثم `t(key)`؛ العدّاد `local_router_sync_counter.format(done,total)` = «{done}/{total}» + progress
- **`finish_success`** (`local_router_sync_success` + hint) / **`finish_deferred(reason)`**: الأسباب محصورة `conflict/storage/busy/account` فقط — «رسائل الاستثناءات لا تُعرض أبداً»؛ حالة account تعرض `account_required/account_title/account_hint`
- **`_continue`**: يستدعي استدعاء المالك **مرة واحدة** (متزامن أو غير متزامن)

### um_sync_policy.py (6)
- `UmSyncPolicy` (route: `api_users|direct_snapshot|cloud_snapshot`) + `api_users_only/cloud_snapshot/can_sync_accounting/core_options` + `resolve_um_sync_policy` — «اختيار النقل دون فرض خيارات تخزين أو واجهة على المستدعي»

## 5) الصيانة — عقد الدوال المثبتة

### views/usermanager_system.py (81) — شاشة الصيانة الفعلية
- **الحالة `_expired_maintenance_state`**: `_um_expired_maintenance_state.setdefault` بحقول: `busy_step='', status=t('expired_maintenance_ready'), progress=0.0, done_steps, failed_steps, delete_with_sales, last_result, busy_token, requires_hotspot_disable, delayed_unlock_step, count_revision`
- **`_build_mobile_maintenance_view`** (17 دالة داخلية) — الخطوات بألوانها الحرفية:
  - `financial_migration` ACCOUNT_BALANCE_WALLET `#C4B5FD/#6D28D9` | `backup_database` BACKUP `#38BDF8/#0369A1` | `delete_expired` DELETE_SWEEP `#F87171/#B91C1C` | `db_rebuild` `#93C5FD` — وألوان الحالات: جارٍ `#FBBF24/#A16207`، فشل RED_300/RED_700، تم `#5EEAD4/#0F766E`
- **`_step_card(index, step_key, icon_name, title, desc, color)`**: أيقونة في حاوية 42 بشفافية 0.22، عنوان 13، وصف 11، زر `expired_maintenance_run_step` بارتفاع 34 مع `PLAY_ARROW`؛ حالات النص `expired_maintenance_running({step})/failed/done/pending`؛ تعطيل كل الأزرار أثناء `busy_step`
- **تدفق `_run_step_impl(step_key)`**: `busy_blocked → expired_maintenance_no_router → (get_router → expired_maintenance_router_missing) → (delete_expired: عدّ المنتهي → err_no_expired_cards، وميزة الأعمال financial_migration عند وجود مبيعات) → expired_maintenance_connection_check (test_connection_ui) → progress=0.02..0.96 مع expired_maintenance_running({step}) → مراحل __mkcards_stage:expired_* → delete_expired_cards_progress → delete_expired_cards_report{deleted,missing,failed} → expired_maintenance_last_done({step})` — مهلتي `300.0` و`8.0`
- **`_confirm_maintenance_step`**: حوار `expired_maintenance_confirm_step_title/prompt({step})/action` بعرض 540 وزر 34 (PLAY_ARROW/HELP_OUTLINE)
- **`_confirm_skip_backup_step(check)`**: عند تخزين منخفض (`free_bytes/required_bytes/db_size_bytes`) يعرض `expired_backup_storage_low_title/message` مع `expired_backup_cancel/expired_backup_skip_step` بعرض 520
- **`_recover_from_maintenance_error`**: `failed_steps.add(step)` + `expired_maintenance_last_failed({step})` + شبكة أمان الهوتسبوت (تأخير 8.0) + `_sanitize_user_notification_text` قبل العرض + `show_snack`
- **`_expired_maintenance_storage_notice`**: إشعار تخزين موثوق فقط للفشل المصنف (`expired_um_rebuild_storage_low/expired_um_database_storage_unverified/expired_um_storage_exhausted`) بتنسيق `_format_size(free_bytes/required_bytes/db_size_bytes)`
- **`_expired_maintenance_error_context`**: سياق تشخيص مسموح قائمةً (`step=/mode=/stage=/um=`) بحجم 48/255 — لا مضيف راوتر ولا اعتماديات ولا نص استثناء
- `_load_expired_count`: عدّاد `count_current_um_expired_users` مع `expired_maintenance_count_failed`

### dialogs/selected_um_repairs.py (6)
- **`ensure_selected_um_router_connection`**: حوار الاتصال القياسي ثم المتابعة عند النجاح فقط (`selected_um_repair_get_router`, `err_router_not_found`)
- **`confirm_selected_um_repair`**: تأكيد صريح قبل تعديل الكروت المحددة — `um_router_cards_repair_confirm_title` + `um_router_cards_repair_confirm_action` (FACT_CHECK_OUTLINED، عرض 520، زر 48، RTL-aware)

### infra/mikrotik/hotspot_maintenance.py (23) — بوابة الأمان الخلفية
- **`build_hotspot_disable_plan(session)`**: خطة تعطيل بأمر حرفي `/ip hotspot disable numbers=`؛ يصنف الاتصال عبر أقران API المرصودين (`/user/active` + `via/address`) ويحل شبكات الراوتر (`actual-interface/network`) وواجهات LAN من `/interface/list` + `include/exclude` (كشف الدوريات «Cyclic LAN interface lists») و`/interface/bridge/port`؛ أخطاء preflight معلّمة (`No Hotspot servers configured / Duplicate Hotspot internal ID / Unknown management Hotspot server / Cannot classify the API connection …`)
- **`HotspotDisablePlan`**: `initial_states` (tuple) + `protected_ids` (frozenset) + `target_ids` + `is_confirmed(rows)` (تحقق بعد التنفيذ) + `source()`
- **`HotspotMaintenancePreflightError`**: «لم تُجرَ أي كتابة على الهوتسبوت لأن أدلة الاتصال غير آمنة»

## 6) التنفيذ في Kotlin — خريطة الدالة → الملف

| الأصل (Python) | التنفيذ (Kotlin) |
|---|---|
| `build_main_root/build_main_content/build_dashboard_view` | `ui/dashboard/DashboardScreen.kt :: DashboardScreen` (Overlay التحميل + التفاصيل الجوال) |
| `build_dashboard_snapshot` + دوال المساعدة | `ui/dashboard/DashboardModels.kt :: DashboardSnapshot/RouterPanelState + dashboardTemperatureRequiresCooling(40.0) + dashboardTemperatureNumber([-+]?\d+(?:[.,]\d+)?) + compactDashboardByteValue/formatDashboardMemoryValue` |
| `_build_dashboard_stat_strip/_stat_card` | `DashboardScreen.kt :: StatStrip/StatCard` (10 بطاقات + ألوان #67E8F9/#0E7490) |
| `build_router_info_panel` (17 مفتاحاً) | `DashboardScreen.kt :: RouterInfoPanel/InfoItem` |
| `_build_neighbor_panel/_build_neighbor_pagination_footer` | `DashboardScreen.kt :: NeighborsPanel/NeighborRowItem` (ترقيم pagination_* + صفحة 20) |
| `build_service_panels` | `DashboardScreen.kt :: ServiceCards` (نصوص مضمّنة حرفياً) |
| `build_recent_activity_panel` | `DashboardScreen.kt :: RecentActivityPanel` |
| `build_dashboard_announcement_banner` | `DashboardScreen.kt :: AnnouncementBanner` (#FBBF24/#B7791F + نص الرابط الاحتياطي) |
| `_build_support_help_panel/_build_about_app_panel` | `DashboardScreen.kt :: SupportHelpPanel/AboutAppPanel` (النصوص المضمّنة) |
| `_open_dashboard_detail/_build_mobile_detail_header` | `DashboardScreen.kt :: MobileDetailPage` (زر رجوع 44 + التفاصيل) |
| `_tr/_SyncStatusBanner/build_ledger_sync_status` | `ui/sync/LedgerSyncStatus.kt :: LedgerSyncStatusBanner` (زر «مزامنة الآن/Synchronize now» مضمّن + العناوين المضمّنة السبعة + رسائل الخطأ الخمس) |
| `received_movement_sync_state/build_movement_sync_indicator` | `LedgerSyncStatus.kt :: receivedMovementSyncState/MovementSyncIndicator` (أولوية القراءة + #A16207) |
| `_show_owner_reconciliation_review` | `LedgerSyncStatus.kt :: LedgerReconciliationReviewDialog` (الإحصاءات الخمسة + تدفق apply) |
| `_confirm_conflict_dismissal/_queue_dialog` | `LedgerSyncStatus.kt :: LedgerConflictDismissalDialog/LedgerQueueDialog` (50/صف) |
| `_STAGE_KEYS/_REASON_KEYS/update_stage/finish_*/LocalRouterSyncDialog` | `ui/sync/LocalRouterSyncDialog.kt :: LocalRouterSyncStage/Reason/UiState/Dialog` (عرض 460/زر 48/{done}/{total}/fallback «preparing») |
| `owner_ledger_sync_status/_merge_owner_distributor_sync_status` | `LedgerSyncStatus.kt :: LedgerSyncMode/LedgerSyncStatus` (حقول القاموس كاملة) |
| `_expired_maintenance_state/_build_mobile_maintenance_view/_step_card` | `ui/maintenance/ExpiredMaintenanceScreen.kt :: ExpiredMaintenanceState/MaintenanceStep(ألوان وأيقونات حرفية)/ExpiredMaintenanceScreen/StepCard` |
| `_run_step_impl/_confirm_maintenance_step/_confirm_skip_backup_step/_recover_from_maintenance_error` | `ExpiredMaintenanceScreen.kt` (تأكيد الخطوة 540/34 + تخطي النسخة 520 + حوار الاسترداد) |
| `confirm_selected_um_repair/ensure_selected_um_router_connection` | `ExpiredMaintenanceScreen.kt :: SelectedUmRepairConfirmDialog` (520/48) |

## 7) إثبات البناء النهائي

- `compileDebugKotlin` → **BUILD SUCCESSFUL** (0 أخطاء بعد إصلاح 7 مواضع، منها أخطاء موروثة كانت تمنع البناء أصلاً: `reverseScrolling→reverseDirection`، `BorderStroke` المؤهل، استيرادا `Icon`، استدعاءان داخليان باسم خاطئ، فرع null في `when`)
- `assembleDebug` → **BUILD SUCCESSFUL** — `app-debug.apk` (16MB)
- `Strings.kt` = **1690 ثابتاً** (متزامن بين `kotlin_app` و`ABOTALAL`) بترميز `\n` للقيم متعددة الأسطر

**الخلاصة:** كل دالة في الشاشات الثلاث موثقة بعقد البايت كود، وكل نص يمر عبر `t()` مثبت بمفتاحه، وكل نص مضمّن منقول حرفياً، وكل ثابت رقمي (عتبات/مهل/أحجام) منقول كما هو — التطابق مع MKCards محقق على مستوى الدوال لا النصوص فقط.
