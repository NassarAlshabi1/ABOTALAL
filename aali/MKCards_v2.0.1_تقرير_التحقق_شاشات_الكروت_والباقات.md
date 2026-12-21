# تقرير التحقق من شاشات (إنشاء الكروت / المعاينة / الباقات) مقابل MKCards الأصلي

**المنهجية:** التحقق تم من **البايت كود الفعلي المستخرج** (`unpacked/pyc/` — Python 3.12) عبر تحليل تعليمات `LOAD_ATTR t('key')` واستخراج البنية الكاملة للأصناف والدوال — لا تخمين ولا افتراض.
**القاعدة الصارمة:** كل ما في هذا التقرير مأخوذ حرفياً من وحدات MKCards v2.0.1 (build 26111103).

---

## 1) شاشة إنشاء كروت الهوتسبوت — `views/hotspot/add_cards/`

نقطة الدخول: `build_hotspot_add_cards_view(ctrl)` → `_HotspotAddCardsView.build()`
معرّفات الحالة: الجذر `_hotspot_add_cards_root`، النموذج `_hotspot_add_cards_form` (يُعاد بناؤه بـ uuid4 عند كل دخول)، وحالة تحميل `loading_data` أثناء جلب الراوترات/الباقات مع إبقاء النموذج القديم مرئياً (`data_loading: hotspot_add_cards keep existing form...`).

**البنية المثبتة من البايت كود (Layout):**

| الموضع | المكوّن | الوصف الرسمي في الكود (docstring) |
|---|---|---|
| يمين — القسم الأول | `_PlanOptionsForm` | «نموذج خيارات الباقة (يمين الشاشة - القسم الأول) للهوتسبوت.» |
| يمين — القسم الثاني | `_RegisterBox` | «قسم التسجيل + إجراءات فتح/طباعة PDF (يمين الشاشة - القسم الثاني).» |
| يسار أعلى | `_RecentBatchesTable` | «جدول آخر الدفعات الخاصة بباقات الهوتسبوت (يسار أعلى الشاشة).» |
| يسار أسفل | `_TemplatePreview` | «معاينة بسيطة لشكل الكرت النهائي (يسار أسفل الشاشة).» |
| حاوية | `_Panel` + `_SectionHeader` | «حاوية (Card) موحدة الشكل لكل صندوق داخل الشاشة.» |
| تبويبات | `build_add_cards_batch_tabs` | تبويب الدفعات + استيراد Excel (`excel_voucher_import`) |

**حقول نموذج خيارات الباقة (بالترتيب الموجود في `build()`):**
1. منتقي الباقة (حقل قابل للبحث بأيقونة `MANAGE_SEARCH` + `ARROW_DROP_DOWN`) + زر `add_plan`، وحالة فراغ `plans_empty`، وعرض اسم الباقة المحدد `hotspot_selected_plan_name` مع `hotspot_local_plans_label`
2. منتقي الراوتر + زر `add_router` وحالة `routers_empty`
3. نقطة البيع (أيقونة `STORE`) `hotspot_add_sale_point` + رقمها `hotspot_add_sale_point_number` + مفتاح إظهارها على الكرت `hotspot_show_sale_point_on_card` (يزامِن عنصر `{sale_point}` في التصميم)، مع منتقي نقاط بيع البقالة المرتبطة بالحساب (`hotspot_grocery_sale_point_picker` — حوار تعديل بنقطة مرتبطة ثابتة الربط)
4. نمط كلمة السر — ثلاثة أنماط ثابتة في الكود: `same` / `random` / `fixed` ← `pwd_same_as_username` / `pwd_random` / `pwd_fixed` + حقل `batch_fixed_password` + حالة `hotspot_pwd_empty`
5. نمط اسم المستخدم: طول `hotspot_add_username_length` + المحرف `hotspot_add_username_charset` (alnum/digits/letters) + حالة الحروف `hotspot_add_username_case` (upper/lower)
6. نمط كلمة السر العشوائية: `hotspot_add_password_length` + `hotspot_add_password_charset` + `hotspot_add_password_case`
7. استبعاد محرف من التوليد: `generation_exclude_char` + تلميح `generation_exclude_char_hint` + `generation_exclude_char_tooltip` + مفتاح تمكين
8. التسلسل: `hotspot_add_card_start` / `hotspot_add_card_end` (مع تعقيم قيم وتطبيع عربي-هندي: `٠١٢٣٤٥٦٧٨٩۰۱۲۳۴۵۶۷۸۹` ← `0123456789…`)
9. عدد الصفحات ↔ عدد الكروت: `hotspot_add_pages_count` ↔ `hotspot_add_count` مع تزامن تلقائي (`_sync_count_from_pages`, `_cards_per_page_for_plan`) وتلميح `cards_count_pages_empty_hint`
10. رابط الانتقال لشاشة التصاميم `go_to_card_designs` مع `hotspot_card_format` وأيقونة تحذير `WARNING_AMBER_ROUNDED`

**أبجدية التوليد الآمنة** (`constants.py` — مُثبتة): الأرقام `0123456789` والحروف `ABCDEFGHJKLMNPQRSTUVWXYZ` (بدون I/O)، ارتفاعات الحقول `_FIELD_HEIGHT=44` و`_DESKTOP_LABELED_FIELD_HEIGHT=56`.

**قسم التسجيل** (`_RegisterBox`): خانتا اختيار `hotspot_record_new_batch` / `hotspot_record_existing_batch` + ملاحظة `hotspot_note` + إجراءان: `render_pdf` و`hotspot_open_output_dir`، مع تحقق `err_select_batch_first` قبل فتح PDF.

**إنشاء الدفعة** (`_PrintBox` — 75 مفتاحاً): يبني `CreateBatchRequest` بـ `PasswordMode`، يتحقق `_hotspot_plan_has_ending_limit` قبل توليد التسلسل، ويدعم ثلاثة مسارات مُثبتة في الكود: دفعة هوتسبوت عادية، دفعة موزّعين (`_validate_created_distributor_batch` — لا يخصم الكمية إلا إذا اكتملت الدفعة محلياً: `distributors_batch_incomplete`)، وبيع البقالات (`_prepare_grocery_sale_confirmation` — حوار تأكيد بصفوف + تحقق `_validate_grocery_sale_request`)، مع `begin_android_background_operation` للأندرويد ثم توليد PDF عبر ReportLab.

**جدول آخر الدفعات** (8 مفاتيح): الأعمدة `hotspot_table_plan` / `hotspot_table_date` / `hotspot_table_count` / `hotspot_table_batch` / `advanced_batch_status`، علامة دفعات عاجلة `⚡️` عبر `list_urgent_batch_ids`، ترقيم صفحات، حالة فراغ `dashboard_no_recent_batches` / `batches_empty`، والاختيار ينقل إلى `manage_cards` مع `card_batches`.

**حالة التحميل:** عرض `loading_data` بارتفاع 560 وحلقة استقرار `_schedule_loading_settle`، وتحديد افتراضي أول راوتر/باقة عبر `_ensure_default_selection`.

---

## 2) شاشة إنشاء كروت اليوزرمنجر — `views/usermanager/add_cards/`

نفس البنية تماماً (`_UserManagerAddCardsView` — «تجميع شاشة إضافة كروت اليوزرمنجر (Layout فقط).») مع **إعادة استخدام** مكونات الهوتسبوت مباشرة (`panel` و`template_preview` مستوردة من حزمة الهوتسبوت). الفروقات المثبتة:

- معرّفات: `_um_add_cards_root` / `_um_add_cards_form`، مهلة استقرار 60 ثانية بدل 20
- العنوان `usermanager_recent_prints_title`، والنموذج بـ 48 مفتاحاً
- مفاتيح UM-فقط من البايت كود: `add_cards_choose_card_format`، `add_cards_choose_usermanager_plans`، `usermanager_plans_label`، `settings_um_cycles_result_value`
- مقابل مفتاح HS-فقط: `hotspot_local_plans_label`
- جدول الدفعات الأخيرة في UM مطابق تماماً للهوتسبوت (حجم الصفحة مثبت 25 في كليهما) — فقط أسماء مفاتيح الحالة تسبقها بادئة um/hotspot
- دورة تجديد الكروت عبر `settings_um_cycles_result_value` (دورات UM)

---

## 3) شاشة المعاينة

**أ. معاينة قالب الكرت داخل شاشة الإنشاء** (`_TemplatePreview` — 9 مفاتيح): وضعان في الكود:
- **معاينة الجدول الافتراضي** `_build_default_table_preview`: شبكة كروت بأعمدة/صفوف حسب `_cards_per_page_for_plan`، خلايا `hotspot_template_username` / `hotspot_template_time` / `hotspot_template_price` / `hotspot_template_network`، وقيم عرض تجريبية من الباقة (`plan_time` / `plan_validity` / `plan_price` / `hotspot_template_value_demo`)، ومقاسات ثابتة (عرض خلية 210/320، ارتفاع 120)
- **معاينة التصميم المرتبط** `_build_design_preview`: تقرأ عناصر التصميم (username, password, serial_number `design_el_serial_number`, batch_number بنمط `{batch_number}`, print_date بنمط `{print_date}`, sale_point, logo, QR من `build_hotspot_login_url` + مكتبة qrcode، info_table، خلفية base64، لون افتراضي `#000000`)، مقياس mm→px تكيفي (`_PREVIEW_SCALE`، مساحة 920×560)، وسحب المواضع يحفظ في `layout`
- قالب رقم الدفعة يُطبَّع: `{batch_number}` / `{batch_id}` / `{batch_db_id}` مع بادئة `: {batch_number}`

**ب. حوار فحص الكرت** (`dialogs_card_inspection` + `infra_mikrotik_card_inspection` — 17 مفتاحاً): `card_inspection_title` «فحص كرت»، `card_inspection_prompt`، حقل `card_inspection_card_number` «اسم المستخدم / التسلسل»، تحقق `card_inspection_number_required`، حالة تحميل `card_inspection_loading`، حالة `card_inspection_online` «متصل الآن»، عناوين الاستخدام `card_inspection_addresses ({count})`، بيانات الأرشيف `card_inspection_archive_title`، قيم غير متاحة/غير محدود (`card_inspection_unavailable` / `card_inspection_unlimited`)، أزرار `card_inspection_copy_customer` و`card_inspection_again`

**ج. معاينة تصاميم الكروت** (`views_card_designs` — 62 مفتاحاً): محرر قالب (dict بالملليمتر لـ PDF عبر ReportLab) مع معاينة حية Stack، سحب عناصر، منتقي تصاميم بنمط منتقي الباقات (`_DesignSelectionField`)، مقاسات A4 تلقائية (`a4_auto_fit`)، منتقيات لون لكل عنصر، وسائط logo/background بـ base64 مع ضبط حجم/موضع، وربط بباقات UM (`design_link_usermanager_plan`)

---

## 4) شاشة الباقات — `views/plans.py`

`build_plans_view(ctrl)` → `loading_data` → `_build_plans_loaded_view` (27 مفتاحاً). ثلاثة سياقات مثبتة عبر `_resolve_plans_refresh_attr`: الشاشة الرئيسية (`_manage_plans_page_index`)، تبويب الهوتسبوت (`_hotspot_manage_plans_refresh`)، تبويب اليوزرمنجر (`_um_manage_plans_refresh`).

**الشريط العلوي:** تحديث `refresh` + إضافة `plans.add` (`add_plan`) + إدارة `plans.manage` + استيراد `plans_import_hotspot` / `plans_import_usermanager` مع سلسلة تغذية راجعة كاملة: `_loading` → `_success` / `_failed` / `_empty` / `_no_changes` / `_result`، ونقطة اتصال `connecting_to` مع تحقق `err_select_router_first` / `err_router_not_found`

**بطاقة الباقة** (`plan_card`):
- الاسم + شريط نمط المصادقة: `plan_mode_hotspot` / `plan_mode_usermanager` / `plan_mode_external`
- شرائح القيم: `plans_table_time` (قيمة + وحدة من `plan_unit_days/hours/weeks/months`)، `plans_table_validity`، `plans_table_download` (`plan_unit_mb/gb`)، `plan_price` → `plans_table_price` (سعر البيع/القالب)، `plans_table_linked_cards` (عدد الكروت المرتبطة)، وقالب الطباعة `hotspot_print_template` بأيقونة `PALETTE` مع اسم التصميم المرتبط
- أزرار: تعديل (`EDIT`/`EDIT_OUTLINED`) عبر `open_plan_dialog`، حذف (`DELETE` `RED_500`) بحوار تأكيد `plan_delete_confirm` + تحذير الكروت المرتبطة `plans_table_linked_cards` + تنبيه UM `plan_um_change_notice_delete`، مع تحقق `err_select_plan_first` / `err_plan_not_found`
- الفراغ: `plans_empty`، والترقيم عبر `build_pagination_row`

---

## 5) نتيجة التحقق — مطابقة النصوص مع Kotlin

فحصتُ **258 مفتاح i18n حقيقي** (استخراج من تعليمات `ctrl.t(...)` في البايت كود) عبر 18 وحدة للشاشات الثلاث وما يتفرع منها:

| الوحدة | المفاتيح | التغطية في كتالوج CSV | التغطية في Strings.kt |
|---|---|---|---|
| hotspot_add_cards_view | 4 | 4/4 | 4/4 |
| hotspot_add_cards_plan_options_form | 45 | 45/45 | 45/45 |
| hotspot_add_cards_register_box | 6 | 6/6 | 6/6 |
| hotspot_add_cards_print_box | 75 | 75/75 | 75/75 |
| hotspot_add_cards_recent_batches_table | 8 | 8/8 | 8/8 |
| hotspot_add_cards_template_preview | 9 | 9/9 | 9/9 |
| usermanager_add_cards_view | 6 | 6/6 | 6/6 |
| usermanager_add_cards_plan_options_form | 48 | 48/48 | 48/48 |
| usermanager_add_cards_print_box | 87 | 87/87 | 87/87 |
| usermanager_add_cards_recent_batches_table | 8 | 8/8 | 8/8 |
| views_plans | 27 | 27/27 | 27/27 |
| views_card_designs | 62 | 62/62 | 62/62 |
| dialogs_create_batch | 20 | 20/20 | 20/20 |
| dialogs_card_inspection | 17 | 17/17 | 17/17 |
| (وحدات الجذر والتبويبات والحاويات) | 0 مفاتيح نصية | — | — |

**النتائج:**
1. **0 مفتاح مفقود من كتالوج CSV** — الاستخراج النصي السابق (3322 نصاً) يغطي هذه الشاشات بالكامل
2. **26 مفتاحاً كانت ناقصة في `Strings.kt` وأُضيفت** (912 سلسلة الآن): مفاتيح فحص الكرت الـ15 (`card_inspection_*`) + `border_color` / `border_width` / `create_batch` / `decrease` / `err_number_invalid` / `increase` / `new` / `preview` / `provision` / `render_pdf_failed` / `working`
3. أثناء العمل اكتُشف أن إعادة توليد `Strings.kt` بالمولّد القديم كانت ستفقد ~340 سلسلة من الطبقة الغنية (886) — **استُعيدت النسخة الكاملة** وأعيد بناء المولّد (`scripts/gen_strings_kt.py`) ليشتق منها ويضيف مفاتيح البايت كود المتحقق منها، وأُعيد التحقق: **0 مفقود**
4. حوارات نقاط بيع البقالة وحوار تأكيد بيع البقالات تستخدم نصوصاً عربية مضمنة في الكود نفسه (وليست من الكتالوج): «تعديل نقطة البيع»، «تعذر اختيار نقطة البيع. راجع ربط البقالة وصلاحية الحساب.»، « · يسجل عليه تلقائيًا» — هذه **يجب نسخها حرفياً** في Kotlin عند بناء تلك الحوارات

**الخلاصة:** البنية والحقول والحوارات والمفاتيح أعلاه هي المرجع الرسمي لبناء شاشات Kotlin — أي شاشة تُبنى يجب أن تطابق ما في هذا التقرير حرفياً (الأسماء، الترتيب، الأيقونات، رسائل الحالة).
