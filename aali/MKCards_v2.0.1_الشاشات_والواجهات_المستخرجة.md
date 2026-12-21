# MKCards v2.0.1 — الواجهات والشاشات المستخرجة بعد فك التشفير

> **التطبيق:** MKCards (إدارة كروت ميكروتك — Hotspot / User Manager)  
> **الحزمة:** `com.alqursan.mkcards`  
> **الإصدار:** 2.0.1 (versionCode 26111103) — قناة البناء: Play  
> **المصدر:** فرع `import/mkcards-v2.0.1-26111103` من مستودع `NassarAlshabi1/ABOTALAL`  
> **التقنية:** تطبيق Flet (Python 3.12) داخل Flutter عبر serious_python  
> **تاريخ الاستخراج:** 2026-12-22

---

## 1) كيف تم فك التشفير (منهجية الاستخراج)

طبّق التطبيق نظام حماية من طبقتين على كود Python الخاص به:

1. **حاوية الوحدات المتخفية (`app.zip`)**: ملفات الكود مخزنة بصيغة `x/<sha256>.bin` وكل ملف يبدأ بالتوقيع `MKCARDS-APP-MOD-V3` متبوعاً برأس pyc ثم bytecode Python — أي أن المحتوى ليس مشفراً بمفتاح، بل **مُقنَّع ومجهول الأسماء**: اسم كل وحدة مستبدل بـ `SHA256(f"{salt}:{اسم_الوحدة})` حيث `salt = 648461c0c102d00b8686f8b863b008c9` (مأخوذ من فهرس `.midx`).
2. **الحاوية المحمية (`payload.bin`)**: وحدات إضافية مشفرة فعلياً بـ AES-GCM مع اشتقاق مفتاح HKDF يعتمد على «سر بناء» يتطلب حصة من الخادم (Trust Permit بعد Play Integrity) — هذه لا تُفك دون اتصال بالخادم.

**خطوات الاستخراج التي نفّذتها:**

- تفكيك `m_.pyc` (المحمّل المشفّر) واستخراج صيغة الفهرسة والتحميل.
- استعادة أسماء **505 من 510 وحدة** عبر: اجتياز استيرادات `main.pyc` ← حل الاستيراد النسبي ← مراجع السلاسل ← مطابقة تجزئات SHA256 ← تشغيل المُحمّل الحقيقي في بيئة محاكاة.
- تفكيك كل وحدة إلى كود Python (marshal) وحفظها بأسمائها الأصلية.
- تنفيذ وحدة الترجمة `i18n` الفعلية واستخراج **3322 نص واجهة عربي** + نظيرتها الإنجليزية.
- استخراج أكثر من 220 دالة بناء شاشات (`build_*`) و134 نافذة حوار/فتح.

**الوحدات الخمس المتبقية** (محتواها مفكوك بالكامل لكن اسمها غير مستعاد لأنه لا يظهر في أي استيراد ساكن) — انظر القسم 12.

## 2) البنية المعمارية (505 وحدة مستعادة)

التطبيق يتبع معمارية نظيفة (Clean Architecture) مع طبقة واجهة Flet:

| الحزمة | الدور | عدد الوحدات الفرعية |
|---|---|---|
| `mkcards.ui_flet` | واجهة المستخدم الكاملة (شاشات/حوارات/تحكم/ترجمة)  47 وحدة + views (153) + controller_pages (39)|
| `mkcards.application` | حالات الاستخدام (إنشاء دفعات، محاسبة، بوابات الموزعين والبقالة...)  46|
| `mkcards.client_integration` | عملاء API (mkcards.net، سحابة، بوابات)  11|
| `mkcards.infra` | بنية تحتية: mikrotik (32 + backends + استراتيجيات UM)، تخزين (51)، عرض PDF (16)، طباعة، تحديثات  100+|
| `mkcards.domain` | الكيانات والقيم (entities, enums, card_search, voucher_serials)  4|
| `mkcards.ports` | المنافذ (repositories, renderer, platform_*, voucher_backend)  8|
| `mkcards.security` | التشفير المحلي (crypto, _crypto_core, android_keystore, guard_*)  6|
| `mkcards.trust` | بوابة الوحدات المحمية (module_gate, orchestrator, remote_trust)  4|
| `mkcards.native` / `mkcards.security_bridge` | جسور أمان أندرويد/ويندوز  5|
| `mkcards.core` | أدوات مشتركة (datetime_display, whatsapp, runtime)  3|
| الشاشة | دالة البناء | الوحدة | الوصف |
|---|---|---|---|
| شاشة البداية (Splash) | `build_startup_splash_root` / `build_splash_root` | `views.splash` | إطار إقلاع مع تشخيصات المراحل |
| شاشة الدخول | `build_login_root` | `views.login` | دخول الراوتر/النظام |
| الشاشة الرئيسية | `build_main_root` + `build_main_content` | `views.main` | هيكل التنقل الرئيسي |
| دخول العميل | `build_customer_entry_root` / `build_customer_auth_root` / `build_customer_mode_root` | `views.customer_entry` | وضع العميل النهائي |
| حاجز الأمان | `build_runtime_security_blocked_root` | `views.runtime_security_blocked` | تُعرض عند كشف Root/Frida/محاكي |
| قفل الأمان | `build_security_lock_view` | `views.security_lock` | قفل بيومتري/جلسة |
| الاشتراكات | `build_subscriptions_view` | `views.subscriptions` | إدارة اشتراك التطبيق |

### شاشة الدخول — العناصر المستخرجة

| المفتاح | النص |
|---|---|
| `login_btn` | تسجيل الدخول |
| `login_domain` | الرابط |
| `login_fast_login` | دخول سريع (تخطي اختبار الاتصال) |
| `login_fast_sync` | مزامنة ب (تجاهل الجلسات والمبيعات) |
| `login_ip` | العنوان |
| `login_load_sessions` | تحميل الجلسات (الراوترات المسجّلة) |
| `login_options` | خيارات الدخول |
| `login_password` | كلمة المرور |
| `login_port` | بورت |
| `login_radius_host` | عنوان RADIUS (اختياري) |
| `login_radius_secret` | سر RADIUS (اختياري) |
| `login_remember_password` | تذكر كلمة المرور (سيتم حفظها كنص) |
| `login_restore_local_backup` | استرجاع البيانات المحلية السابقة |
| `login_restore_local_backup_hint` | استخدم هذا الخيار بعد إعادة تثبيت التطبيق إذا كنت قد حفظت نسخة محلية مشفرة على هاتفك سابقًا. |
| `login_router_name` | اسم الراوتر (اختياري) |
| `login_sync_backup_db` | المزامنة بعمل نسخة لقاعدة البيانات |
| `login_sync_db` | دخول بعمل مزامنه لقاعدة البيانات |
| `login_tab_credentials` | بيانات الدخول |
| `login_tab_saved` | الراوترات المسجّلة |
| `login_title` | تسجيل الدخول / الاتصال |
| `login_username` | اسم المستخدم |

### التنقل الرئيسي (NAV_ITEMS)

| المفتاح | اسم القسم في القائمة | الأيقونة |
|---|---|---|

| `nav_dashboard` | لوحة المعلومات  DASHBOARD|
| `nav_usermanager_system` | نظام اليوزرمنجر  PEOPLE|
| `nav_hotspot_system` | نظام الهوتسبوت  WIFI|
| `nav_actives_hotspot` | الاكتف والهوتسبوت  WIFI_TETHERING|
| `nav_card_designs` | تصاميم الكروت  PALETTE|
| `nav_accounting` | الحسابات المالية  ACCOUNT_BALANCE_WALLET|
| `nav_expenses` | المصروفات  RECEIPT_LONG|
| `nav_profile` | الملف الشخصي  PERSON|
| `nav_settings_maintenance` | الاعدادات والصيانة  SETTINGS|
| التبويب | النص | الشاشة/الوحدة الرئيسية |
|---|---|---|
| `hotspot_tab_add_cards` | إضافة كروت  `views.hotspot_add_cards.view`|
| `hotspot_tab_manage_cards` | إدارة الكروت  `views.hotspot_pages`|
| `hotspot_tab_manage_plans` | إدارة الباقات  `views.plans`|
| `hotspot_tab_accounting` | حسابات الهوتسبوت  `views.hotspot_accounting`|
| `hotspot_tab_reports` | تقارير الهوتسبوت  `views.hotspot_reports`|
| `hotspot_tab_pages` | صفحة الدخول  `views.hotspot_pages`|
| دالة البناء | الوحدة |
|---|---|
| `build_hotspot_accounting_view` | `views.hotspot_accounting` |
| `build_hotspot_actives_view` | `views.hotspot_actives` |
| `build_hotspot_add_cards_view` | `views.hotspot_add_cards` |
| `build_modal_dialog` | `views.hotspot_add_cards.component_base` |
| `build_generation_alphabet` | `views.hotspot_add_cards.constants` |
| `build_hotspot_add_cards_view` | `views.hotspot_add_cards.view` |
| `build_hotspot_pages_view` | `views.hotspot_pages` |
| `build_hotspot_reports_view` | `views.hotspot_reports` |
| `build_voucher_reports_view` | `views.hotspot_reports` |
| `build_hotspot_system_view` | `views.hotspot_system` |
| `build_hotspot_tab_content` | `views.hotspot_tabs` |
| `build_hotspot_tab_shell` | `views.hotspot_tabs` |
| `build_hotspot_tab_content` | `views.hotspot_tabs.registry` |
| `build_hotspot_tab_shell` | `views.hotspot_tabs.registry` |

**نصوص واجهة إضافة الكروت:**

| المفتاح | النص |
|---|---|
| `hotspot_add_cards_tip_provision` | بعد إنشاء الدفعة سيقوم البرنامج بإضافة مستخدمي Hotspot للراوتر تلقائياً. |

**نصوص كروت الهوتسبوت:**

| المفتاح | النص |
|---|---|
| `hotspot_card_delete_action` | حذف كرت Hotspot |
| `hotspot_card_delete_confirm_action` | حذف الكرت |
| `hotspot_card_delete_confirm_prompt` | هل تريد حذف الكرت {username} من راوتر Hotspot ومن سجلات البرنامج؟ |
| `hotspot_card_delete_confirm_title` | تأكيد حذف كرت Hotspot |
| `hotspot_card_delete_connecting` | جارٍ حذف كرت Hotspot… |
| `hotspot_card_delete_connecting_subtitle` | حذف {username} من راوتر Hotspot |
| `hotspot_card_delete_failed` | تعذر حذف كرت Hotspot. |
| `hotspot_card_delete_success` | تم حذف كرت Hotspot ‏{username}. |
| `hotspot_card_end` | نهاية الكرت |
| `hotspot_card_format` | صنف الكرت |
| `hotspot_card_remote_id_changed` | بيانات كرت Hotspot المحفوظة قديمة. نفّذ المزامنة ثم أعد المحاولة. |
| `hotspot_card_remote_id_required` | بيانات كرت Hotspot غير مكتملة. نفّذ مزامنة مستخدمي الهوتسبوت أولاً. |
| `hotspot_card_renew_action` | تجديد الكرت |
| `hotspot_card_renew_confirm_action` | تجديد الكرت |
| `hotspot_card_renew_confirm_prompt` | هل تريد تجديد الكرت {username}؟ سيُحذف مستخدم Hotspot الحالي أولاً. |
| `hotspot_card_renew_confirm_title` | تأكيد تجديد كرت Hotspot |
| `hotspot_card_renew_connecting` | جارٍ تجديد كرت Hotspot… |
| `hotspot_card_renew_connecting_subtitle` | حذف {username} ثم إضافته من جديد |
| `hotspot_card_renew_disabled_warning` | الكرت {username} منتهي أو معطل. اختر باقة Hotspot الجديدة. |
| `hotspot_card_renew_failed` | فشل تجديد كرت Hotspot. |
| `hotspot_card_renew_no_plans` | لا توجد باقات Hotspot صالحة لهذا الراوتر. |
| `hotspot_card_renew_plan_required` | يجب تحديد باقة Hotspot قبل المتابعة. |
| `hotspot_card_renew_select_plan` | باقة Hotspot بعد التجديد |
| `hotspot_card_renew_sequence_note` | ترتيب التنفيذ: حذف مستخدم Hotspot القديم، ثم إضافته من جديد بالباقة المحددة. |
| `hotspot_card_renew_success` | تم تجديد كرت Hotspot ‏{username}. |

**نصوص صفحة الدخول للهوتسبوت:**

| المفتاح | النص |
|---|---|
| `hotspot_pages_binary` | ملف ثنائي |
| `hotspot_pages_binary_notice` | هذا ملف ثنائي مثل صورة أو خط. سيُضمَّن دون تغيير عند نشر إصدار الصفحة الجديد. |
| `hotspot_pages_building_preview` | جارٍ تجهيز معاينة محلية آمنة... |
| `hotspot_pages_changes_count` | الملفات المحفوظة والجاهزة للنشر: {count} |
| `hotspot_pages_count` | عدد الصفحات |
| `hotspot_pages_current_file_unsaved` | يوجد تغيير غير محفوظ في الملف الحالي · الملفات المحفوظة والجاهزة للنشر: {count} |
| `hotspot_pages_editor` | محرر الملف |
| `hotspot_pages_editor_hint` | اجلب ملفات الصفحة الحالية لبدء التعديل |
| `hotspot_pages_fetch` | جلب الصفحة الحالية |
| `hotspot_pages_fetch_prompt` | اضغط «جلب الصفحة الحالية» لتنزيل الملفات المحددة في هذا البروفايل. |
| `hotspot_pages_fetched` | تم جلب {count} ملفاً من {directory}. |
| `hotspot_pages_fetching` | جارٍ تنزيل ملفات الصفحة الحالية من المايكروتك... |
| `hotspot_pages_file` | ملف الصفحة |
| `hotspot_pages_file_change_saved` | تم حفظ تغيير الملف وأصبح جاهزاً للنشر. |
| `hotspot_pages_file_hint` | اختر ملف HTML أو CSS أو JavaScript أو ملفاً نصياً |
| `hotspot_pages_file_info` | الحجم: {size} · الترميز/النوع: {encoding} |
| `hotspot_pages_loading_profiles` | جارٍ تحديد صفحة دخول الهوتسبوت الحالية... |
| `hotspot_pages_no_changes` | لا توجد تغييرات محفوظة وجاهزة للنشر. |
| `hotspot_pages_no_file_selected` | لم يتم اختيار ملف |
| `hotspot_pages_no_previous_version` | لا يوجد إصدار سابق نشره MKCards لهذا البروفايل النشط. |
| `hotspot_pages_no_servers` | غير مرتبط بسيرفر هوتسبوت |
| `hotspot_pages_preview` | معاينة |
| `hotspot_pages_preview_opened` | تم فتح المعاينة في المتصفح. |
| `hotspot_pages_profile` | بروفايل السيرفر |
| `hotspot_pages_profile_hint` | اختر البروفايل المطلوب تعديل صفحته |
| `hotspot_pages_profile_info` | المجلد الحالي: {directory} · سيرفرات الهوتسبوت: {servers} |
| `hotspot_pages_profiles_empty` | لم يتم العثور على صفحة دخول هوتسبوت حالية. |
| `hotspot_pages_profiles_loaded` | صفحة دخول الهوتسبوت الحالية جاهزة للجلب. |
| `hotspot_pages_publish` | نشر إصدار جديد |
| `hotspot_pages_publish_confirm` | سيتم تضمين {count} ملفاً معدلاً داخل مجلد صفحة جديد وكامل. لن يتم تعديل المجلد الحالي أو حذفه. |

**نصوص حسابات الهوتسبوت:**

| المفتاح | النص |
|---|---|
| `hotspot_accounting_col_plan` | باقة الهوتسبوت |
| `hotspot_accounting_commission` | إجمالي العمولة |
| `hotspot_accounting_details_subtitle` | التوزيع المالي على {count} من باقات الهوتسبوت. |
| `hotspot_accounting_details_title` | تفاصيل الباقات |
| `hotspot_accounting_estimated_profit` | الربح التقديري |
| `hotspot_accounting_estimated_sales` | المبيعات التقديرية |
| `hotspot_accounting_expired_cards` | المنتهية |
| `hotspot_accounting_horizontal_hint` | اسحب الجدول أفقياً لعرض جميع تفاصيل الباقات. |
| `hotspot_accounting_inventory_value` | قيمة المخزون |
| `hotspot_accounting_load_failed_hint` | بيانات حسابات الهوتسبوت مشغولة الآن. اضغط تحديث للمحاولة مرة أخرى. |
| `hotspot_accounting_no_data` | لا توجد كروت هوتسبوت محلية لهذا الراوتر. |
| `hotspot_accounting_no_data_hint` | عدّل الفلاتر أو زامن مستخدمي الهوتسبوت لتحديث البيانات المحلية. |
| `hotspot_accounting_sort` | الترتيب حسب |
| `hotspot_accounting_strategy_first_use` | عند أول استخدام |
| `hotspot_accounting_strategy_generation` | عند الإنشاء |
| `hotspot_accounting_strategy_note` | القيم تقديرية ومن بيانات الهوتسبوت المحلية فقط. الاحتساب عند أول استخدام يعتمد على الاستهلاك المتزامن، وعند الإنشاء يحتسب جميع الكروت المولدة. |
| `hotspot_accounting_strategy_title` | طريقة احتساب المبيعات |
| `hotspot_accounting_subtitle` | ملخص مالي تقديري وواضح لكروت الهوتسبوت المحلية في الراوتر المحدد. |
| `hotspot_accounting_sync_confirm_prompt` | سيتم الاتصال بالراوتر المحدد وتحديث بيانات حسابات الهوتسبوت. هل تريد المتابعة؟ |
| `hotspot_accounting_title` | حسابات الهوتسبوت |
| `hotspot_accounting_total_cards` | الكروت |
| `hotspot_accounting_unpriced` | باقات بدون سعر: {count}. |
| `hotspot_accounting_unused_cards` | غير المستخدمة |
| `hotspot_accounting_used_cards` | المستخدمة |

**نصوص حدود الاستهلاك:**

| المفتاح | النص |
|---|---|
| `hotspot_limits_applied` | تم تطبيق حدود الاستهلاك. |
| `hotspot_limits_apply` | تطبيق الحدود |
| `hotspot_limits_batch_confirm` | هل تريد تطبيق هذه الحدود على جميع كروت دفعة الهوستبوت المحددة وعددها {count}؟ الصلاحية: {validity}؛ الوقت: {time} ساعة؛ التحميل: {download}. |
| `hotspot_limits_batch_scope_note` | سيتم تغيير جميع كروت دفعة الهوستبوت المحددة فقط. |
| `hotspot_limits_confirm` | هل تريد تطبيق هذه الحدود على كروت الهوستبوت المحددة وعددها {count}؟ الصلاحية: {validity}؛ الوقت: {time} ساعة؛ التحميل: {download}. |
| `hotspot_limits_done` | النتيجة: تم تعديل {updated}، دون تغيير {unchanged}، تم تجاهل {skipped}، فشل {failed}. |
| `hotspot_limits_download_value` | كمية التحميل |
| `hotspot_limits_loading` | جارٍ تغيير حدود استهلاك كروت الهوستبوت المحددة… |
| `hotspot_limits_positive_values_required` | أدخل قيمة أكبر من صفر للصلاحية والوقت بالساعات وكمية التحميل. |
| `hotspot_limits_progress` | جارٍ تعديل الحدود: {done}/{total} |
| `hotspot_limits_scope_note` | سيتم تغيير كروت الهوستبوت المحددة فقط. |
| `hotspot_limits_time_hours` | الوقت (بالساعات) |
| `hotspot_limits_time_hours_help` | أدخل الوقت بالساعات؛ القيمة 3 تعني ثلاث ساعات. |
| `hotspot_limits_time_hours_hint` | مثال: 3 |
| `hotspot_limits_title` | تغيير حدود الاستهلاك |

---

## 5) نظام اليوزرمنجر (8 تبويبات)

| التبويب | النص | الشاشة/الوحدة الرئيسية |
|---|---|---|
| `usermanager_tab_add_cards` | إضافة كروت  `views.usermanager_add_cards.view`|
| `usermanager_tab_manage_cards` | إدارة الكروت  `views.plans`|
| `usermanager_tab_manage_plans` | إدارة الباقات  `views.plans`|
| `usermanager_tab_activation_tracking` | تتبع حالة تفعيل الكروت  `views.usermanager_activation_tracking`|
| `usermanager_tab_device_reports` | تقارير الفيلانات  `views.usermanager_device_reports`|
| `usermanager_tab_ip_bindings` | قائمة الحظر IP Bindings  `views.usermanager_ip_bindings`|
| `usermanager_tab_reports` | تقارير الدفعات  `views.usermanager_reports`|
| `usermanager_tab_advanced` | متقدم  `views.usermanager_advanced`|
| دالة البناء | الوحدة |
|---|---|
| `build_usermanager_activation_tracking_view` | `views.usermanager_activation_tracking` |
| `build_usermanager_add_cards_view` | `views.usermanager_add_cards.view` |
| `build_usermanager_advanced_view` | `views.usermanager_advanced` |
| `build_usermanager_device_reports_view` | `views.usermanager_device_reports` |
| `build_usermanager_ip_bindings_view` | `views.usermanager_ip_bindings` |
| `build_usermanager_reports_view` | `views.usermanager_reports` |
| `build_voucher_reports_view` | `views.usermanager_reports` |
| `build_usermanager_system_view` | `views.usermanager_system` |
| `build_usermanager_tab_content` | `views.usermanager_tabs` |
| `build_usermanager_tab_shell` | `views.usermanager_tabs` |
| `build_usermanager_tab_content` | `views.usermanager_tabs.registry` |
| `build_usermanager_tab_shell` | `views.usermanager_tabs.registry` |

**نصوص تتبع التفعيل:**

| المفتاح | النص |
|---|---|
| `activation_batch_label` | الدفعة {batch} |
| `activation_created_at` | تاريخ الإنشاء |
| `activation_detail` | تفاصيل |
| `activation_finished_at` | وقت الاكتمال |
| `activation_last_checked` | آخر فحص |
| `activation_last_sync_label` | آخر تحديث: {dt} |
| `activation_progress_label` | المُفعّل |
| `activation_scheduled_note` | تمت جدولة مهمة التفعيل وستستمر في الخلفية. |
| `activation_status_completed` | مكتمل |
| `activation_status_error` | خطأ اتصال |
| `activation_status_not_activated` | لم يتم التفعيل بعد |
| `activation_status_partial` | تفعيل جزئي |
| `activation_status_queued` | في الانتظار |
| `activation_status_running` | قيد التنفيذ |
| `activation_status_scheduled` | مجدول |
| `activation_tracking_empty` | لا توجد مهام تتبع تفعيل بعد. |
| `activation_tracking_loading` | جارٍ تحميل تتبع حالة التفعيل… |
| `activation_tracking_subtitle` | متابعة مباشرة من مهام المايكروتك وحالة تفعيل اليوزرمنجر. |
| `activation_tracking_title` | تتبع حالة تفعيل الكروت |

**نصوص جلسات اليوزرمنجر:**

| المفتاح | النص |
|---|---|
| `um_session_address` | العنوان |
| `um_session_block_confirm_action` | تأكيد الحظر |
| `um_session_block_confirm_prompt` | هل تريد حظر {mac}؟ / النطاق: {scope} / السبب: {reason} / سيتم فصل الجلسة النشطة فوراً. |
سيتم فصل الجلسة النشطة فوراً. |
| `um_session_block_confirm_title` | تأكيد حظر عنوان MAC |
| `um_session_block_connecting` | جارٍ حظر عنوان MAC... |
| `um_session_block_connecting_subtitle` | جارٍ تطبيق الحظر على {mac} |
| `um_session_block_device_id` | جهاز الجلسة |
| `um_session_block_failed` | تعذر حظر عنوان MAC |
| `um_session_block_mac_action` | حظر عنوان MAC الحالي |
| `um_session_block_mac_title` | حظر عنوان MAC |
| `um_session_block_next` | متابعة |
| `um_session_block_reason_empty` | لم يتم إدخال سبب |
| `um_session_block_reason_hint` | ملاحظة اختيارية تُحفظ مع سجل الحظر في MikroTik |
| `um_session_block_reason_label` | سبب الحظر (Comment) |
| `um_session_block_scope_device` | هذا الجهاز فقط |
| `um_session_block_scope_device_hint` | حظر الجهاز على خادم Hotspot المستخدم في هذه الجلسة فقط. |
| `um_session_block_scope_label` | اختر نطاق الحظر |
| `um_session_block_scope_network` | الشبكة كاملة |
| `um_session_block_scope_network_hint` | حظر الجهاز على جميع خوادم Hotspot في الراوتر الحالي. |
| `um_session_block_server_not_found` | تعذر تحديد خادم Hotspot لهذه الجلسة. اختر الشبكة كاملة أو استخدم جلسة نشطة حالياً. |

**نصوص النسخة الاحتياطية لقاعدة UM (um_umb):**

| المفتاح | النص |
|---|---|
| `um_umb_backup_meta_line` | RouterOS {version} · المستخدمون: {users} · الحجم: {size} |
| `um_umb_backup_restored_success` | تم الاسترجاع للمايكروتك بنجاح |
| `um_umb_backup_router_line` | الراوتر: {router} · الحفظ: ⁦{date}⁩ |
| `um_umb_backups_empty` | لا توجد نسخة User Manager قابلة للاسترجاع محفوظة بعد. |
| `um_umb_backups_subtitle` | استرجع قاعدة اليوزرمنجر المحفوظة إلى الراوتر. تظهر نسخ الراوتر المحدد افتراضياً. |
| `um_umb_backups_title` | نسخ اليوزرمنجر القابلة للاسترجاع |
| `um_umb_other_router_badge` | نسخة تخص راوتراً آخر |
| `um_umb_restore_action` | استرجاع |
| `um_umb_restore_backup_details` | الملف: ⁦{file}⁩ / تاريخ الحفظ: ⁦{date}⁩ |
تاريخ الحفظ: ⁦{date}⁩ |
| `um_umb_restore_other_router_action` | استرجاع إلى {router} على أي حال |
| `um_umb_restore_other_router_warning` | تحذير صريح: هذه النسخة تخص الراوتر {source_router} ولا تخص الراوتر المحدد حالياً. هل تريد استرجاعها إلى الراوتر {target_router} على أي حال؟ |
| `um_umb_restore_router_binding` | للحماية، سيتأكد التطبيق أن الراوتر المتصل هو الراوتر الأصلي الخاص بهذه النسخة: {router}. |
| `um_umb_restore_safety_backup_notice` | قبل الاسترجاع سيتم إلزامياً إنشاء نسخة أمان من قاعدة User Manager الحالية وحفظها داخل الراوتر {router}. لن يتابع التطبيق الاسترجاع إلا بعد التأكد من حفظ هذه النسخة بنجاح. |
| `um_umb_restore_safety_backup_saved_notice` | تم حفظ نسخة الأمان بنجاح داخل الراوتر {router}. يمكن الآن متابعة الاسترجاع. |
| `um_umb_restore_target_router` | الراوتر الهدف للاسترجاع هو الراوتر المحدد حالياً: {router}. |

**نصوص المبيعات المتزامنة (um_sales):**

| المفتاح | النص |
|---|---|
| `um_sales_reports_all_dates` | كل التواريخ |
| `um_sales_reports_all_profiles` | كل الباقات |
| `um_sales_reports_balance_total` | الفرق المالي |
| `um_sales_reports_cards_sold` | الكروت المباعة |
| `um_sales_reports_col_active_users` | مستخدمون نشطون |
| `um_sales_reports_col_avg_daily` | متوسط يومي |
| `um_sales_reports_col_balance` | الفرق |
| `um_sales_reports_col_cards` | المباعة |
| `um_sales_reports_col_paid` | المدفوع |
| `um_sales_reports_col_period` | الفترة |
| `um_sales_reports_col_sessions` | الجلسات |
| `um_sales_reports_col_top_profile` | أفضل باقة |
| `um_sales_reports_col_unused` | غير مستخدم |
| `um_sales_reports_custom` | فترة مخصصة |
| `um_sales_reports_date_activation` | تاريخ التفعيل |
| `um_sales_reports_date_end` | تاريخ الانتهاء |
| `um_sales_reports_date_fallback_note` | النسخة المحلية لا تحفظ تواريخ دفع أو تفعيل أو انتهاء منفصلة؛ يتم عرض التقرير حسب تاريخ البيع/المزامنة. |
| `um_sales_reports_date_payment` | تاريخ الدفع |
| `um_sales_reports_date_sale` | تاريخ البيع |
| `um_sales_reports_date_type` | نوع التاريخ |

---

## 6) لوحة المعلومات + الاكتف + تصاميم الكروت

أقسام لوحة المعلومات (من `views/dashboard_sections`): `hero` (الواجهة الرئيسية)، `router_panel`، `services`، `activity`، `announcement`، `winbox`، `mikrotik_management`، `base`.

**نصوص لوحة المعلومات:**

| المفتاح | النص |
|---|---|
| `dashboard_active_users` | المستخدمون النشطون |
| `dashboard_backups_settings` | النسخ الاحتياطي والإعدادات |
| `dashboard_batch_cards` | {count} كرت |
| `dashboard_batch_prefix` | البادئة |
| `dashboard_card_total` | الكروت المولدة |
| `dashboard_cards_last_30_days` | الكروت خلال 30 يوماً |
| `dashboard_cards_remaining` | الكروت المتبقية |
| `dashboard_cards_sold` | الكروت المباعة |
| `dashboard_current_system` | النظام الحالي |
| `dashboard_data_ready` | جاهزة |
| `dashboard_data_status` | حالة البيانات |
| `dashboard_host` | العنوان |
| `dashboard_hotspot_cards` | كروت الهوتسبوت |
| `dashboard_identity` | اسم الراوتر |
| `dashboard_last_update` | آخر تحديث |
| `dashboard_manage_routers` | إدارة الراوترات |
| `dashboard_memory` | الذاكرة |
| `dashboard_no_recent_batches` | لا توجد دفعات حديثة بعد. |
| `dashboard_overview_title` | نظرة عامة |
| `dashboard_plan_count` | الباقات |
| `dashboard_plan_mix` | الباقات حسب النظام |
| `dashboard_quick_actions` | إجراءات سريعة |
| `dashboard_recent_activity` | النشاط الحديث |
| `dashboard_recent_activity_subtitle` | آخر الدفعات المولدة ضمن النطاق الحالي. |
| `dashboard_router_count` | الراوترات |
| `dashboard_router_health` | حالة الراوتر |
| `dashboard_router_status` | الحالة |
| `dashboard_selected_router` | الراوتر المحدد |
| `dashboard_service_catalog` | الخدمات |
| `dashboard_service_subtitle` | افتح الوحدات الأساسية مباشرة من هنا. |
| `dashboard_subtitle` | إدارة الراوترات والباقات والكروت من مكان واحد. |
| `dashboard_temperature_cooling_warning` | يفضل تشغيل مروحة لتبريد الراوتر |
| `dashboard_title` | لوحة المعلومات |
| `dashboard_uptime` | مدة التشغيل |
| `dashboard_usermanager_cards` | كروت يوزرمنجر |

**الاكتف والهوتسبوت (المستخدمون النشطون):**

| المفتاح | النص |
|---|---|
| `actives_action_block` | حظر المستخدم |
| `actives_action_comment` | إضافة تعليق |
| `actives_action_kick` | طرد المستخدم |
| `actives_block_failed` | فشل حظر المستخدم. |
| `actives_block_loading` | جارٍ حظر المستخدم… |
| `actives_blocked` | تم حظر المستخدم. |
| `actives_col_address` | العنوان |
| `actives_col_download` | سرعة التحميل |
| `actives_col_login_time` | وقت الاتصال |
| `actives_col_server` | السرفر |
| `actives_col_session` | زمن الجلسة |
| `actives_col_speed` | الدومين |
| `actives_col_upload` | سرعة الرفع |
| `actives_col_user` | المستخدم |
| `actives_comment_failed` | فشل حفظ التعليق. |
| `actives_comment_hint` | اكتب التعليق هنا… |
| `actives_comment_label` | التعليق |
| `actives_comment_loading` | جارٍ حفظ التعليق… |
| `actives_comment_saved` | تم حفظ التعليق. |
| `actives_comment_title` | إضافة تعليق للمستخدم |
| `actives_count` | عدد المستخدمين النشطين: {count} |
| `actives_empty` | لا يوجد مستخدمون نشطون حالياً. |
| `actives_err_active_not_found` | لم يتم العثور على جلسة المستخدم. |
| `actives_err_user_unknown` | المستخدم غير معروف. |
| `actives_error` | فشل جلب المستخدمين النشطين. |
| `actives_kick_failed` | فشل طرد المستخدم. |
| `actives_kick_loading` | جارٍ طرد المستخدم… |
| `actives_kicked` | تم طرد المستخدم. |
| `actives_loaded` | تم تحديث المستخدمين النشطين. |
| `actives_loading` | جارٍ جلب المستخدمين النشطين من الراوتر… |

**تصاميم الكروت:**

| المفتاح | النص |
|---|---|
| `design_active_element` | العنصر النشط |
| `design_auto_setup_detail` | تم ربط {links}/{plans} من باقات اليوزرمنجر بتصاميم كروت مطابقة. يمكنك الآن ضبط الخلفية وباقي إعدادات التصميم. |
| `design_auto_setup_title` | تم تجهيز قوالب اليوزرمنجر تلقائياً |
| `design_changes_discarded` | تم تجاهل تغييرات التصميم غير المحفوظة. |
| `design_created` | تم إنشاء القالب. |
| `design_default_variable_field` | النص المتغير في القالب الافتراضي |
| `design_default_variable_hint` | مثال: {router_name} أو أي نص عربي |
| `design_delete_confirm` | هل تريد حذف القالب "{name}"؟ |
| `design_deleted` | تم حذف القالب. |
| `design_el_batch_number` | رقم الدفعة |
| `design_el_login_url` | رابط الدخول |
| `design_el_password` | كلمة السر |
| `design_el_print_date` | تاريخ الطبعة |
| `design_el_qr` | الباركود |
| `design_el_sale_point` | نقطة البيع |
| `design_el_serial_number` | الرقم التسلسلي |
| `design_el_title` | العنوان |
| `design_el_username` | اسم المستخدم |
| `design_el_username_password` | اسم مستخدم وباسورد |
| `design_exit_discard_action` | خروج بدون حفظ |
| `design_exit_save_action` | حفظ وخروج |
| `design_exit_save_all_action` | حفظ للكل |
| `design_exit_save_current_action` | حفظ لهذا القالب |
| `design_exit_saved` | تم حفظ تغييرات التصميم. |
| `design_exit_stay_action` | البقاء هنا |
| `design_link_hotspot_plan` | ربطه مع باقة هوتسبوت |
| `design_link_usermanager_plan` | ربطه مع باقة يوزرمنجر |
| `design_linked` | تم ربط القالب بالباقة. |
| `design_move_down` | حرّك العنصر المحدد إلى الأسفل حسب الخطوة المختارة |
| `design_move_left` | حرّك العنصر المحدد إلى اليسار حسب الخطوة المختارة |
| `design_move_right` | حرّك العنصر المحدد إلى اليمين حسب الخطوة المختارة |
| `design_move_up` | حرّك العنصر المحدد إلى الأعلى حسب الخطوة المختارة |
| `design_name` | اسم القالب |
| `design_nudge` | تحريك المكان |
| `design_nudge_step` | خطوة (مم) |

---

## 7) الحسابات والمصروفات والبقالة والموزعين

**الحسابات المالية (accounting):**

| دالة البناء | الوحدة |
|---|---|
| `build_accounting_view` | `views.accounting` |
| `build_cell` | `views.accounting` |
| `build_accounting_storage_status` | `views.accounting_storage` |

**المصروفات:**

| المفتاح | النص |
|---|---|
| `expense_add_entry` | إضافة مصروف |
| `expense_added` | تم حفظ المصروف. |
| `expense_amount` | المبلغ |
| `expense_apply` | تطبيق |
| `expense_category` | التصنيف |
| `expense_category_all` | كل التصنيفات |
| `expense_category_electricity` | كهرباء |
| `expense_category_equipment` | معدات |
| `expense_category_filter` | التصنيف |
| `expense_category_general` | عام |
| `expense_category_internet` | إنترنت |
| `expense_category_maintenance` | صيانة |
| `expense_category_other` | أخرى |
| `expense_category_rent` | إيجار |
| `expense_category_salaries` | رواتب |
| `expense_clear` | مسح |
| `expense_col_amount` | المبلغ |
| `expense_col_category` | التصنيف |
| `expense_col_date` | التاريخ |
| `expense_col_description` | البيان |
| `expense_col_payment` | الدفع |
| `expense_date` | التاريخ (YYYY-MM-DD) |
| `expense_date_manual_fallback` | منتقي التاريخ غير متاح. أدخل التاريخ بصيغة YYYY-MM-DD. |
| `expense_deleted` | تم حذف المصروف. |
| `expense_description` | البيان |
| `expense_empty` | لا توجد مصروفات مسجلة حتى الآن. |
| `expense_entries` | حركات الدفتر |
| `expense_entries_count` | عدد الحركات |
| `expense_filters` | فلترة |
| `expense_from` | من تاريخ (YYYY-MM-DD) |
| `expense_no_router` | بدون راوتر |
| `expense_notes` | ملاحظات |
| `expense_payment_card` | بطاقة |
| `expense_payment_cash` | نقداً |
| `expense_payment_debt` | آجل |

**نظام البقالة (grocery) — دوال البناء:**

| دالة البناء | الوحدة |
|---|---|
| `build_distributor_shops` | `views.grocery_distributor_shops` |
| `build_grocery_tabs` | `views.grocery_distributor_shops` |
| `build_grocery_ledger_panel` | `views.grocery_ledger` |
| `build_grocery_ledger_quick_root` | `views.grocery_ledger` |
| `build_grocery_sale_panel` | `views.grocery_ledger` |
| `build_grocery_owner_access` | `views.grocery_portal` |
| `build_grocery_portal` | `views.grocery_portal` |
| `build_grocery_supplier_inbox` | `views.grocery_portal` |
| `build_sale_panel` | `views.grocery_sale` |
| `build_grocery_supplier_page` | `views.grocery_supplier_page` |
| `build_workspace` | `views.grocery_workspace` |

**نصوص دفتر البقالة:**

| المفتاح | النص |
|---|---|
| `grocery_ledger_title` | دفتر حساب بقالات |

**بوابة الموزع — دوال البناء (أكبر مجموعة شاشات، 522 نصاً في وحدة distributor_portal وحدها):**

| دالة البناء | الوحدة |
|---|---|
| `build_distributor_batch_sales` | `views.distributor_batches` |
| `build_distributor_batches` | `views.distributor_batches` |
| `build_collection_reminders_home` | `views.distributor_collection_reminders` |
| `build_shop_reminder_action` | `views.distributor_collection_reminders` |
| `build_shop_reminder_note` | `views.distributor_collection_reminders` |
| `build_account_summary_controls` | `views.distributor_continuous_account` |
| `build_balance_card` | `views.distributor_continuous_account` |
| `build_legacy_settlement_history` | `views.distributor_continuous_account` |
| `build_closed_custody_returns_controls` | `views.distributor_custody` |
| `build_custody_sale_controls` | `views.distributor_custody` |
| `build_custody_statistics` | `views.distributor_custody_statistics` |
| `build_expense_floating_action` | `views.distributor_expenses` |
| `build_expenses_panel` | `views.distributor_expenses` |
| `build_directory_statistics` | `views.distributor_grocery_workspace` |
| `build_shop_workspace` | `views.distributor_grocery_workspace` |
| `build_incentives_panel` | `views.distributor_incentives` |
| `build_owner_incentives_action` | `views.distributor_incentives` |
| `build_batch_details` | `views.distributor_inventory_details` |
| `build_inventory_summary` | `views.distributor_inventory_details` |
| `build_owner_receipt_details` | `views.distributor_inventory_details` |
| `build_opening_basis_controls` | `views.distributor_opening_balance` |
| `build_distributor_plan_summary` | `views.distributor_plan_summary` |
| `build_distributor_portal_root` | `views.distributor_portal` |
| `build_owner_distributor_console` | `views.distributor_portal` |
| `build_remittance_panel` | `views.distributor_remittances` |
| `build_distributor_picker` | `views.distributors` |
| `build_distributor_sale_panel` | `views.distributors` |
| `build_distributors_panel` | `views.distributors` |
| `build_distributors_quick_root` | `views.distributors` |
| `build_local_account_actions` | `views.distributors_shared` |
| `build_selected_shared_account` | `views.distributors_shared` |
| `build_shared_account_cards` | `views.distributors_shared` |
| `build_workspace_status` | `views.distributors_shared` |

**المالك — وصول الموزعين والحوالات (دوال البناء):**

| دالة البناء | الوحدة |
|---|---|
| `build_owner_accounting_mail_entry` | `views.owner_accounting_mail` |
| `build_local_access_actions` | `views.owner_distributor_access` |
| `build_owner_access_overview` | `views.owner_distributor_access` |
| `build_owner_catalogue` | `views.owner_distributor_catalogue` |
| `build_owner_plan_action` | `views.owner_distributor_catalogue` |
| `build_owner_assigned_custody_controls` | `views.owner_distributor_custody` |
| `build_custody_reassignment_panel` | `views.owner_distributor_custody_actions` |
| `build_custody_return_actions` | `views.owner_distributor_custody_actions` |
| `build_custody_statistics_controls` | `views.owner_distributor_custody_statistics` |
| `build_management_expenses` | `views.owner_distributor_expenses` |
| `build_local_insights` | `views.owner_distributor_insights` |
| `build_shared_insights` | `views.owner_distributor_insights` |
| `build_independent_debt_action` | `views.owner_distributor_previous_debt` |
| `build_previous_debt_card` | `views.owner_distributor_previous_debt` |
| `build_pricing_controls` | `views.owner_distributor_pricing` |
| `build_profit_actions` | `views.owner_distributor_profit` |
| `build_account_reconciliation_controls` | `views.owner_distributor_reconciliation` |
| `build_reconciliation_history` | `views.owner_distributor_reconciliation` |
| `build_report_tabs` | `views.owner_distributor_reports` |
| `build_return_assignment_controls` | `views.owner_distributor_return_assignment` |
| `build_custody_settlement_actions` | `views.owner_distributor_settlement` |

---

## 8) الإعدادات والملف الشخصي والنسخ الاحتياطي

تبويبات الإعدادات (من `views/settings_tabs/registry`): `settings` (الإعدادات)، `feedback` (الملاحظات)، `backups` (النسخ الاحتياطية) + شاشة `profile` (الملف الشخصي).

| المفتاح | النص |
|---|---|
| `settings_background_operations_subtitle` | استمرار مهام Android المهمة عند إطفاء الشاشة أو فتح تطبيق آخر. |
| `settings_background_operations_title` | العمل في الخلفية |
| `settings_backup_am` | صباحًا |
| `settings_backup_dated` | نسخة بتاريخ {date} |
| `settings_backup_pm` | مساءً |
| `settings_backup_today` | نسخة اليوم |
| `settings_backup_undated` | نسخة محفوظة |
| `settings_backup_yesterday` | نسخة الأمس |
| `settings_backups_details` | تفاصيل النسخ |
| `settings_backups_empty` | لا توجد مجلدات نسخ احتياطية محفوظة بعد. |
| `settings_backups_open_root` | فتح مجلد النسخ |
| `settings_backups_overview_hint` | احفظ بيانات التطبيق، واسترجع نسخ اليوزرمنجر، وتصفّح بيانات المزامنة المحفوظة. |
| `settings_backups_overview_title` | النسخ الاحتياطية |
| `settings_backups_recent_title` | أحدث مجلدات النسخ |
| `settings_backups_root_path` | مسار مجلد النسخ |
| `settings_backups_subtitle` | تصفّح ملفات قاعدة البيانات المحفوظة عند مزامنة الراوتر المحدد. |
| `settings_backups_tab_archive` | بيانات المزامنة |
| `settings_backups_tab_local` | نسخة التطبيق |
| `settings_backups_tab_router` | نسخ الراوتر |
| `settings_backups_table_actions` | الإجراءات |
| `settings_backups_table_folder_details` | بيانات مجلد النسخة |
| `settings_backups_title` | بيانات المزامنة المحفوظة |
| `settings_feedback_empty` | لا توجد ملاحظات مرسلة حتى الآن. |
| `settings_feedback_history_title` | الملاحظات المرسلة |
| `settings_feedback_items_count` | عدد الملاحظات: {count} |
| `settings_feedback_login_required` | يجب تسجيل الدخول أولاً لإرسال الملاحظات. |
| `settings_feedback_message_hint` | اشرح المشكلة ومتى ظهرت وفي أي صفحة تحدث. |
| `settings_feedback_message_label` | ملاحظتك |
| `settings_feedback_ready` | يمكنك الآن إرسال ملاحظتك. |
| `settings_feedback_send` | إرسال الملاحظة |
| `settings_feedback_status_disabled_short` | معطل |
| `settings_feedback_status_limit_short` | حد يومي |
| `settings_feedback_status_loading_short` | جار التحميل |
| `settings_feedback_status_login_short` | يلزم دخول |
| `settings_feedback_status_open` | بانتظار المعالجة |
| `settings_feedback_status_ready_short` | جاهز |
| `settings_feedback_status_resolved` | تم الحل |
| `settings_feedback_status_resolved_at` | وقت التأكيد: {date} |
| `settings_feedback_subtitle` | أرسل ملاحظاتك أو المشاكل المتعلقة بالنظام. |
| `settings_feedback_title` | الملاحظات والمشاكل |
| `settings_feedback_write_hint` | يُقبل النص الآمن فقط. أي أكواد أو وسوم HTML خبيثة سيتم رفضها. |
| `settings_feedback_write_title` | اكتب ملاحظتك |
| `settings_local_backup_archive_size` | حجم الأرشيف |
| `settings_local_backup_backup_created_at` | تاريخ إنشاء النسخة: ⁦{date}⁩ |
| `settings_local_backup_backup_format` | صيغة النسخة: {version} |

**نصوص الملف الشخصي:**

| المفتاح | النص |
|---|---|
| `profile_account_details` | بيانات الحساب |
| `profile_account_details_subtitle` | معلومات الحساب والترخيص. |
| `profile_account_end` | تاريخ النهاية |
| `profile_account_id` | معرف الحساب |
| `profile_account_id_copied` | ✅ تم نسخ معرف الحساب بنجاح ✅ |
| `profile_account_number` | رقم الحساب |
| `profile_account_number_copied` | ✅ تم نسخ رقم الحساب بنجاح ✅ |
| `profile_account_start` | تاريخ البداية |
| `profile_account_status` | حالة الحساب |
| `profile_account_status_active` | فعّال |
| `profile_account_status_inactive` | غير فعّال |
| `profile_account_type` | نوع الحساب |
| `profile_close_app` | إغلاق التطبيق |
| `profile_edit_data` | تعديل البيانات |
| `profile_logout` | تسجيل الخروج |
| `profile_photo_empty` | لا توجد صورة مضافة |
| `profile_photo_label` | الصورة الشخصية |
| `profile_photo_loading` | جارٍ تحميل الصورة الشخصية... |
| `profile_photo_pick` | اختيار صورة |
| `profile_photo_remove` | حذف الصورة |
| `profile_photo_removed` | تم حذف الصورة الشخصية. |
| `profile_photo_saved` | تم تحديث الصورة الشخصية. |
| `profile_subtitle` | معلومات سريعة عن الحساب والتطبيق. |
| `profile_theme_dark` | داكن |
| `profile_theme_light` | فاتح |

**نصوص تحديث التطبيق:**

| المفتاح | النص |
|---|---|
| `app_update_android_download_hint` | سينزّل MKCards التحديث ويتحقق منه، ثم يفتح نافذة تأكيد التثبيت التابعة لنظام Android. |
| `app_update_available_message` | أصبح إصدار أحدث من MKCards جاهزًا للتنزيل. |
| `app_update_available_title` | يتوفر تحديث جديد |
| `app_update_deferred_message` | يتوفر الإصدار {version}. يمكنك التحديث متى أردت. |
| `app_update_download` | تنزيل التحديث |
| `app_update_download_failed` | تعذر تنزيل التحديث أو فتحه. تحقق من الاتصال ثم أعد المحاولة. |
| `app_update_download_hint` | سيُفتح رابط التنزيل الرسمي، ولن يثبّت MKCards أي تحديث بصمت. |
| `app_update_download_size` | {downloaded} من {total} |
| `app_update_download_size_unknown` | جارٍ الحساب… |
| `app_update_downloading_message` | يتم تنزيل الإصدار {version} والتحقق منه. أبقِ MKCards مفتوحًا. |
| `app_update_downloading_title` | جارٍ تنزيل التحديث |
| `app_update_install_permission_required` | اسمح بالتثبيت من MKCards ثم ارجع؛ ستُفتح نافذة تحديث Android تلقائيًا. |
| `app_update_installer_opened` | التحديث جاهز. أكّد التحديث في نافذة Android. |
| `app_update_integrity_failed` | تعذر التحقق من سلامة التحديث الذي تم تنزيله، ولم يتم تثبيت أي شيء. |
| `app_update_later` | ذكّرني لاحقًا |
| `app_update_notes_title` | الجديد في هذا الإصدار |
| `app_update_open_failed` | تعذر فتح رابط التحديث الرسمي. |
| `app_update_required` | إصدار التطبيق الحالي قديم أو غير مسموح. يرجى تحديث تطبيق العميل ثم إعادة المحاولة. |
| `app_update_required_badge` | هذا التحديث إلزامي |
| `app_update_required_message` | ثبّت الإصدار الأحدث لمتابعة استخدام MKCards بأمان. |
| `app_update_required_title` | التحديث مطلوب |
| `app_update_version_line` | الإصدار الحالي: {current}  •  الأحدث: {latest} |
| `app_update_view_action` | تحديث التطبيق |
| `app_update_windows_download_hint` | سينزّل MKCards التحديث ويتحقق منه، ثم يغلق بأمان ويثبّت الإصدار الجديد ويعيد فتحه تلقائيًا. قد يعرض Windows تأكيد الحماية. |

---

## 9) الحوارات (Dialogs) — 14 وحدة حوار مخصصة

| الوحدة | الدالة | الوظيفة |
|---|---|---|

| `dialogs_create_batch` | `open_create_batch_dialog`  إنشاء دفعة كروت جديدة|
| `dialogs_plan` | `open_plan_dialog`  إضافة/تعديل باقة|
| `dialogs_router` | `open_router_dialog`  إضافة/تعديل راوتر|
| `dialogs_router_reboot` | `open_router_reboot_dialog`  إعادة تشغيل الراوتر|
| `dialogs_batch_password_mode` | `open_change_batch_password_mode_dialog`  تغيير نمط كلمة مرور دفعة|
| `dialogs_batch_username_edges` | `open_change_batch_username_edges_dialog`  تغيير أطر أسماء مستخدمي الدفعة|
| `dialogs_hotspot_consumption_limits` | `open_change_selected_hotspot_consumption_limits_dialog`  تغيير حدود استهلاك كروت هوتسبوت مختارة|
| `dialogs_card_inspection` | `show_card_inspection_dialog`  فحص تفاصيل كرت|
| `dialogs_single_card_service` | `show_single_card_service_dialog`  خدمة كرت مفرد (تمديد/إلخ)|
| `dialogs_missing_um_cards` | `open_missing_um_cards_dialog`  الكروت الناقصة في يوزرمنجر|
| `dialogs_um_sessions_fetch` | `open_dialog`  جلب جلسات يوزرمنجر|
| `dialogs_local_router_sync` | `show_local_router_sync_dialog`  مزامنة راوتر محلي|
| `dialogs_netwatch_monitoring` | `open_netwatch_monitoring_dialog`  مراقبة Netwatch|
| `dialogs_netwatch_telegram` | `open_netwatch_telegram_dialog`  تيليجرام Netwatch|
| المفتاح | النص |
|---|---|
| `netwatch_monitor_add` | إضافة جهاز |
| `netwatch_monitor_alerts_hint` | حدّد ما إذا كان الراوتر يرسل تنبيهاً عند نجاح الفحص أو تعذّر الوصول. |
| `netwatch_monitor_alerts_off` | مراقبة فقط |
| `netwatch_monitor_alerts_on` | تنبيهات تليجرام مفعّلة |
| `netwatch_monitor_alerts_section` | تنبيهات الجهاز |
| `netwatch_monitor_alias` | اسم محلي |
| `netwatch_monitor_alias_clear` | إزالة الاسم المحلي |
| `netwatch_monitor_alias_cleared` | أُزيل الاسم المحلي للجهاز. |
| `netwatch_monitor_alias_details_saved` | حُفظت بيانات الجهاز محلياً. |
| `netwatch_monitor_alias_empty_hint` | اترك الاسم فارغاً لإزالة الاسم المحلي وعرض الهوية التي يبلّغها الجهاز. |
| `netwatch_monitor_alias_hint` | اسم محلي للعرض داخل MkCards، خاص بهذا الحساب والراوتر على هذا الجهاز فقط، ويُحفظ مشفّراً. لكل IP اسم مستقل؛ يُستخدم MAC عند غياب IP. |
| `netwatch_monitor_alias_identity_invalid` | يلزم MAC أو IP صالح لربط الاسم المحلي بهذا الجهاز. |
| `netwatch_monitor_alias_name` | الاسم المحلي |
| `netwatch_monitor_alias_name_invalid` | أدخل اسماً محلياً صحيحاً للجهاز. |
| `netwatch_monitor_alias_save` | حفظ الاسم ورقم الهاتف |
| `netwatch_monitor_alias_saved` | حُفظ الاسم المحلي للجهاز. |
| `netwatch_monitor_alias_title` | تعديل الاسم ورقم الهاتف |
| `netwatch_monitor_already_watched` | موجود في القائمة |
| `netwatch_monitor_back` | العودة للأجهزة |
| `netwatch_monitor_browser_open_failed` | تعذر فتح صفحة الجهاز في المتصفح. |

**الكروت العاجلة:**

| المفتاح | النص |
|---|---|
| `urgent_cards_add_action` | إضافة |
| `urgent_cards_add_confirm_action` | تأكيد الإضافة |
| `urgent_cards_add_confirm_prompt` | هل تريد إضافة الدفعة رقم {batch} ({plan}) إلى الكروت المستعجلة؟ |
| `urgent_cards_add_confirm_title` | إضافة دفعة مستعجلة |
| `urgent_cards_add_failed` | تعذرت إضافة الدفعة إلى الكروت المستعجلة. |
| `urgent_cards_added_success` | تمت إضافة الدفعة إلى الكروت المستعجلة. |
| `urgent_cards_already_added` | ⚡ مضافة |
| `urgent_cards_available_count` | الجاهز للصرف: {count} |
| `urgent_cards_back_to_login` | الرجوع إلى تسجيل الدخول |
| `urgent_cards_batch_counts` | الكروت: {total} · المباع: {sold} · الجاهز: {available} |
| `urgent_cards_breakdown_title` | التفاصيل حسب الباقة |
| `urgent_cards_choose_network_plan` | حدد الشبكة والباقة أولاً. |
| `urgent_cards_col_action` | الإجراء |
| `urgent_cards_col_batch` | الدفعة |
| `urgent_cards_col_cards` | الكروت |
| `urgent_cards_col_date` | تاريخ الإنشاء |
| `urgent_cards_col_plan` | الباقة |
| `urgent_cards_col_status` | الحالة |
| `urgent_cards_col_system` | النظام |
| `urgent_cards_copy_action` | نسخ بيانات الكرت |

**مصادقة العميل والجهاز:**

| المفتاح | النص |
|---|---|
| `customer_auth_account_expired` | انتهت صلاحية حساب العميل. تواصل مع الأدمن لتجديده. |
| `customer_auth_account_id_action` | معرّف حسابي |
| `customer_auth_account_id_copied` | تم نسخ معرف حساب عدة راوترات. |
| `customer_auth_account_id_hint` | معرّف MKD هذا خاص بتثبيت MKCards الحالي. انسخه وأرسله مع رقم هاتفك وبريدك إلى الإدارة خارج التطبيق. |
| `customer_auth_account_id_title` | معرف حساب عدة راوترات |
| `customer_auth_account_id_unavailable` | تعذر تجهيز معرف حساب عدة راوترات على هذا الجهاز. |
| `customer_auth_account_inactive` | حساب العميل غير نشط. تواصل مع الأدمن. |
| `customer_auth_account_suspended` | حساب العميل موقوف. تواصل مع الأدمن. |
| `customer_auth_back` | رجوع |
| `customer_auth_business` | اسم النشاط أو الشبكة (اختياري) |
| `customer_auth_change_password` | تغيير كلمة المرور |
| `customer_auth_city` | المدينة (اختياري) |
| `customer_auth_country` | الدولة (اختياري) |
| `customer_auth_current_password` | كلمة المرور الحالية |
| `customer_auth_current_password_invalid` | كلمة المرور الحالية غير صحيحة. |

**المصادقة البيومترية:**

| المفتاح | النص |
|---|---|
| `customer_biometric_cancelled` | تم إلغاء التحقق بالبصمة. |
| `customer_biometric_enable` | تفعيل الدخول بالبصمة |
| `customer_biometric_enabled` | أصبح الدخول بالبصمة جاهزاً على هذا الجهاز. |
| `customer_biometric_enabling` | جاري التفعيل... |
| `customer_biometric_failed` | فشل التحقق بالبصمة. حاول مجدداً أو استخدم كلمة المرور. |
| `customer_biometric_login` | الدخول ببصمة الإصبع |
| `customer_biometric_login_identifier_required` | أدخل البريد الإلكتروني أو رقم الهاتف أولاً. |
| `customer_biometric_login_success` | تم التحقق من البصمة والحساب بنجاح. |
| `customer_biometric_reenable` | ادخل بكلمة المرور ثم فعّل الدخول بالبصمة من جديد. |
| `customer_biometric_refresh` | تحديث ربط البصمة |

**فحص الكرت:**

| المفتاح | النص |
|---|---|
| `card_inspection_action` | فحص الكرت |
| `card_inspection_active_sessions` | الاتصالات الحالية |
| `card_inspection_address` | عنوان الاستخدام |
| `card_inspection_addresses` | عناوين الاستخدام ({count}) |
| `card_inspection_again` | فحص آخر |
| `card_inspection_allowance` | البيانات المسموحة |
| `card_inspection_archive_title` | بيانات من الأرشيف |
| `card_inspection_card_number` | اسم المستخدم / التسلسل |
| `card_inspection_checked_at` | وقت الفحص: {value} |
| `card_inspection_copy_customer` | نسخ للعميل |
| `card_inspection_customer_summary` | ملخص الاستخدام |
| `card_inspection_data` | البيانات |
| `card_inspection_data_consumed` | البيانات المستهلكة |
| `card_inspection_data_remaining` | البيانات المتبقية |
| `card_inspection_data_usage` | استهلاك البيانات |

**تصدير/استيراد Excel:**

| المفتاح | النص |
|---|---|
| `excel_import_analyzing` | جارٍ قراءة الملف وفحص التكرار المحلي… |
| `excel_import_batch_action` | استيراد الدفعة |
| `excel_import_button` | استيراد ملف كروت |
| `excel_import_card_type` | صنف الكرت |
| `excel_import_choose_file` | اختيار ملف الكروت |
| `excel_import_column_layout` | طريقة فصل الأعمدة |
| `excel_import_confirm` | استيراد وإضافة للراوتر |
| `excel_import_done` | الدفعة #{batch_id}: تم استيراد {imported} كرت. MikroTik: نجح {succeeded}/{total} وفشل {failed}. تم تجاهل {skipped} بأمان. |
| `excel_import_done_split` | تم استيراد {imported} كرت ضمن {batches} دفعات ({batch_ids}). MikroTik: نجح {succeeded}/{total} وفشل {failed}. تم تجاهل {skipped} بأمان. |
| `excel_import_done_title` | اكتمل استيراد الكروت |
| `excel_import_duplicate_file_count` | مكرر داخل الملف |
| `excel_import_existing_count` | موجود محليًا |
| `excel_import_existing_sample` | عينة من الأسماء الموجودة محليًا: {values} |
| `excel_import_failed_title` | فشل استيراد الكروت |
| `excel_import_file` | الملف |

**السحابة:**

| المفتاح | النص |
|---|---|
| `cloud_chr_api_connection_failed` | تعذر على الخادم الوصول إلى CHR لإكمال عملية الكلاود. |
| `cloud_chr_ppp_profile_missing` | تم اتصال الخادم بـCHR، لكن بروفايل PPP باسم mkcards غير موجود. |
| `cloud_chr_ppp_secret_provision_failed` | تعذر على CHR تفعيل حساب VPN الخاص بالكلاود. |
| `cloud_create` | إنشاء كلاود |
| `cloud_created` | تم إنشاء الكلاود: {host}:{port} |
| `cloud_creating` | جاري إنشاء اتصال الكلاود… |
| `cloud_firewall_configuration_failed` | رفض الراوتر قاعدة Firewall الخاصة بكلاود MKCards. تحقق من صلاحيات مستخدم API. |
| `cloud_firewall_rule_id_missing` | تعذر على التطبيق تحديد قاعدة Firewall الخاصة بالكلاود داخل الراوتر. |
| `cloud_gateway` | بوابة كلاود |
| `cloud_gateway_public_host_missing` | عنوان بوابة الكلاود غير موجود في إعدادات الخادم. |
| `cloud_gateway_verification_failed` | تم إعداد الكلاود، لكن تعذر التحقق من الوصول إلى الراوتر عبر بوابة الكلاود المخصصة. |
| `cloud_l2tp_credentials_required` | لم يُرسل الخادم بيانات دخول L2TP الخاصة بالكلاود. |
| `cloud_l2tp_interface_configuration_failed` | رفض الراوتر إعدادات واجهة L2TP الخاصة بكلاود MKCards. |
| `cloud_l2tp_interface_id_missing` | تعذر على التطبيق تحديد واجهة L2TP الخاصة بالكلاود داخل الراوتر. |
| `cloud_l2tp_interface_name_conflict` | توجد واجهة L2TP أخرى تستخدم الاسم mkcards-cloud. |

**الأمان والجلسة:**

| المفتاح | النص |
|---|---|
| `security_guard_adb_connection_message` | تم رصد اتصال تصحيح نشط. سيُغلق التطبيق لحماية حسابك وبياناتك. |
| `security_guard_adb_connection_steps` | قبل إعادة فتح التطبيق: (1) افصل كابل USB عن الكمبيوتر. (2) أغلق التطبيق بالكامل. (3) افتح التطبيق مجددًا بعد فصل الاتصال. وإذا استمر التنبيه فتواصل مع الدعم. |
| `security_guard_adb_connection_title` | افصل USB قبل إعادة فتح التطبيق |
| `security_guard_contact_support` | التواصل مع الدعم |
| `security_guard_observation_message` | تم رصد نشاط غير آمن يخالف سياسة استخدام التطبيق. سيُغلق التطبيق الآن لحماية حسابك وبياناتك. استخدم النسخة الرسمية فقط، وتوقف عن أي محاولة غير مصرح بها. قد يؤدي تكرار المخالفة إلى حظر الحساب أو الجهاز. إذا كنت تعتقد أن التحذير ظهر بالخطأ، فتواصل مع الدعم الفني. |
| `security_guard_observation_title` | تحذير أمني شديد |
| `security_issue_apk_signature_mismatch` | تعذر التحقق من نسخة التطبيق الحالية. |
| `security_issue_bug_report_shortcut_enabled` | راجع إعدادات الجهاز، ثم أعد تشغيله وحاول مرة أخرى. |
| `security_issue_client_permanently_blocked` | تم تقييد الوصول لحين مراجعة الأدمن. |
| `security_issue_client_temporarily_blocked` | تم تقييد الوصول مؤقتًا بعد محاولات أمنية مؤكدة. |
| `security_issue_debugger_detected` | تعذر على التطبيق إكمال فحص الحماية. |
| `security_issue_developer_options_enabled` | راجع إعدادات الجهاز، ثم أعد تشغيله وحاول مرة أخرى. |
| `security_issue_emulator_detected` | استخدم النسخة الرسمية من التطبيق على جهاز حقيقي وموثوق. |
| `security_issue_frida_detected` | تعذر على التطبيق إكمال فحص الحماية. |
| `security_issue_hooking_detected` | تعذر على التطبيق إكمال فحص الحماية. |

**رسائل النظام (msg):**

| المفتاح | النص |
|---|---|
| `msg_account_id_copied` | ✅ تم نسخ معرف الحساب بنجاح ✅ |
| `msg_action_completed` | تمت معالجة الطلب. |
| `msg_batch_created` | تم إنشاء الدفعة. |
| `msg_batch_deleted` | تم حذف الدفعة. |
| `msg_batch_plan_changed` | تم تعديل باقة الدفعة. |
| `msg_client_api_session_expired` | انتهت الجلسة. سجّل الدخول مرة أخرى. |
| `msg_client_api_session_verification_failed` | تعذر تجديد الجلسة الآمنة. سجّل الدخول مرة أخرى. |
| `msg_connected` | تم الاتصال بنجاح. |
| `msg_connection_failed` | تعذر تسجيل الدخول. تحقق من عنوان الراوتر وبيانات الدخول ثم حاول مرة أخرى. |
| `msg_deleted_by_date_range` | تم حذف {batches} دفعة ({cards} كرت). |
| `msg_excel_export_saved` | تم حفظ ملف Excel. |
| `msg_excel_export_saved_opened` | تم حفظ ملف Excel وفتح مجلده: |
| `msg_expired_cards_deleted` | تم حذف الكروت المنتهية. |
| `msg_hotspot_cards_deleted_by_date_range` | تم حذف كروت Hotspot مع الاحتفاظ بالأرشيف. |
| `msg_local_backup_created` | تم إنشاء النسخة المشفرة: {path} |

---

## 11) الوحدات المحمية غير المفكوكة (`payload.bin`)

حاوية `mkcards/protected_assets/payload.bin` (بنية `MKCARDS-PROTECTED-PAYLOAD-V2`) تضم وحدات إضافية مشفرة AES-GCM (nonce 12 بايت + HKDF-SHA256 لكل وحدة). فكها يتطلب «سر خادم» يصدر عبر Trust Permit موقّع بعد Play Integrity — **لا يمكن فكها دون اتصال بخوادم mkcards.net**. أسماء الوحدات المحمية المرصودة في الكود:

| الاسم وقت التشغيل | الاسم الاحتياطي (fallback) | الدور |
|---|---|---|
| `mkcards._protected.r1` | `mkcards.infra.rendering._r1_core` | نواة عرض PDF المحمية |
| `mkcards.ui_flet.runtime` | — | تشغيل واجهة محمية |
| وحدات `mkcards._protected.*` أخرى | — | تُحمّل عبر `mkcards.trust.module_gate` |

السر المحلي المدمج (مشفر XOR داخل `mkcards.security_bridge.protected_payload_local_share`) هو `1Qp-MCuGDAr5TF0Wp6piwDAlpGQVIaai3BF7ws6VSJN1z-8EMHtjSoOVTxBf6AHd` لكنه وحده لا يكفي — الصيغة تتطلب دمجه مع حصة الخادم عبر HMAC-SHA256 (مفتاحها حصة الخادم).

---

## 12) فهرس الوحدات المستعادة (505)

القائمة الكاملة بالأسماء الأصلية المستعادة في الملف المرفق `MKCards_v2.0.1_فهرس_الوحدات.json`، والأكواد المفكوكة (بصيغة `.pyc` لـ Python 3.12) في `MKCards_v2.0.1_الكود_المفكوك.zip`. أبرز الوحدات المحورية:

- **`mkcards.application.create_batch`** — Android facade for the server-unlocked batch creation implementation.

- **`mkcards.application.render_batch_pdf`** — حالة استخدام: إنشاء ملف PDF لدفعة معينة.  - يتأكد من وجود الراوتر/الباقة/الدفعة. - يجلب الـ vouchers الخاصة بالدفعة. - يستدعي `Renderer` لإنشاء ملف PDF وإرجاع م

- **`mkcards.client_integration.mikrocards_client_api`** — mikrotik

- **`mkcards.infra.mikrotik`** — تكامل ميكروتك (RouterOS).  يوفر جلسة RouterOS API وملحقات داعمة (مثل إعداد RADIUS للهوتسبوت).

- **`mkcards.infra.rendering`** — طبقة توليد الملفات (Infrastructure - Rendering).  حاليا تحتوي على Renderer يعتمد على ReportLab لإخراج PDF لبطاقات الـ vouchers.

- **`mkcards.infra.storage`** — طبقة التخزين (Infrastructure - Storage).  نؤجل تحميل SQLAlchemy حتى أول استخدام فعلي حتى تبقى الوحدات الخفيفة مثل `secret_store` قابلة للاستيراد في بيئات الاختب

- **`mkcards.security.crypto`** — Shared cryptographic helpers for local storage hardening.

- **`mkcards.trust.orchestrator`** — TrustDecision

- **`mkcards.ui_flet.controller`** — المتحكم الرئيسي لواجهة Flet (AppController).  هذا الملف يجمع بين: - تحميل الإعدادات + إنشاء قاعدة البيانات - استدعاء حالات الاستخدام (CreateBatch/ProvisionBatch

- **`mkcards.ui_flet.i18n`** — ملف الترجمة (i18n) الخاص بواجهة Flet.  - `STRINGS`: قاموس يحتوي النصوص حسب اللغة ثم المفتاح. - `t(lang, key)`: دالة مساعدة لإرجاع النص المناسب مع آلية fallback.

- **`mkcards.ui_flet.navigation`** — ثوابت التنقل المشتركة لواجهة Flet.  فصل هذه الثوابت عن `controller.py` يمنع الاستيراد الدائري عند تحميل وحدات الواجهة الجزئية أثناء إقلاع التطبيق.

- **`mkcards.ui_flet.state`** — حالة الواجهة (AppState).  تحتوي على جميع القيم التي تحتاجها الواجهة: - شاشة الدخول (IP/Domain/Username/Password...) - التنقل والثيم واللغة - العناصر المحددة (را

**الوحدات الخمس المتبقية (محتواها مفكوك، أسماؤها غير مستعادة):**

- `x/1f19df8fbd9ca36e91726840.bin` (وحدة) — NativeSecurityBridge — الرموز: NativeSecurityBridge, collect_report

- `x/55274fc7547691955d6efc9c.bin` (وحدة) — Sales report snapshot builder for synced User Manager data. — الرموز: SalesReportFilters, SalesReportRow, SalesReportTotals, UserManagerSalesSnapshot, _PlanPrice

- `x/391be1e268cc19649917bc94.bin` (وحدة) — Preserve local UM snapshots while excluding a replaced device from reuse.  V6 and V7 share the top-level ``um_ — الرموز: quarantine_router_snapshot_roots

- `x/18f8552f245d5196f1ecfe15.bin` (وحدة) — اكتشاف نظام الكروت المستخدم على الراوتر بعد نجاح الاتصال. — الرموز: _count_rows, _hotspot_users_count, _hotspot_servers_count, detect_router_card_system

- `x/5386b063891d696bb09ee71f.bin` (وحدة) — __main__ — الرموز: existing_customer_flow, first_login_trial_flow

---

## 13) ملاحظات أمنية مستخرجة

من وحدة `mkcards.security_runtime` (بنصها العربي الأصلي):

> «طبقة حمايات وقت التشغيل: توليد سر محلي ثابت للتشغيل بدل القيم الثابتة داخل التطبيق. فحوصات أساسية ضد العبث على أندرويد: Root / Frida / Emulator / Debugger. هذه الحمايات ترفع كلفة العبث لكنها لا تعني حماية مطلقة، خصوصاً مع تطبيقات تعتمد على بايثون داخل APK.»

فحوصات مرصودة (متغيرات بيئة يضبطها جسر أندرويد الأصلي): `MKCARDS_ANDROID_ROOT_DETECTED`، `FRIDA_DETECTED`، `FRIDA_THREAD_DETECTED`، `FRIDA_LIBRARY_DETECTED`، `EMULATOR_DETECTED`، `DEBUGGER_ATTACHED`، `HOOKING_LIBRARY_DETECTED`، `HOOKING_DETECTED`، `XPOSED_CLASS_DETECTED`، `TRACER_PID_DETECTED`، `MOCK_LOCATION_ENABLED`، `ADB_CONNECTION_ACTIVE`، `WIRELESS_DEBUGGING_ENABLED`، `OEM_UNLOCKING_ENABLED`، `DUMP_LIBRARY_DETECTED`.

- **ربط الجهاز:** `mikrotik_device_binding_v1` + `android_keystore` (`mkcards_hardware_attestation`) + مصادقة بيومترية اختيارية.
- **TLS Pinning** لخادم mkcards.net: 3 مراسي SHA256 + مراسي SPKI.
- التوقيع: `app.zip.sig` بتوقيع RSA-SHA256 لمنع تعديل حاوية الكود.
- `NativeSecurityBridge` (من الوحدات المتبقية): واجهة حالية لفحوصات أندرويد الأصلية عبر `mkcards.infra.platform_security`.

---

*تم إنتاج هذا الملف آلياً من تفكيك bytecode التطبيق — جميع النصوص العربية منسوخة حرفياً من كتالوج i18n الداخلي بعد تنفيذ وحدته الفعلية داخل بيئة محاكاة.*
