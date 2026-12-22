package com.alqursan.mkcards.i18n

// ============================================================
// نصوص الواجهة المستخرجة حرفياً من كتالوج i18n الداخلي لتطبيق
// MKCards v2.0.1 (build 26111103) بعد فك التشفير — 3322 نصاً
// الكتالوج الكامل: aali/MKCards_v2.0.1_كتالوج_النصوص.csv
// + مفاتيح متحقق منها مباشرة من بايت كود الشاشات (verify_keys2)
// ============================================================
object MkStrings {
    const val APP_NAME = "MKCards"

    // ---- app ----
    const val appExitConfirmNote = "تأكد من اكتمال عملك الحالي قبل إغلاق التطبيق." // app_exit_confirm_note
    const val appExitConfirmPrompt = "هل تريد إغلاق البرنامج؟" // app_exit_confirm_prompt
    const val appExitConfirmSubtitle = "سيتم إغلاق التطبيق بعد إنهاء الجلسة الحالية." // app_exit_confirm_subtitle
    const val appExitConfirmTitle = "تأكيد الإغلاق" // app_exit_confirm_title
    const val appTitle = "MKCards" // app_title
    const val appUpdateAndroidDownloadHint = "سينزّل MKCards التحديث ويتحقق منه، ثم يفتح نافذة تأكيد التثبيت التابعة لنظام Android." // app_update_android_download_hint
    const val appUpdateAvailableMessage = "أصبح إصدار أحدث من MKCards جاهزًا للتنزيل." // app_update_available_message
    const val appUpdateAvailableTitle = "يتوفر تحديث جديد" // app_update_available_title
    const val appUpdateDeferredMessage = "يتوفر الإصدار {version}. يمكنك التحديث متى أردت." // app_update_deferred_message
    const val appUpdateDownload = "تنزيل التحديث" // app_update_download
    const val appUpdateDownloadFailed = "تعذر تنزيل التحديث أو فتحه. تحقق من الاتصال ثم أعد المحاولة." // app_update_download_failed
    const val appUpdateDownloadHint = "سيُفتح رابط التنزيل الرسمي، ولن يثبّت MKCards أي تحديث بصمت." // app_update_download_hint
    const val appUpdateDownloadSize = "{downloaded} من {total}" // app_update_download_size
    const val appUpdateDownloadSizeUnknown = "جارٍ الحساب…" // app_update_download_size_unknown
    const val appUpdateDownloadingMessage = "يتم تنزيل الإصدار {version} والتحقق منه. أبقِ MKCards مفتوحًا." // app_update_downloading_message
    const val appUpdateDownloadingTitle = "جارٍ تنزيل التحديث" // app_update_downloading_title
    const val appUpdateInstallPermissionRequired = "اسمح بالتثبيت من MKCards ثم ارجع؛ ستُفتح نافذة تحديث Android تلقائيًا." // app_update_install_permission_required
    const val appUpdateInstallerOpened = "التحديث جاهز. أكّد التحديث في نافذة Android." // app_update_installer_opened
    const val appUpdateIntegrityFailed = "تعذر التحقق من سلامة التحديث الذي تم تنزيله، ولم يتم تثبيت أي شيء." // app_update_integrity_failed
    const val appUpdateLater = "ذكّرني لاحقًا" // app_update_later
    const val appUpdateNotesTitle = "الجديد في هذا الإصدار" // app_update_notes_title
    const val appUpdateOpenFailed = "تعذر فتح رابط التحديث الرسمي." // app_update_open_failed
    const val appUpdateRequired = "إصدار التطبيق الحالي قديم أو غير مسموح. يرجى تحديث تطبيق العميل ثم إعادة المحاولة." // app_update_required
    const val appUpdateRequiredBadge = "هذا التحديث إلزامي" // app_update_required_badge
    const val appUpdateRequiredMessage = "ثبّت الإصدار الأحدث لمتابعة استخدام MKCards بأمان." // app_update_required_message
    const val appUpdateRequiredTitle = "التحديث مطلوب" // app_update_required_title
    const val appUpdateVersionLine = "الإصدار الحالي: {current}  •  الأحدث: {latest}" // app_update_version_line
    const val appUpdateViewAction = "تحديث التطبيق" // app_update_view_action
    const val appUpdateWindowsDownloadHint = "سينزّل MKCards التحديث ويتحقق منه، ثم يغلق بأمان ويثبّت الإصدار الجديد ويعيد فتحه تلقائيًا. قد يعرض Windows تأكيد الحماية." // app_update_windows_download_hint

    // ---- login ----
    const val loginBtn = "تسجيل الدخول" // login_btn
    const val loginDomain = "الرابط" // login_domain
    const val loginFastLogin = "دخول سريع (تخطي اختبار الاتصال)" // login_fast_login
    const val loginFastSync = "مزامنة ب (تجاهل الجلسات والمبيعات)" // login_fast_sync
    const val loginIp = "العنوان" // login_ip
    const val loginLoadSessions = "تحميل الجلسات (الراوترات المسجّلة)" // login_load_sessions
    const val loginOptions = "خيارات الدخول" // login_options
    const val loginPassword = "كلمة المرور" // login_password
    const val loginPort = "بورت" // login_port
    const val loginRadiusHost = "عنوان RADIUS (اختياري)" // login_radius_host
    const val loginRadiusSecret = "سر RADIUS (اختياري)" // login_radius_secret
    const val loginRememberPassword = "تذكر كلمة المرور (سيتم حفظها كنص)" // login_remember_password
    const val loginRestoreLocalBackup = "استرجاع البيانات المحلية السابقة" // login_restore_local_backup
    const val loginRestoreLocalBackupHint = "استخدم هذا الخيار بعد إعادة تثبيت التطبيق إذا كنت قد حفظت نسخة محلية مشفرة على هاتفك سابقًا." // login_restore_local_backup_hint
    const val loginRouterName = "اسم الراوتر (اختياري)" // login_router_name
    const val loginSyncBackupDb = "المزامنة بعمل نسخة لقاعدة البيانات" // login_sync_backup_db
    const val loginSyncDb = "دخول بعمل مزامنه لقاعدة البيانات" // login_sync_db
    const val loginTabCredentials = "بيانات الدخول" // login_tab_credentials
    const val loginTabSaved = "الراوترات المسجّلة" // login_tab_saved
    const val loginTitle = "تسجيل الدخول / الاتصال" // login_title
    const val loginUsername = "اسم المستخدم" // login_username

    // ---- nav ----
    const val navAccounting = "الحسابات المالية" // nav_accounting
    const val navActivesHotspot = "الاكتف والهوتسبوت" // nav_actives_hotspot
    const val navBatches = "الدفعات" // nav_batches
    const val navCardDesigns = "تصاميم الكروت" // nav_card_designs
    const val navDashboard = "لوحة المعلومات" // nav_dashboard
    const val navExpenses = "المصروفات" // nav_expenses
    const val navHotspotSystem = "نظام الهوتسبوت" // nav_hotspot_system
    const val navPlans = "الباقات" // nav_plans
    const val navProfile = "الملف الشخصي" // nav_profile
    const val navRouters = "الراوترات" // nav_routers
    const val navSettingsMaintenance = "الاعدادات والصيانة" // nav_settings_maintenance
    const val navSubscriptions = "الاشتراكات" // nav_subscriptions
    const val navUsermanagerSystem = "نظام اليوزرمنجر" // nav_usermanager_system

    // ---- dashboard ----
    const val dashboardActiveUsers = "المستخدمون النشطون" // dashboard_active_users
    const val dashboardBackupsSettings = "النسخ الاحتياطي والإعدادات" // dashboard_backups_settings
    const val dashboardBatchCards = "{count} كرت" // dashboard_batch_cards
    const val dashboardBatchPrefix = "البادئة" // dashboard_batch_prefix
    const val dashboardCardTotal = "الكروت المولدة" // dashboard_card_total
    const val dashboardCardsLast30Days = "الكروت خلال 30 يوماً" // dashboard_cards_last_30_days
    const val dashboardCardsRemaining = "الكروت المتبقية" // dashboard_cards_remaining
    const val dashboardCardsSold = "الكروت المباعة" // dashboard_cards_sold
    const val dashboardCurrentSystem = "النظام الحالي" // dashboard_current_system
    const val dashboardDataReady = "جاهزة" // dashboard_data_ready
    const val dashboardDataStatus = "حالة البيانات" // dashboard_data_status
    const val dashboardHost = "العنوان" // dashboard_host
    const val dashboardHotspotCards = "كروت الهوتسبوت" // dashboard_hotspot_cards
    const val dashboardIdentity = "اسم الراوتر" // dashboard_identity
    const val dashboardLastUpdate = "آخر تحديث" // dashboard_last_update
    const val dashboardManageRouters = "إدارة الراوترات" // dashboard_manage_routers
    const val dashboardMemory = "الذاكرة" // dashboard_memory
    const val dashboardNoRecentBatches = "لا توجد دفعات حديثة بعد." // dashboard_no_recent_batches
    const val dashboardOverviewTitle = "نظرة عامة" // dashboard_overview_title
    const val dashboardPlanCount = "الباقات" // dashboard_plan_count
    const val dashboardPlanMix = "الباقات حسب النظام" // dashboard_plan_mix
    const val dashboardQuickActions = "إجراءات سريعة" // dashboard_quick_actions
    const val dashboardRecentActivity = "النشاط الحديث" // dashboard_recent_activity
    const val dashboardRecentActivitySubtitle = "آخر الدفعات المولدة ضمن النطاق الحالي." // dashboard_recent_activity_subtitle
    const val dashboardRouterCount = "الراوترات" // dashboard_router_count
    const val dashboardRouterHealth = "حالة الراوتر" // dashboard_router_health
    const val dashboardRouterStatus = "الحالة" // dashboard_router_status
    const val dashboardSelectedRouter = "الراوتر المحدد" // dashboard_selected_router
    const val dashboardServiceCatalog = "الخدمات" // dashboard_service_catalog
    const val dashboardServiceSubtitle = "افتح الوحدات الأساسية مباشرة من هنا." // dashboard_service_subtitle
    const val dashboardSubtitle = "إدارة الراوترات والباقات والكروت من مكان واحد." // dashboard_subtitle
    const val dashboardTemperatureCoolingWarning = "يفضل تشغيل مروحة لتبريد الراوتر" // dashboard_temperature_cooling_warning
    const val dashboardTitle = "لوحة المعلومات" // dashboard_title
    const val dashboardUptime = "مدة التشغيل" // dashboard_uptime
    const val dashboardUsermanagerCards = "كروت يوزرمنجر" // dashboard_usermanager_cards

    // ---- add ----
    const val addCardsChooseCardFormat = "اختر صنف الكرت" // add_cards_choose_card_format
    const val addCardsChoosePasswordPattern = "اختر نمط المرور" // add_cards_choose_password_pattern
    const val addCardsChooseSalePoint = "اختر نقطة البيع" // add_cards_choose_sale_point
    const val addCardsChooseUsermanagerPlans = "اختر باقات اليوزرمنجر" // add_cards_choose_usermanager_plans
    const val addCardsChooseUsernamePattern = "اختر نمط الاسم" // add_cards_choose_username_pattern
    const val addModeLocalOnly = "توليد محلي دون إضافة للمايكروتك" // add_mode_local_only
    const val addModeLocalOnlyFreeUnavailable = "هذه الميزة غير متاحة بالوضع المجاني." // add_mode_local_only_free_unavailable
    const val addModeMikrotik = "توليد وإضافة للمايكروتك" // add_mode_mikrotik
    const val addModePrompt = "هل تريد توليدها محليًا للتفعيل لاحقًا، أم توليدها وإضافتها إلى المايكروتك الآن؟" // add_mode_prompt
    const val addModeTitle = "اختر طريقة إنشاء الدفعة" // add_mode_title

    // ---- hotspot ----
    const val hotspotTabAccounting = "حسابات الهوتسبوت" // hotspot_tab_accounting
    const val hotspotTabAddCards = "إضافة كروت" // hotspot_tab_add_cards
    const val hotspotTabManageCards = "إدارة الكروت" // hotspot_tab_manage_cards
    const val hotspotTabManagePlans = "إدارة الباقات" // hotspot_tab_manage_plans
    const val hotspotTabPages = "صفحة الدخول" // hotspot_tab_pages
    const val hotspotTabReports = "تقارير الهوتسبوت" // hotspot_tab_reports
    const val hotspotAddBtn = "اضافة +" // hotspot_add_btn
    const val hotspotAddCardsTipProvision = "بعد إنشاء الدفعة سيقوم البرنامج بإضافة مستخدمي Hotspot للراوتر تلقائياً." // hotspot_add_cards_tip_provision
    const val hotspotPrintDefault = "طباعة افتراضية" // hotspot_print_default
    const val hotspotPrintImport = "طباعة سريعة اكثر من 5000 كرت عبر ملف استيراد" // hotspot_print_import
    const val hotspotPrintSequential = "طباعة بشكل متسلسل واحد تلو الاخر" // hotspot_print_sequential
    const val hotspotPrintSingle = "طباعة كرت واحد" // hotspot_print_single
    const val hotspotPrintTemplate = "قالب الطباعة" // hotspot_print_template
    const val hotspotRecentPrintsTitle = "آخر دفعات الهوتسبوت" // hotspot_recent_prints_title
    const val hotspotCardEnd = "نهاية الكرت" // hotspot_card_end
    const val hotspotCardFormat = "صنف الكرت" // hotspot_card_format
    const val hotspotCardStart = "بداية الكرت" // hotspot_card_start
    const val hotspotCardsCount = "عدد الكروت" // hotspot_cards_count
    const val hotspotLetterCase = "حالة الحروف" // hotspot_letter_case
    const val hotspotLetterCaseLower = "سمول (abc)" // hotspot_letter_case_lower
    const val hotspotLetterCaseUpper = "كبتل (ABC)" // hotspot_letter_case_upper
    const val hotspotCharsetAlnum = "حروف وأرقام" // hotspot_charset_alnum
    const val hotspotCharsetDigits = "ارقام فقط" // hotspot_charset_digits
    const val hotspotCharsetLetters = "حروف فقط" // hotspot_charset_letters
    const val hotspotTemplateNetwork = "شبكة ماكس اللاسلكية" // hotspot_template_network
    const val hotspotTemplatePrice = "السعر" // hotspot_template_price
    const val hotspotTemplateSupport = "للتواصل والاستفسار الاتصال على" // hotspot_template_support
    const val hotspotTemplateTime = "الوقت" // hotspot_template_time
    const val hotspotTemplateTitle = "قالب الطباعة" // hotspot_template_title
    const val hotspotTemplateUsername = "اسم الدخول" // hotspot_template_username
    const val hotspotTemplateValueDemo = "########" // hotspot_template_value_demo
    const val hotspotPagesBinary = "ملف ثنائي" // hotspot_pages_binary
    const val hotspotPagesBinaryNotice = "هذا ملف ثنائي مثل صورة أو خط. سيُضمَّن دون تغيير عند نشر إصدار الصفحة الجديد." // hotspot_pages_binary_notice
    const val hotspotPagesBuildingPreview = "جارٍ تجهيز معاينة محلية آمنة..." // hotspot_pages_building_preview
    const val hotspotPagesChangesCount = "الملفات المحفوظة والجاهزة للنشر: {count}" // hotspot_pages_changes_count
    const val hotspotPagesCount = "عدد الصفحات" // hotspot_pages_count
    const val hotspotPagesCurrentFileUnsaved = "يوجد تغيير غير محفوظ في الملف الحالي · الملفات المحفوظة والجاهزة للنشر: {count}" // hotspot_pages_current_file_unsaved
    const val hotspotPagesFetch = "جلب الصفحة الحالية" // hotspot_pages_fetch
    const val hotspotPagesFetched = "تم جلب {count} ملفاً من {directory}." // hotspot_pages_fetched
    const val hotspotPagesFetching = "جارٍ تنزيل ملفات الصفحة الحالية من المايكروتك..." // hotspot_pages_fetching
    const val hotspotPagesFile = "ملف الصفحة" // hotspot_pages_file
    const val hotspotPagesFileChangeSaved = "تم حفظ تغيير الملف وأصبح جاهزاً للنشر." // hotspot_pages_file_change_saved
    const val hotspotPagesFileInfo = "الحجم: {size} · الترميز/النوع: {encoding}" // hotspot_pages_file_info
    const val hotspotPagesLoadingProfiles = "جارٍ تحديد صفحة دخول الهوتسبوت الحالية..." // hotspot_pages_loading_profiles
    const val hotspotPagesNoChanges = "لا توجد تغييرات محفوظة وجاهزة للنشر." // hotspot_pages_no_changes
    const val hotspotPagesNoFileSelected = "لم يتم اختيار ملف" // hotspot_pages_no_file_selected
    const val hotspotPagesNoPreviousVersion = "لا يوجد إصدار سابق نشره MKCards لهذا البروفايل النشط." // hotspot_pages_no_previous_version
    const val hotspotPagesPreview = "معاينة" // hotspot_pages_preview
    const val hotspotPagesPreviewOpened = "تم فتح المعاينة في المتصفح." // hotspot_pages_preview_opened
    const val hotspotPagesProfilesEmpty = "لم يتم العثور على صفحة دخول هوتسبوت حالية." // hotspot_pages_profiles_empty
    const val hotspotPagesProfilesLoaded = "صفحة دخول الهوتسبوت الحالية جاهزة للجلب." // hotspot_pages_profiles_loaded
    const val hotspotPagesPublish = "نشر إصدار جديد" // hotspot_pages_publish
    const val hotspotPagesPublishConfirm = "سيتم تضمين {count} ملفاً معدلاً داخل مجلد صفحة جديد وكامل. لن يتم تعديل المجلد الحالي أو حذفه." // hotspot_pages_publish_confirm
    const val hotspotPagesPublishConfirmTitle = "نشر إصدار جديد للصفحة؟" // hotspot_pages_publish_confirm_title
    const val hotspotPagesPublished = "تم تفعيل الصفحة الجديدة في {directory}." // hotspot_pages_published
    const val hotspotPagesPublishedStatus = "الصفحة السابقة: {previous} · الصفحة النشطة: {current}" // hotspot_pages_published_status
    const val hotspotPagesPublishing = "جارٍ رفع الصفحة كاملة داخل مجلد جديد ثم تحويل Server Profile إليها..." // hotspot_pages_publishing
    const val hotspotPagesReplaceChooseArchive = "اختيار ZIP أو RAR" // hotspot_pages_replace_choose_archive
    const val hotspotPagesReplaceChooseFolder = "اختيار مجلد الصفحة" // hotspot_pages_replace_choose_folder
    const val hotspotPagesReplaceConfirm = "سيتم رفع الصفحة المكوّنة من {count} ملفاً بالكامل، ثم تبديل الصفحة النشطة في {directory} إليها. لن تُحذف الصفحة الحالية ويمكن إرجاعها من زر «الصفحة السابقة»." // hotspot_pages_replace_confirm
    const val hotspotPagesReplaceConfirmTitle = "استبدال صفحة الدخول النشطة؟" // hotspot_pages_replace_confirm_title
    const val hotspotPagesReplaceCurrentFound = "الصفحة النشطة حالياً هي {directory}." // hotspot_pages_replace_current_found
    const val hotspotPagesReplaceLocatingCurrent = "جارٍ تحديد صفحة دخول الهوتسبوت النشطة..." // hotspot_pages_replace_locating_current
    const val hotspotPagesReplaceMoreFiles = "و{count} ملفاً إضافياً..." // hotspot_pages_replace_more_files
    const val hotspotPagesReplaceNoSource = "لم يتم اختيار صفحة جديدة" // hotspot_pages_replace_no_source
    const val hotspotPagesReplacePreparing = "جارٍ فحص ملفات الصفحة المختارة وتجهيزها..." // hotspot_pages_replace_preparing
    const val hotspotPagesReplaceReady = "الصفحة الجديدة سليمة وجاهزة للرفع." // hotspot_pages_replace_ready
    const val hotspotPagesReplaceReadySummary = "{count} ملفاً · الحجم الإجمالي {size} · تم العثور على login.html في الجذر" // hotspot_pages_replace_ready_summary
    const val hotspotPagesReplaceSourceExplanation = "من الهاتف أو اللابتوب اختر ملف ZIP أو RAR يحتوي على login.html وجميع مجلدات CSS وJavaScript والصور والخطوط. وفي نسخة سطح المكتب يمكنك اختيار مجلد الصفحة مباشرة." // hotspot_pages_replace_source_explanation
    const val hotspotPagesReplaceSourceHint = "اختر ملف ZIP أو RAR أو مجلد الصفحة للتحقق من ملفاته قبل الرفع." // hotspot_pages_replace_source_hint
    const val hotspotPagesReplaceSourceTitle = "ملفات الصفحة الجديدة" // hotspot_pages_replace_source_title
    const val hotspotPagesReplaceSubtitle = "اختر صفحة كاملة من هذا الجهاز؛ يرفعها MKCards إلى مجلد جديد ولا يفعّلها إلا بعد اكتمال نقل جميع الملفات بنجاح." // hotspot_pages_replace_subtitle
    const val hotspotPagesReplaceTitle = "تغيير صفحة الدخول" // hotspot_pages_replace_title
    const val hotspotPagesReplaceUpload = "رفع وتفعيل" // hotspot_pages_replace_upload
    const val hotspotPagesReplaceUploaded = "تم تفعيل الصفحة الجديدة في {directory}." // hotspot_pages_replace_uploaded
    const val hotspotPagesReplaceUploadedStatus = "اكتمل التغيير · الصفحة السابقة: {previous} · الصفحة النشطة: {current}" // hotspot_pages_replace_uploaded_status
    const val hotspotPagesReplaceUploading = "جارٍ رفع جميع ملفات الصفحة الجديدة ثم تبديل الصفحة النشطة..." // hotspot_pages_replace_uploading
    const val hotspotPagesResetAll = "تراجع عن الكل" // hotspot_pages_reset_all
    const val hotspotPagesRollback = "الصفحة السابقة" // hotspot_pages_rollback
    const val hotspotPagesRollbackConfirm = "سيعود Server Profile إلى {directory}. لن تُحذف ملفات الصفحة الحالية أو السابقة." // hotspot_pages_rollback_confirm
    const val hotspotPagesRollbackConfirmTitle = "الرجوع إلى الصفحة السابقة؟" // hotspot_pages_rollback_confirm_title
    const val hotspotPagesRollbackTo = "إرجاع Server Profile إلى {directory}" // hotspot_pages_rollback_to
    const val hotspotPagesRolledBack = "تم تفعيل الصفحة السابقة مجدداً في {directory}." // hotspot_pages_rolled_back
    const val hotspotPagesRollingBack = "جارٍ إرجاع Server Profile إلى الصفحة السابقة..." // hotspot_pages_rolling_back
    const val hotspotPagesSaveChange = "حفظ التغيير" // hotspot_pages_save_change
    const val hotspotPagesSavePendingChanges = "احفظ جميع الملفات المعدلة قبل المعاينة أو النشر." // hotspot_pages_save_pending_changes
    const val hotspotPagesSelectProfile = "لا توجد صفحة دخول هوتسبوت حالية متاحة." // hotspot_pages_select_profile
    const val hotspotPagesSubtitle = "اجلب صفحة دخول الهوتسبوت الحالية وعدّلها وعاينها، ثم انشرها كإصدار مستقل دون الكتابة فوق الصفحة الحالية." // hotspot_pages_subtitle
    const val hotspotPagesTabEditCurrent = "تعديل الحالي" // hotspot_pages_tab_edit_current
    const val hotspotPagesTabReplace = "تغيير جديد" // hotspot_pages_tab_replace
    const val hotspotPagesTitle = "صفحة تسجيل دخول الهوتسبوت" // hotspot_pages_title
    const val hotspotPagesUndoFile = "تراجع عن الملف" // hotspot_pages_undo_file
    const val hotspotPagesUnsavedFiles = "ملفات غير محفوظة: {unsaved} · ملفات محفوظة وجاهزة للنشر: {saved}" // hotspot_pages_unsaved_files
    const val hotspotPagesWalletAddFeature = "إضافة الميزة" // hotspot_pages_wallet_add_feature
    const val hotspotPagesWalletAnalyzing = "جارٍ تحليل ملفات الصفحة وتحديد واجهة تسجيل الدخول…" // hotspot_pages_wallet_analyzing
    const val hotspotPagesWalletChooseExplanation = "اختر نافذة منبثقة تعرض كود شبكتك، أو صورة إعلان يدمجها النظام داخل صفحة الدخول." // hotspot_pages_wallet_choose_explanation
    const val hotspotPagesWalletChooseImage = "اختيار الصورة" // hotspot_pages_wallet_choose_image
    const val hotspotPagesWalletChooseTitle = "كيف تريد إظهار ميزة البيع عبر المحافظ؟" // hotspot_pages_wallet_choose_title
    const val hotspotPagesWalletFeature = "ميزة البيع عبر المحافظ" // hotspot_pages_wallet_feature
    const val hotspotPagesWalletFeatureHint = "إضافة انبثاق البيع عبر المحافظ إلى واجهة تسجيل الدخول الحالية" // hotspot_pages_wallet_feature_hint
    const val hotspotPagesWalletFetchFirst = "اجلب الصفحة الحالية أولاً لإضافة ميزة البيع عبر المحافظ." // hotspot_pages_wallet_fetch_first
    const val hotspotPagesWalletImageExplanation = "اختر صورة الإعلان التي ستُضاف إلى صفحة الدخول. إن لم يكن لديك بعد كود شبكة خاص بك اضغط على زر «كود الشبكة» للحصول عليه." // hotspot_pages_wallet_image_explanation
    const val hotspotPagesWalletImageInserted = "تم وضع صورة البيع عبر المحافظ فوق حقل الدخول وحفظها للمعاينة والنشر." // hotspot_pages_wallet_image_inserted
    const val hotspotPagesWalletImageOption = "صورة" // hotspot_pages_wallet_image_option
    const val hotspotPagesWalletImageTitle = "صورة البيع عبر المحافظ" // hotspot_pages_wallet_image_title
    const val hotspotPagesWalletImageUpdated = "تم العثور على صورة الإعلان الحالية وتحديث مسارها وحفظ التغيير للمعاينة والنشر." // hotspot_pages_wallet_image_updated
    const val hotspotPagesWalletLoginDetected = "تم تحديد واجهة تسجيل الدخول داخل الملف {file}." // hotspot_pages_wallet_login_detected
    const val hotspotPagesWalletNetworkCode = "كود الشبكة" // hotspot_pages_wallet_network_code
    const val hotspotPagesWalletNetworkCodeButton = "كود الشبكة" // hotspot_pages_wallet_network_code_button
    const val hotspotPagesWalletNetworkCodeButtonHint = "فتح صفحة الحصول على كود الشبكة المحددة من السيرفر" // hotspot_pages_wallet_network_code_button_hint
    const val hotspotPagesWalletNetworkCodeHint = "حروف أو أرقام أو شرطة دون مسافات" // hotspot_pages_wallet_network_code_hint
    const val hotspotPagesWalletNetworkCodeInvalid = "أدخل كود شبكة صحيحاً دون مسافات." // hotspot_pages_wallet_network_code_invalid
    const val hotspotPagesWalletNetworkCodeLinkUnavailable = "لم يتم تحديد رابط الحصول على كود الشبكة من السيرفر بعد." // hotspot_pages_wallet_network_code_link_unavailable
    const val hotspotPagesWalletPopupAdded = "تمت إضافة انبثاق MkCards للبيع عبر المحافظ إلى ملف واجهة الدخول المكتشف وحفظه للمعاينة والنشر." // hotspot_pages_wallet_popup_added
    const val hotspotPagesWalletPopupExplanation = "اكتب كود شبكتك. سيضيف النظام أداة عائمة وقابلة للسحب إلى صفحة الدخول ليتمكن العميل من نسخ الكود عند الشراء عبر محفظته. إن لم يكن لديك كود شبكة بعد، استخدم زر «كود الشبكة» للحصول عليه." // hotspot_pages_wallet_popup_explanation
    const val hotspotPagesWalletPopupOption = "انبثاق" // hotspot_pages_wallet_popup_option
    const val hotspotPagesWalletPopupTitle = "إضافة انبثاق MkCards للبيع عبر المحافظ" // hotspot_pages_wallet_popup_title
    const val hotspotPagesWorkspaceRestored = "تمت استعادة ملفات الصفحة الحالية وجلسة التعديل." // hotspot_pages_workspace_restored
    const val hotspotRecordExistingBatch = "التسجيل إلى دفعة سابقة برقم" // hotspot_record_existing_batch
    const val hotspotRecordNewBatch = "تسجيل عملية الإضافة كدفعة جديدة" // hotspot_record_new_batch
    const val hotspotNote = "ملاحظة" // hotspot_note
    const val hotspotOpenOutputDir = "فتح مجلد الإخراج" // hotspot_open_output_dir
    const val hotspotLocalPlansLabel = "باقات هوتسبوت المحلية" // hotspot_local_plans_label
    const val hotspotAccountingColPlan = "باقة الهوتسبوت" // hotspot_accounting_col_plan
    const val hotspotAccountingCommission = "إجمالي العمولة" // hotspot_accounting_commission
    const val hotspotAccountingDetailsSubtitle = "التوزيع المالي على {count} من باقات الهوتسبوت." // hotspot_accounting_details_subtitle
    const val hotspotAccountingDetailsTitle = "تفاصيل الباقات" // hotspot_accounting_details_title
    const val hotspotAccountingEstimatedProfit = "الربح التقديري" // hotspot_accounting_estimated_profit
    const val hotspotAccountingEstimatedSales = "المبيعات التقديرية" // hotspot_accounting_estimated_sales
    const val hotspotAccountingExpiredCards = "المنتهية" // hotspot_accounting_expired_cards
    const val hotspotAccountingHorizontalHint = "اسحب الجدول أفقياً لعرض جميع تفاصيل الباقات." // hotspot_accounting_horizontal_hint
    const val hotspotAccountingInventoryValue = "قيمة المخزون" // hotspot_accounting_inventory_value
    const val hotspotAccountingLoadFailedHint = "بيانات حسابات الهوتسبوت مشغولة الآن. اضغط تحديث للمحاولة مرة أخرى." // hotspot_accounting_load_failed_hint
    const val hotspotAccountingNoData = "لا توجد كروت هوتسبوت محلية لهذا الراوتر." // hotspot_accounting_no_data
    const val hotspotAccountingNoDataHint = "عدّل الفلاتر أو زامن مستخدمي الهوتسبوت لتحديث البيانات المحلية." // hotspot_accounting_no_data_hint
    const val hotspotAccountingSort = "الترتيب حسب" // hotspot_accounting_sort
    const val hotspotAccountingStrategyFirstUse = "عند أول استخدام" // hotspot_accounting_strategy_first_use
    const val hotspotAccountingStrategyGeneration = "عند الإنشاء" // hotspot_accounting_strategy_generation
    const val hotspotAccountingStrategyNote = "القيم تقديرية ومن بيانات الهوتسبوت المحلية فقط. الاحتساب عند أول استخدام يعتمد على الاستهلاك المتزامن، وعند الإنشاء يحتسب جميع الكروت المولدة." // hotspot_accounting_strategy_note
    const val hotspotAccountingStrategyTitle = "طريقة احتساب المبيعات" // hotspot_accounting_strategy_title
    const val hotspotAccountingSubtitle = "ملخص مالي تقديري وواضح لكروت الهوتسبوت المحلية في الراوتر المحدد." // hotspot_accounting_subtitle
    const val hotspotAccountingSyncConfirmPrompt = "سيتم الاتصال بالراوتر المحدد وتحديث بيانات حسابات الهوتسبوت. هل تريد المتابعة؟" // hotspot_accounting_sync_confirm_prompt
    const val hotspotAccountingTitle = "حسابات الهوتسبوت" // hotspot_accounting_title
    const val hotspotAccountingTotalCards = "الكروت" // hotspot_accounting_total_cards
    const val hotspotAccountingUnpriced = "باقات بدون سعر: {count}." // hotspot_accounting_unpriced
    const val hotspotAccountingUnusedCards = "غير المستخدمة" // hotspot_accounting_unused_cards
    const val hotspotAccountingUsedCards = "المستخدمة" // hotspot_accounting_used_cards
    const val hotspotCreateBatchConfirmPrompt = "راجع تفاصيل باقة Hotspot والكروت. عند التأكيد سيتم إنشاء الدفعة وتفعيلها على الراوتر." // hotspot_create_batch_confirm_prompt
    const val hotspotFtpDataConnectionFailed = "تعذر فتح قناة نقل ملفات FTP. تحقق من جدار حماية الراوتر ومنافذ FTP/PASV ثم أعد المحاولة." // hotspot_ftp_data_connection_failed
    const val hotspotLimitsDownloadValue = "كمية التحميل" // hotspot_limits_download_value
    const val hotspotLimitsTimeHours = "الوقت (بالساعات)" // hotspot_limits_time_hours
    const val hotspotLimitsValidityValue = "الصلاحية" // hotspot_limits_validity_value
    const val hotspotPagePreviewOpenFailed = "تعذر فتح المعاينة المحلية للصفحة." // hotspot_page_preview_open_failed
    const val hotspotPageReplacementSourceInvalid = "اختر مجلد صفحة صالحاً أو ملف ZIP أو RAR صالحاً." // hotspot_page_replacement_source_invalid
    const val hotspotPageWalletLoginMissing = "تعذر تحديد واجهة تسجيل دخول قابلة للتعديل من محتوى ملفات HTML الحالية." // hotspot_page_wallet_login_missing
    const val hotspotPasswordPattern = "نمط المرور" // hotspot_password_pattern
    const val hotspotPlanOptionsTitle = "خيارات الباقة" // hotspot_plan_options_title
    const val hotspotPlanTemplateBlocked = "لا يمكنك المتابعة. باقة الهوستبوت \"{plan_name}\" غير مرتبطة بقالب طباعة." // hotspot_plan_template_blocked
    const val hotspotProvisionDone = "تم تفعيل مستخدمي Hotspot: {succeeded}/{total}، فشل {failed}." // hotspot_provision_done
    const val hotspotPwdEmpty = "كلمة سر فارغة" // hotspot_pwd_empty
    const val hotspotSalePoint = "نقطة البيع" // hotspot_sale_point
    const val hotspotTableBatch = "الدفعة" // hotspot_table_batch
    const val hotspotTableCount = "العدد" // hotspot_table_count
    const val hotspotTableDate = "التاريخ" // hotspot_table_date
    const val hotspotTablePlan = "الباقة" // hotspot_table_plan
    const val hotspotUsernamePattern = "نمط الاسم" // hotspot_username_pattern

    // ---- usermanager ----
    const val usermanagerTabActivationTracking = "تتبع حالة تفعيل الكروت" // usermanager_tab_activation_tracking
    const val usermanagerTabAddCards = "إضافة كروت" // usermanager_tab_add_cards
    const val usermanagerTabAdvanced = "متقدم" // usermanager_tab_advanced
    const val usermanagerTabDeviceReports = "تقارير الفيلانات" // usermanager_tab_device_reports
    const val usermanagerTabIpBindings = "قائمة الحظر IP Bindings" // usermanager_tab_ip_bindings
    const val usermanagerTabManageCards = "إدارة الكروت" // usermanager_tab_manage_cards
    const val usermanagerTabManagePlans = "إدارة الباقات" // usermanager_tab_manage_plans
    const val usermanagerTabReports = "تقارير الدفعات" // usermanager_tab_reports
    const val usermanagerAutoProvision = "تفعيل تلقائي بعد التحقق" // usermanager_auto_provision
    const val usermanagerPlanTemplateBlocked = "لا يمكنك المتابعة. الباقة \"{plan_name}\" غير مرتبطة بقالب طباعة." // usermanager_plan_template_blocked
    const val usermanagerPlansLabel = "باقات اليوزرمنجر" // usermanager_plans_label
    const val usermanagerRecentPrintsTitle = "آخر دفعات يوزرمنجر" // usermanager_recent_prints_title
    const val usermanagerServerProfile = "بروفايل السيرفر" // usermanager_server_profile
    const val usermanagerTemplateNetwork = "شبكة اليوزرمنجر" // usermanager_template_network

    // ---- um ----
    const val umSessionAddress = "العنوان" // um_session_address
    const val umSettingsFailedContinue = "تجاوز" // um_settings_failed_continue
    const val umSettingsFailedPrompt = "تعذر ضبط إعدادات الصلاحية/التحميل على اليوزرمنجر. هل تريد المتابعة بالتفعيل بدون ضبط الإعدادات؟" // um_settings_failed_prompt
    const val umSettingsFailedTitle = "إعدادات اليوزرمنجر" // um_settings_failed_title

    // ---- activation ----
    const val activationScheduledNote = "تمت جدولة مهمة التفعيل وستستمر في الخلفية." // activation_scheduled_note
    const val activationTrackingEmpty = "لا توجد مهام تتبع تفعيل بعد." // activation_tracking_empty
    const val activationTrackingLoading = "جارٍ تحميل تتبع حالة التفعيل…" // activation_tracking_loading
    const val activationTrackingSubtitle = "متابعة مباشرة من مهام المايكروتك وحالة تفعيل اليوزرمنجر." // activation_tracking_subtitle
    const val activationTrackingTitle = "تتبع حالة تفعيل الكروت" // activation_tracking_title

    // ---- actives ----
    const val activesActionBlock = "حظر المستخدم" // actives_action_block
    const val activesActionComment = "إضافة تعليق" // actives_action_comment
    const val activesActionKick = "طرد المستخدم" // actives_action_kick
    const val activesBlockFailed = "فشل حظر المستخدم." // actives_block_failed
    const val activesBlockLoading = "جارٍ حظر المستخدم…" // actives_block_loading
    const val activesBlocked = "تم حظر المستخدم." // actives_blocked
    const val activesColAddress = "العنوان" // actives_col_address
    const val activesColDownload = "سرعة التحميل" // actives_col_download
    const val activesColLoginTime = "وقت الاتصال" // actives_col_login_time
    const val activesColServer = "السرفر" // actives_col_server
    const val activesColSession = "زمن الجلسة" // actives_col_session
    const val activesColSpeed = "الدومين" // actives_col_speed
    const val activesColUpload = "سرعة الرفع" // actives_col_upload
    const val activesColUser = "المستخدم" // actives_col_user
    const val activesCommentFailed = "فشل حفظ التعليق." // actives_comment_failed
    const val activesCommentHint = "اكتب التعليق هنا…" // actives_comment_hint
    const val activesCommentLabel = "التعليق" // actives_comment_label
    const val activesCommentLoading = "جارٍ حفظ التعليق…" // actives_comment_loading
    const val activesCommentSaved = "تم حفظ التعليق." // actives_comment_saved
    const val activesCommentTitle = "إضافة تعليق للمستخدم" // actives_comment_title
    const val activesCount = "عدد المستخدمين النشطين: {count}" // actives_count
    const val activesEmpty = "لا يوجد مستخدمون نشطون حالياً." // actives_empty
    const val activesErrActiveNotFound = "لم يتم العثور على جلسة المستخدم." // actives_err_active_not_found
    const val activesErrUserUnknown = "المستخدم غير معروف." // actives_err_user_unknown
    const val activesError = "فشل جلب المستخدمين النشطين." // actives_error
    const val activesKickFailed = "فشل طرد المستخدم." // actives_kick_failed
    const val activesKickLoading = "جارٍ طرد المستخدم…" // actives_kick_loading
    const val activesKicked = "تم طرد المستخدم." // actives_kicked
    const val activesLoaded = "تم تحديث المستخدمين النشطين." // actives_loaded
    const val activesLoading = "جارٍ جلب المستخدمين النشطين من الراوتر…" // actives_loading
    const val activesSubtitle = "مراقبة النشاط المباشر للهوتسبوت" // actives_subtitle
    const val activesTabHosts = "الهوستس" // actives_tab_hosts
    const val activesTabUsers = "المستخدمين النشطين" // actives_tab_users
    const val activesUserNotFound = "المستخدم غير موجود في الراوتر: {user}" // actives_user_not_found

    // ---- plan ----
    const val planAddFailed = "فشل إضافة الباقة." // plan_add_failed
    const val planAddLoading = "جارٍ إضافة الباقة…" // plan_add_loading
    const val planAddNewTitle = "اضافة باقة جديدة" // plan_add_new_title
    const val planAuthMode = "طريقة المصادقة" // plan_auth_mode
    const val planBillingFixed = "ثابت" // plan_billing_fixed
    const val planBillingMethod = "طريقة الحساب" // plan_billing_method
    const val planBillingPercent = "نسبة" // plan_billing_percent
    const val planCommission = "عمولة الباقة" // plan_commission
    const val planConfirmActionAdd = "إنشاء باقة" // plan_confirm_action_add
    const val planConfirmActionContinue = "تأكيد وتنفيذ" // plan_confirm_action_continue
    const val planConfirmActionUpdate = "تعديل باقة" // plan_confirm_action_update
    const val planConfirmContinue = "هل تريد المتابعة؟" // plan_confirm_continue
    const val planConfirmIntro = "راجع ما سيتم تطبيقه:" // plan_confirm_intro
    const val planConfirmLineAction = "الإجراء: {value}" // plan_confirm_line_action
    const val planConfirmLineCustomer = "Customer: {value}" // plan_confirm_line_customer
    const val planConfirmLineDownload = "التحميل: {value}" // plan_confirm_line_download
    const val planConfirmLineName = "الباقة: {value}" // plan_confirm_line_name
    const val planConfirmLinePrice = "السعر: {value}" // plan_confirm_line_price
    const val planConfirmLineProfile = "البروفايل: {value}" // plan_confirm_line_profile
    const val planConfirmLineRateLimit = "السرعة: {value}" // plan_confirm_line_rate_limit
    const val planConfirmLineSharedUsers = "عدد المستخدمين: {value}" // plan_confirm_line_shared_users
    const val planConfirmLineSystem = "النظام: {value}" // plan_confirm_line_system
    const val planConfirmLineTarget = "سيتم التطبيق على: {value}" // plan_confirm_line_target
    const val planConfirmLineTime = "الوقت: {value}" // plan_confirm_line_time
    const val planConfirmLineValidity = "الصلاحية: {value}" // plan_confirm_line_validity
    const val planConfirmNotSet = "غير محدد" // plan_confirm_not_set
    const val planConfirmTargetHotspot = "قاعدة البيانات المحلية + بروفايل Hotspot على الراوتر" // plan_confirm_target_hotspot
    const val planConfirmTargetLocal = "قاعدة البيانات المحلية" // plan_confirm_target_local
    const val planConfirmTargetUsermanager = "قاعدة البيانات المحلية + User Manager على الراوتر" // plan_confirm_target_usermanager
    const val planConfirmTitle = "تأكيد تغييرات الباقة" // plan_confirm_title
    const val planDeleteConfirm = "حذف الباقة \"{name}\"؟ سيتم حذف الدفعات والكروت المرتبطة." // plan_delete_confirm
    const val planDeleteFailed = "فشل حذف الباقة." // plan_delete_failed
    const val planDeleteLoading = "جارٍ حذف الباقة…" // plan_delete_loading
    const val planDeleted = "تم حذف الباقة." // plan_deleted
    const val planDownloadAmount = "كمية التحميل" // plan_download_amount
    const val planDownloadUnlimited = "مفتوح" // plan_download_unlimited
    const val planDownloadUnlimitedHint = "اتركه فارغاً ليكون مفتوحاً" // plan_download_unlimited_hint
    const val planHotspotProfileShort = "بروفايل الهوتسبوت" // plan_hotspot_profile_short
    const val planHotspotRateLimit = "السرعة Rate Limit (rx/tx)" // plan_hotspot_rate_limit
    const val planHotspotServerProfile = "بروفايل سيرفر الهوتسبوت (الافتراضي: all)" // plan_hotspot_server_profile
    const val planHotspotServerShort = "سيرفر الهوتسبوت" // plan_hotspot_server_short
    const val planHotspotSharedUsers = "عدد المستخدمين المتزامنين" // plan_hotspot_shared_users
    const val planHotspotUserProfile = "بروفايل مستخدم الهوتسبوت" // plan_hotspot_user_profile
    const val planModeExternal = "RADIUS خارجي" // plan_mode_external
    const val planModeHotspot = "هوتسبوت" // plan_mode_hotspot
    const val planModeUsermanager = "User Manager" // plan_mode_usermanager
    const val planName = "الاسم" // plan_name
    const val planNameFull = "اسم الباقة" // plan_name_full
    const val planNotificationsEnable = "تفعيل التنبيهات" // plan_notifications_enable
    const val planNotificationsExpirePercent = "نسبة الانتهاء" // plan_notifications_expire_percent
    const val planNotificationsSystem = "تفعيل نظام الاشعارات" // plan_notifications_system
    const val planNotificationsWarnPercent = "نسبة الانذار" // plan_notifications_warn_percent
    const val planSalePrice = "سعر البيع" // plan_sale_price
    const val planSectionDetails = "تفاصيل الباقة" // plan_section_details
    const val planSectionPricing = "التسعير" // plan_section_pricing
    const val planSectionSystem = "النظام" // plan_section_system
    const val planTemplatePrice = "السعر على القالب" // plan_template_price
    const val planTimeHm = "الوقت (H.M)" // plan_time_hm
    const val planUmChangeNoticeAdd = "سيتم تطبيق هذا التغيير في النظام المحلي وفي اليوزرمنجر على الراوتر المحدد. هل تريد المتابعة؟" // plan_um_change_notice_add
    const val planUmChangeNoticeDelete = "سيتم تطبيق هذا الحذف في النظام المحلي وفي اليوزرمنجر على الراوتر المحدد." // plan_um_change_notice_delete
    const val planUmChangeNoticeUpdate = "سيتم تطبيق هذا التغيير في النظام المحلي وفي اليوزرمنجر على الراوتر المحدد. هل تريد المتابعة؟" // plan_um_change_notice_update
    const val planUmCustomer = "Customer في User Manager" // plan_um_customer
    const val planUmCustomerShort = "Customer في User Manager" // plan_um_customer_short
    const val planUmProfile = "Profile في User Manager" // plan_um_profile
    const val planUmProfileShort = "Profile في User Manager" // plan_um_profile_short
    const val planUmSharedUsers = "عدد المستخدمين المشتركين" // plan_um_shared_users
    const val planUmSharedUsersShort = "عدد المستخدمين المشتركين" // plan_um_shared_users_short
    const val planUmStageProfileCreate = "جاري إنشاء البروفايل {name} ⌛️" // plan_um_stage_profile_create
    const val planUmStageProfileCreated = "تم انشاء {name} ✅️" // plan_um_stage_profile_created
    const val planUmStageProfileUpdate = "جاري تحديث البروفايل  {name} ⌛️" // plan_um_stage_profile_update
    const val planUmStageSettingsLink = "جاري ربط {name} بالوقت والتحميل والصلاحية ⌛️" // plan_um_stage_settings_link
    const val planUmStageWaitingId = "بانتظار استجابة المايكروتك للبروفايل {name} ⌛️" // plan_um_stage_waiting_id
    const val planUnitDays = "ايام" // plan_unit_days
    const val planUnitGb = "جيجابايت" // plan_unit_gb
    const val planUnitHours = "ساعات" // plan_unit_hours
    const val planUnitMb = "ميجابايت" // plan_unit_mb
    const val planUnitMonths = "شهر" // plan_unit_months
    const val planUnitWeeks = "اسبوع" // plan_unit_weeks
    const val planUpdateFailed = "فشل تحديث الباقة." // plan_update_failed
    const val planUpdateLoading = "جارٍ تحديث الباقة…" // plan_update_loading
    const val planValidity = "الصلاحية" // plan_validity
    const val planValidityDays = "صلاحية الايام" // plan_validity_days
    const val planValidityHours = "صلاحية الساعات" // plan_validity_hours

    // ---- plans ----
    const val plansEmpty = "لا توجد باقات. أضف باقة للبدء." // plans_empty
    const val plansImportEmpty = "لم يتم العثور على بروفايلات في اليوزرمنجر على الراوتر المحدد." // plans_import_empty
    const val plansImportFailed = "فشل الاستيراد." // plans_import_failed
    const val plansImportHotspot = "استيراد باقات الهوتسبوت" // plans_import_hotspot
    const val plansImportHotspotEmpty = "لم يتم العثور على بروفايلات هوتسبوت على الراوتر المحدد." // plans_import_hotspot_empty
    const val plansImportHotspotFailed = "فشل الاستيراد." // plans_import_hotspot_failed
    const val plansImportHotspotLoading = "جاري استيراد باقات الهوتسبوت…" // plans_import_hotspot_loading
    const val plansImportHotspotNoChanges = "لا توجد تغييرات جديدة للاستيراد. باقات الهوتسبوت الحالية متزامنة بالفعل. تم تجاهل: {skipped}." // plans_import_hotspot_no_changes
    const val plansImportHotspotResult = "عدد بروفايلات الهوتسبوت: {total}. تم إضافة: {created}، تم تحديث: {updated}، تم تجاهل: {skipped}، تم حذف محلياً: {deleted}." // plans_import_hotspot_result
    const val plansImportHotspotSuccess = "تم الاستيراد بنجاح." // plans_import_hotspot_success
    const val plansImportLoading = "جاري استيراد باقات اليوزرمنجر…" // plans_import_loading
    const val plansImportNoChanges = "لا توجد تغييرات جديدة للاستيراد. الباقات الحالية متزامنة بالفعل. تم تجاهل: {skipped}." // plans_import_no_changes
    const val plansImportResult = "عدد بروفايلات اليوزرمنجر: {total}. تم إضافة: {created}، تم تحديث: {updated}، تم تجاهل: {skipped}، تم حذف محلياً: {deleted}." // plans_import_result
    const val plansImportSuccess = "تم الاستيراد بنجاح." // plans_import_success
    const val plansImportUsermanager = "استيراد باقات اليوزرمنجر" // plans_import_usermanager
    const val plansTableDownload = "التحميل" // plans_table_download
    const val plansTableLinkedCards = "عدد الكروت المرتبطة" // plans_table_linked_cards
    const val plansTablePrice = "السعر" // plans_table_price
    const val plansTableTime = "الوقت" // plans_table_time
    const val plansTableValidity = "الصلاحية" // plans_table_validity
    const val plansTitle = "الباقات" // plans_title

    // ---- pwd ----
    const val pwdFixed = "ثابت" // pwd_fixed
    const val pwdRandom = "عشوائي" // pwd_random
    const val pwdSameAsUsername = "نفس اسم المستخدم" // pwd_same_as_username

    // ---- generation ----
    const val generationExcludeChar = "استبعاد حرف/رقم من توليد الأرقام" // generation_exclude_char
    const val generationExcludeCharHint = "رقم واحد أو حرف واحد" // generation_exclude_char_hint
    const val generationExcludeCharToggle = "تفعيل" // generation_exclude_char_toggle
    const val generationExcludeCharTooltip = "هذا يعمل على استبعاد رقم معين أو حرف معين من الكروت التي يتم توليدها وتفعيلها" // generation_exclude_char_tooltip

    // ---- card ----
    const val cardBackground = "خلفية الكرت" // card_background
    const val cardBorder = "اطار الكرت" // card_border
    const val cardDesignsLoadFailed = "تعذر تحميل التصميم. اضغط تحديث لإعادة المحاولة، أو ارجع للصفحة السابقة." // card_designs_load_failed
    const val cardElements = "عناصر الكرت" // card_elements
    const val cardGaps = "هامش بين الكروت" // card_gaps
    const val cardHeightMm = "الطول (مم)" // card_height_mm
    const val cardSpecs = "مواصفات الكرت" // card_specs
    const val cardWidthMm = "العرض (مم)" // card_width_mm

    // ---- design ----
    const val designActiveElement = "العنصر النشط" // design_active_element
    const val designAutoSetupDetail = "تم ربط {links}/{plans} من باقات اليوزرمنجر بتصاميم كروت مطابقة. يمكنك الآن ضبط الخلفية وباقي إعدادات التصميم." // design_auto_setup_detail
    const val designAutoSetupTitle = "تم تجهيز قوالب اليوزرمنجر تلقائياً" // design_auto_setup_title
    const val designChangesDiscarded = "تم تجاهل تغييرات التصميم غير المحفوظة." // design_changes_discarded
    const val designCreated = "تم إنشاء القالب." // design_created
    const val designDefaultVariableField = "النص المتغير في القالب الافتراضي" // design_default_variable_field
    const val designDefaultVariableHint = "مثال: {router_name} أو أي نص عربي" // design_default_variable_hint
    const val designDeleteConfirm = "هل تريد حذف القالب \"{name}\"؟" // design_delete_confirm
    const val designDeleted = "تم حذف القالب." // design_deleted
    const val designElBatchNumber = "رقم الدفعة" // design_el_batch_number
    const val designElLoginUrl = "رابط الدخول" // design_el_login_url
    const val designElPassword = "كلمة السر" // design_el_password
    const val designElPrintDate = "تاريخ الطبعة" // design_el_print_date
    const val designElQr = "الباركود" // design_el_qr
    const val designElSalePoint = "نقطة البيع" // design_el_sale_point
    const val designElSerialNumber = "الرقم التسلسلي" // design_el_serial_number
    const val designElTitle = "العنوان" // design_el_title
    const val designElUsername = "اسم المستخدم" // design_el_username
    const val designElUsernamePassword = "اسم مستخدم وباسورد" // design_el_username_password
    const val designExitDiscardAction = "خروج بدون حفظ" // design_exit_discard_action
    const val designExitSaveAction = "حفظ وخروج" // design_exit_save_action
    const val designExitSaveAllAction = "حفظ للكل" // design_exit_save_all_action
    const val designExitSaveCurrentAction = "حفظ لهذا القالب" // design_exit_save_current_action
    const val designExitSaved = "تم حفظ تغييرات التصميم." // design_exit_saved
    const val designExitStayAction = "البقاء هنا" // design_exit_stay_action
    const val designLinkHotspotPlan = "ربطه مع باقة هوتسبوت" // design_link_hotspot_plan
    const val designLinkUsermanagerPlan = "ربطه مع باقة يوزرمنجر" // design_link_usermanager_plan
    const val designLinked = "تم ربط القالب بالباقة." // design_linked
    const val designMoveDown = "حرّك العنصر المحدد إلى الأسفل حسب الخطوة المختارة" // design_move_down
    const val designMoveLeft = "حرّك العنصر المحدد إلى اليسار حسب الخطوة المختارة" // design_move_left
    const val designMoveRight = "حرّك العنصر المحدد إلى اليمين حسب الخطوة المختارة" // design_move_right
    const val designMoveUp = "حرّك العنصر المحدد إلى الأعلى حسب الخطوة المختارة" // design_move_up
    const val designName = "اسم القالب" // design_name
    const val designNudge = "تحريك المكان" // design_nudge
    const val designNudgeStep = "خطوة (مم)" // design_nudge_step
    const val designPdfPreviewOpenFailed = "تعذر فتح معاينة PDF على هذا الجهاز." // design_pdf_preview_open_failed
    const val designPdfPreviewOpened = "تم فتح معاينة PDF." // design_pdf_preview_opened
    const val designQrEnabled = "تفعيل باركود الدخول" // design_qr_enabled
    const val designQrLoginHint = "يظهر بجانب اسم المستخدم أو اسم المستخدم وكلمة المرور ويفتح عنوان دخول الهوتسبوت." // design_qr_login_hint
    const val designSaveToastDetail = "القالب \"{name}\" جاهز للطباعة." // design_save_toast_detail
    const val designSaveToastErrorTitle = "تعذر حفظ القالب" // design_save_toast_error_title
    const val designSaveToastTitle = "تم حفظ التغييرات" // design_save_toast_title
    const val designSaved = "تم حفظ القالب." // design_saved
    const val designSectionCollapse = "طي القسم" // design_section_collapse
    const val designSectionExpand = "توسيع القسم" // design_section_expand
    const val designSmartDefaultsApplied = "تم تطبيق الإعدادات على باقي القوالب" // design_smart_defaults_applied
    const val designSmartDefaultsApply = "تطبيق على الكل" // design_smart_defaults_apply
    const val designSmartDefaultsDetail = "سيتم نسخ إعدادات القالب الحالي إلى باقي القوالب كبداية افتراضية، بدون تغيير خلفيات الكروت الخاصة بها." // design_smart_defaults_detail
    const val designSmartDefaultsNote = "كل قالب يحتفظ بخلفيته الخاصة. القوالب التي لا تملك خلفية تبقى على السلوك الافتراضي السابق." // design_smart_defaults_note
    const val designSmartDefaultsScope = "القوالب الأخرى التي ستتأثر: {count}" // design_smart_defaults_scope
    const val designSmartDefaultsSkip = "هذا القالب فقط" // design_smart_defaults_skip
    const val designSmartDefaultsTitle = "هل تريد تطبيق هذه الإعدادات على باقي القوالب؟" // design_smart_defaults_title
    const val designTabCanvas = "الخلفية والإطار" // design_tab_canvas
    const val designTabElements = "البيانات الأساسية" // design_tab_elements
    const val designTabExtra = "الشعار والإضافات" // design_tab_extra
    const val designTabPage = "الصفحة والطباعة" // design_tab_page
    const val designTableDownload = "كمية التحميل" // design_table_download
    const val designTableNetwork = "اسم الشبكة" // design_table_network
    const val designTablePreviewFields = "حقول الجدول الافتراضي" // design_table_preview_fields
    const val designTableValidity = "الصلاحية" // design_table_validity
    const val designTemplate = "اختر قالب التصميم" // design_template
    const val designUmLinkMissing = "لا توجد باقة يوزرمنجر مرتبطة بهذا القالب." // design_um_link_missing
    const val designUnsavedChangesDetail = "احفظ لهذا القالب فقط، أو طبّق إعداداته على كل القوالب مع الاحتفاظ بخلفية كل قالب." // design_unsaved_changes_detail
    const val designUnsavedChangesPrompt = "أين تريد حفظ إعدادات هذا التصميم؟" // design_unsaved_changes_prompt
    const val designUnsavedChangesSubtitle = "اختر نطاق الحفظ" // design_unsaved_changes_subtitle
    const val designUnsavedChangesTitle = "حفظ تغييرات التصميم" // design_unsaved_changes_title

    // ---- create ----
    const val createBatchConfirmAction = "إنشاء" // create_batch_confirm_action
    const val createBatchConfirmPrompt = "سيتم إنشاء الدفعة وبدء التحقق. هل تريد المتابعة؟" // create_batch_confirm_prompt
    const val createBatchConfirmTitle = "تأكيد إنشاء الدفعة" // create_batch_confirm_title

    // ---- batch ----
    const val batchCardMissingOnRouterSkipped = "تم تجاهل الكرت لأنه غير موجود على الراوتر." // batch_card_missing_on_router_skipped
    const val batchCardPasswordUpdateFailed = "فشل تعديل كلمة مرور الكرت على الراوتر." // batch_card_password_update_failed
    const val batchCardTypeDifferent = "اسم المستخدم مختلف عن كلمة المرور" // batch_card_type_different
    const val batchCardTypeEmpty = "كلمة مرور فارغة" // batch_card_type_empty
    const val batchCardTypeEqual = "اسم المستخدم يساوي كلمة المرور" // batch_card_type_equal
    const val batchCardTypeFixed = "كلمة مرور ثابتة" // batch_card_type_fixed
    const val batchCardUsernameUpdateFailed = "فشل تغيير اسم مستخدم الكرت على الراوتر." // batch_card_username_update_failed
    const val batchCodeLength = "طول الكود" // batch_code_length
    const val batchCount = "العدد" // batch_count
    const val batchCreateLoading = "جارٍ إنشاء الدفعة…" // batch_create_loading
    const val batchDeleteCheckingTargets = "جارٍ فحص أهداف الحذف…" // batch_delete_checking_targets
    const val batchDeleteConfirmPrompt = "هل تريد حذف الدفعة رقم #{id} ({count} كرت)؟ سيتم حذفها من قاعدة البيانات وحذف المستخدمين من الراوتر." // batch_delete_confirm_prompt
    const val batchDeleteFinishing = "جارٍ إنهاء الحذف…" // batch_delete_finishing
    const val batchDeleteLoading = "جارٍ حذف الدفعة…" // batch_delete_loading
    const val batchDeleteOptionSalesDb = "تنظيف سجلات الكروت المحلية مع حفظ الحسابات" // batch_delete_option_sales_db
    const val batchDeleteOptionUsermanager = "حذف الكروت من اليوزرمنجر أيضا" // batch_delete_option_usermanager
    const val batchDeleteOptionsNoteLocalDb = "ملاحظة: سيتم حذف الكروت من قاعدة البيانات المحلية أيضا." // batch_delete_options_note_local_db
    const val batchDeleteOptionsPrompt = "اختر ما تريد حذفه لهذه الدفعة." // batch_delete_options_prompt
    const val batchDeleteProgress = "جارٍ الحذف: {done}/{total}" // batch_delete_progress
    const val batchDeleteRemoteErrorsPrompt = "تعذر حذف بعض المستخدمين من الراوتر. هل تريد حذف الدفعة من النظام على أي حال؟" // batch_delete_remote_errors_prompt
    const val batchDeleteReport = "الراوتر: تم حذف {deleted}، غير موجود {missing}، فشل {failed}." // batch_delete_report
    const val batchDeleteSalesReport = "تم حفظ سجل الحسابات المالي." // batch_delete_sales_report
    const val batchDeleteTargetSourceLocalRecentFallback = "بيانات محلية حديثة" // batch_delete_target_source_local_recent_fallback
    const val batchDeleteTargetSourceNone = "لا يوجد" // batch_delete_target_source_none
    const val batchDeleteTargetSourceRemoteId = "بيانات محلية متزامنة" // batch_delete_target_source_remote_id
    const val batchDeleteTargetSourceRouterMetadata = "فحص الراوتر" // batch_delete_target_source_router_metadata
    const val batchDeleteTargetSourceSnapshotComment = "بيانات المزامنة" // batch_delete_target_source_snapshot_comment
    const val batchDeleteTargetsBatch = "الدفعة: #{batch}" // batch_delete_targets_batch
    const val batchDeleteTargetsExpectedComment = "تم العثور على علامة تحقق للدفعة." // batch_delete_targets_expected_comment
    const val batchDeleteTargetsLocalCount = "الكروت المحلية: {count}" // batch_delete_targets_local_count
    const val batchDeleteTargetsMatchOk = "كل الكروت المحلية جاهزة ويمكن حذفها مباشرة." // batch_delete_targets_match_ok
    const val batchDeleteTargetsMatchPartial = "سيتم حذف الكروت التي تم التحقق منها فقط، وتجاهل البقية." // batch_delete_targets_match_partial
    const val batchDeleteTargetsMatchedCount = "الكروت الجاهزة للحذف من الراوتر: {count}" // batch_delete_targets_matched_count
    const val batchDeleteTargetsNoMatch = "لا توجد كروت جاهزة للحذف من الراوتر؛ سيتم تخطي الحذف منه." // batch_delete_targets_no_match
    const val batchDeleteTargetsSource = "مصدر التحقق: {source}" // batch_delete_targets_source
    const val batchDeleteTargetsTitle = "فحص أهداف الحذف" // batch_delete_targets_title
    const val batchExportExcelLoading = "جارٍ تصدير ملف Excel…" // batch_export_excel_loading
    const val batchExportNumbersLoading = "جارٍ تصدير الأرقام فقط…" // batch_export_numbers_loading
    const val batchExportTextLoading = "جارٍ تصدير الملف النصي…" // batch_export_text_loading
    const val batchFastMode = "وضع سريع" // batch_fast_mode
    const val batchFilter = "فلترة" // batch_filter
    const val batchFixedPassword = "كلمة مرور ثابتة" // batch_fixed_password
    const val batchFullMode = "عرض كامل" // batch_full_mode
    const val batchIntegrityCheckLoading = "جاري التحقق من سلامة الدفعة…" // batch_integrity_check_loading
    const val batchIntegrityCheckNotice = "تحتاج هذه الدفعة إلى المراجعة. بعد الانتهاء من طباعة جميع الدفعات المطلوبة، نفّذ مزامنة جديدة، ثم استخدم «{feature}» من تبويبة «{tab}» للتأكد من سلامة الدفعة." // batch_integrity_check_notice
    const val batchItemTitle = "دفعة #{id}  •  {count} كرت" // batch_item_title
    const val batchOpenPdfLoading = "جارٍ فتح ملف PDF…" // batch_open_pdf_loading
    const val batchPage = "صفحة" // batch_page
    const val batchPageOf = "من" // batch_page_of
    const val batchPasswordLength = "طول كلمة المرور" // batch_password_length
    const val batchPasswordMode = "نمط كلمة المرور" // batch_password_mode
    const val batchPlan = "الباقة" // batch_plan
    const val batchPrefix = "البادئة" // batch_prefix
    const val batchPrintLoading = "جارٍ الطباعة…" // batch_print_loading
    const val batchRenderPdfLoading = "جارٍ توليد ملف PDF…" // batch_render_pdf_loading
    const val batchRouter = "الراوتر" // batch_router
    const val batchSearch = "بحث" // batch_search
    const val batchSearchField = "الحقل" // batch_search_field
    const val batchSearchName = "الاسم" // batch_search_name
    const val batchSearchNamePrefix = "بداية الكرت" // batch_search_name_prefix
    const val batchSearchNameSuffix = "نهاية الكرت" // batch_search_name_suffix
    const val batchSearchPlaceholder = "بحث" // batch_search_placeholder
    const val batchSearchPlan = "الباقة" // batch_search_plan
    const val batchSerial = "الرقم التسلسلي" // batch_serial
    const val batchShareAction = "مشاركة" // batch_share_action
    const val batchShareChooseType = "اختر نوع المشاركة" // batch_share_choose_type
    const val batchShareFailed = "تعذر فتح واجهة المشاركة الخاصة بالنظام." // batch_share_failed
    const val batchShareLoading = "جارٍ تجهيز {type} للمشاركة…" // batch_share_loading
    const val batchShareTitle = "مشاركة دفعة الكروت" // batch_share_title
    const val batchShow = "عرض" // batch_show
    const val batchSortBy = "ترتيب" // batch_sort_by
    const val batchSortDesc = "تنازلي" // batch_sort_desc
    const val batchSortPlan = "الباقة" // batch_sort_plan
    const val batchSortSerial = "الرقم التسلسلي" // batch_sort_serial
    const val batchSortStatus = "الحالة" // batch_sort_status
    const val batchSortUsername = "اسم المستخدم" // batch_sort_username
    const val batchSyncDone = "اكتملت المزامنة. يمكنك الآن استخدام الاستكمال الآمن." // batch_sync_done
    const val batchSyncFailed = "فشلت المزامنة." // batch_sync_failed
    const val batchSyncFailedRetryAction = "فشلت المزامنة. تأكد من رجوع اتصالك بالانترنت ثم اضغط على زرار مزامنة" // batch_sync_failed_retry_action
    const val batchSyncNow = "مزامنة" // batch_sync_now
    const val batchSyncStarted = "بدأت المزامنة." // batch_sync_started
    const val batchSyncSuccessResumeAction = "نجحت المزامنة. لاكمال تصحيح مشاكل كروت الدفعة اضغط على \"استكمال آمن\"" // batch_sync_success_resume_action
    const val batchSyncTooltip = "زامن هذا الراوتر مرة واحدة. الاستكمال الآمن سيستخدم نسخة المزامنة المحلية فقط." // batch_sync_tooltip
    const val batchTabAllRouterCards = "جميع الكروت من الروتر" // batch_tab_all_router_cards
    const val batchTabCardBatches = "دفعات الكروت" // batch_tab_card_batches
    const val batchTabExpiredCards = "الكروت المنتهية" // batch_tab_expired_cards
    const val batchTabHotspotSessions = "جلسات الهوتسبوت" // batch_tab_hotspot_sessions
    const val batchTabRouterCardsArchive = "كروت الروتر مع الارشيف" // batch_tab_router_cards_archive
    const val batchTabUsermanagerSessions = "جلسات اليوزرمنجر" // batch_tab_usermanager_sessions
    const val batchTableHint = "لمزيد من الخيارات اضغط زر الماوس الايمن - لتفاصيل الكرت نقرتين بالماوس على السطر" // batch_table_hint
    const val batchTotal = "العدد" // batch_total

    // ---- advanced ----
    const val advancedBatchCreated = "تم توليد الدفعة وحفظها محليًا كدفعة مؤجلة، ولم تُضف إلى المايكروتك ولم تُفعّل." // advanced_batch_created
    const val advancedBatchStatus = "الحالة" // advanced_batch_status

    // ---- provision ----
    const val provisionActivatePrepare = "جارٍ تهيئة تفعيل User Manager…" // provision_activate_prepare
    const val provisionAddCounter = "تم إضافة {done}/{total}" // provision_add_counter
    const val provisionAdding = "جارٍ إضافة الكروت…" // provision_adding
    const val provisionConnecting = "جارٍ الاتصال بالراوتر…" // provision_connecting
    const val provisionCounter = "تم تفعيل {done}/{total}" // provision_counter
    const val provisionFailedConnectionSyncAction = "فشل إضافة الدفعة رقم #{batch} بسبب مشكلة اتصال بالانترنت تأكد من رجوع اتصالك بالانترنت ثم اضغط على زرار مزامنة" // provision_failed_connection_sync_action
    const val provisionFailedSyncRequiredAction = "فشلت الدفعة وتم نقلك إلى دفعات الكروت. قم بمزامنة جديدة؛ الاستكمال الآمن سيفحص محليًا قبل المتابعة." // provision_failed_sync_required_action
    const val provisionFinishing = "جارٍ إنهاء التفعيل…" // provision_finishing
    const val provisionRunning = "جاري تفعيل الكروت المضافة" // provision_running
    const val provisionUnconfirmedSyncAction = "لم تتأكد إضافة جميع كروت الدفعة #{batch}. أُوقفت الطباعة. اضغط «مزامنة»، ثم استخدم «استكمال آمن»." // provision_unconfirmed_sync_action

    // ---- distributors ----
    const val distributorsBatchAccounted = "تم تسجيل الدفعة في حساب الموزع." // distributors_batch_accounted
    const val distributorsBatchAccountingFailed = "تعذر حفظ قيد الموزع. اضغط «تنفيذ القيد المحاسبي يدويًا» لحفظ قيد هذه الدفعة فقط دون إعادة إضافة الكروت." // distributors_batch_accounting_failed
    const val distributorsPendingAccounting = "هذه الدفعة تحتاج حفظ قيد الموزع. اضغط «تنفيذ القيد المحاسبي يدويًا»؛ لن تُعاد إضافة الكروت." // distributors_pending_accounting
    const val distributorsRetryAccounting = "تنفيذ القيد المحاسبي يدويًا" // distributors_retry_accounting

    // ---- sale ----
    const val salePointAdd = "إضافة نقطة" // sale_point_add
    const val salePointBlank = "بدون نقطة بيع" // sale_point_blank
    const val salePointEmpty = "لا توجد نقاط بعد." // sale_point_empty
    const val salePointName = "اسم نقطة البيع" // sale_point_name
    const val salePointNameRequired = "أدخل اسم نقطة البيع." // sale_point_name_required
    const val salePointNumber = "رقم النقطة" // sale_point_number
    const val salePointSelect = "اختيار نقطة" // sale_point_select
    const val salePointShowOnCard = "إظهار نقطة البيع على الكرت" // sale_point_show_on_card

    // ---- accounting ----
    const val accountingSyncNow = "مزامنة الآن" // accounting_sync_now

    // ---- expense ----
    const val expenseAddEntry = "إضافة مصروف" // expense_add_entry
    const val expenseAdded = "تم حفظ المصروف." // expense_added
    const val expenseAmount = "المبلغ" // expense_amount
    const val expenseApply = "تطبيق" // expense_apply
    const val expenseCategory = "التصنيف" // expense_category
    const val expenseCategoryAll = "كل التصنيفات" // expense_category_all
    const val expenseCategoryElectricity = "كهرباء" // expense_category_electricity
    const val expenseCategoryEquipment = "معدات" // expense_category_equipment
    const val expenseCategoryFilter = "التصنيف" // expense_category_filter
    const val expenseCategoryGeneral = "عام" // expense_category_general
    const val expenseCategoryInternet = "إنترنت" // expense_category_internet
    const val expenseCategoryMaintenance = "صيانة" // expense_category_maintenance
    const val expenseCategoryOther = "أخرى" // expense_category_other
    const val expenseCategoryRent = "إيجار" // expense_category_rent
    const val expenseCategorySalaries = "رواتب" // expense_category_salaries
    const val expenseClear = "مسح" // expense_clear
    const val expenseColAmount = "المبلغ" // expense_col_amount
    const val expenseColCategory = "التصنيف" // expense_col_category
    const val expenseColDate = "التاريخ" // expense_col_date
    const val expenseColDescription = "البيان" // expense_col_description
    const val expenseColPayment = "الدفع" // expense_col_payment
    const val expenseDate = "التاريخ (YYYY-MM-DD)" // expense_date
    const val expenseDateManualFallback = "منتقي التاريخ غير متاح. أدخل التاريخ بصيغة YYYY-MM-DD." // expense_date_manual_fallback
    const val expenseDeleted = "تم حذف المصروف." // expense_deleted
    const val expenseDescription = "البيان" // expense_description
    const val expenseEmpty = "لا توجد مصروفات مسجلة حتى الآن." // expense_empty
    const val expenseEntries = "حركات الدفتر" // expense_entries
    const val expenseEntriesCount = "عدد الحركات" // expense_entries_count
    const val expenseFilters = "فلترة" // expense_filters
    const val expenseFrom = "من تاريخ (YYYY-MM-DD)" // expense_from
    const val expenseNoRouter = "بدون راوتر" // expense_no_router
    const val expenseNotes = "ملاحظات" // expense_notes
    const val expensePaymentCard = "بطاقة" // expense_payment_card
    const val expensePaymentCash = "نقداً" // expense_payment_cash
    const val expensePaymentDebt = "آجل" // expense_payment_debt
    const val expensePaymentMethod = "طريقة الدفع" // expense_payment_method
    const val expensePaymentTransfer = "تحويل" // expense_payment_transfer
    const val expensePickDate = "اختيار التاريخ" // expense_pick_date
    const val expenseSave = "حفظ المصروف" // expense_save
    const val expenseSearch = "بحث" // expense_search
    const val expenseThisMonth = "هذا الشهر" // expense_this_month
    const val expenseTo = "إلى تاريخ (YYYY-MM-DD)" // expense_to
    const val expenseToday = "مصروفات اليوم" // expense_today
    const val expenseTotal = "إجمالي المصروفات" // expense_total

    // ---- profile ----
    const val profileAccountDetails = "بيانات الحساب" // profile_account_details
    const val profileAccountDetailsSubtitle = "معلومات الحساب والترخيص." // profile_account_details_subtitle
    const val profileAccountEnd = "تاريخ النهاية" // profile_account_end
    const val profileAccountId = "معرف الحساب" // profile_account_id
    const val profileAccountIdCopied = "✅ تم نسخ معرف الحساب بنجاح ✅" // profile_account_id_copied
    const val profileAccountNumber = "رقم الحساب" // profile_account_number
    const val profileAccountNumberCopied = "✅ تم نسخ رقم الحساب بنجاح ✅" // profile_account_number_copied
    const val profileAccountStart = "تاريخ البداية" // profile_account_start
    const val profileAccountStatus = "حالة الحساب" // profile_account_status
    const val profileAccountStatusActive = "فعّال" // profile_account_status_active
    const val profileAccountStatusInactive = "غير فعّال" // profile_account_status_inactive
    const val profileAccountType = "نوع الحساب" // profile_account_type
    const val profileCloseApp = "إغلاق التطبيق" // profile_close_app
    const val profileEditData = "تعديل البيانات" // profile_edit_data
    const val profileLogout = "تسجيل الخروج" // profile_logout
    const val profilePhotoEmpty = "لا توجد صورة مضافة" // profile_photo_empty
    const val profilePhotoLabel = "الصورة الشخصية" // profile_photo_label
    const val profilePhotoLoading = "جارٍ تحميل الصورة الشخصية..." // profile_photo_loading
    const val profilePhotoPick = "اختيار صورة" // profile_photo_pick
    const val profilePhotoRemove = "حذف الصورة" // profile_photo_remove
    const val profilePhotoRemoved = "تم حذف الصورة الشخصية." // profile_photo_removed
    const val profilePhotoSaved = "تم تحديث الصورة الشخصية." // profile_photo_saved
    const val profileSubtitle = "معلومات سريعة عن الحساب والتطبيق." // profile_subtitle
    const val profileThemeDark = "داكن" // profile_theme_dark
    const val profileThemeLight = "فاتح" // profile_theme_light
    const val profileTitle = "الملف الشخصي" // profile_title

    // ---- settings ----
    const val settingsTabBackups = "النسخ الاحتياطية" // settings_tab_backups
    const val settingsTabFeedback = "الملاحظات" // settings_tab_feedback
    const val settingsTabProfile = "الملف الشخصي" // settings_tab_profile
    const val settingsTabSettings = "الإعدادات" // settings_tab_settings
    const val settingsUmCyclesResultValue = "{cards} كرت/دورة" // settings_um_cycles_result_value

    // ---- err ----
    const val errBatchFixedPasswordRequired = "أدخل كلمة المرور الثابتة، أو اختر كلمة مرور فارغة." // err_batch_fixed_password_required
    const val errBatchPasswordLengthInvalid = "طول كلمة المرور يجب أن يكون من 4 إلى 64." // err_batch_password_length_invalid
    const val errCardImageInvalid = "الملف المحدد ليس صورة صالحة أو مدعومة." // err_card_image_invalid
    const val errCardImageTooLarge = "الصورة كبيرة جدًا لمعالجتها بأمان. اختر صورة أصغر من 24 ميجابايت." // err_card_image_too_large
    const val errDesignNameExists = "اسم القالب موجود بالفعل لهذا الراوتر" // err_design_name_exists
    const val errFileNotFound = "الملف غير موجود: {path}" // err_file_not_found
    const val errFileReadFailed = "تعذر قراءة الملف: {error}" // err_file_read_failed
    const val errGenerateUniqueUsername = "تعذر توليد اسم مستخدم فريد. زِد طول الكود أو غيّر البادئة." // err_generate_unique_username
    const val errGenerationExcludeCharConflict = "الرمز المستثنى موجود في بداية الكرت أو نهايته." // err_generation_exclude_char_conflict
    const val errGenerationExcludeCharEmptyRange = "لا توجد كروت متبقية بعد تطبيق رمز الاستثناء على هذا النطاق." // err_generation_exclude_char_empty_range
    const val errGenerationExcludeCharInvalid = "حقل الاستثناء يقبل رقماً واحداً أو حرفاً إنجليزياً واحداً فقط." // err_generation_exclude_char_invalid
    const val errHotspotCardsSyncRequired = "عمليات الهوستبوت موقوفة حتى تكتمل مزامنة مستخدمي الهوستبوت بنجاح. نفّذ المزامنة أولاً ثم أعد المحاولة." // err_hotspot_cards_sync_required
    const val errHotspotPagesOperation = "تعذر إكمال عملية صفحة الهوتسبوت. تحقق من اتصال الراوتر وصلاحيات خدمة FTP." // err_hotspot_pages_operation
    const val errHotspotPlanHasNoEndingLimit = "لا يمكن إنشاء الكروت لأن الباقة المختارة لا تحتوي على كمية تحميل أو صلاحية أو وقت محدد. هذا سيؤدي إلى إنشاء كروت مفتوحة لا تنتهي. حدّد قيمة واحدة على الأقل ثم أعد المحاولة." // err_hotspot_plan_has_no_ending_limit
    const val errHotspotSyncRequired = "مطلوب مزامنة مستخدمي Hotspot قبل إضافة الكروت. نفّذ مزامنة المستخدمين أولاً." // err_hotspot_sync_required
    const val errMobileSaveFailed = "تعذر حفظ ملف PDF على الهاتف. حاول مرة أخرى." // err_mobile_save_failed
    const val errNameRequired = "الاسم مطلوب" // err_name_required
    const val errPickImageFailed = "تعذر فتح نافذة اختيار الصورة. حاول مرة أخرى." // err_pick_image_failed
    const val errPlanNotFound = "لم يتم العثور على الباقة" // err_plan_not_found
    const val errPlanNotSupported = "هذه الباقة غير مدعومة حالياً" // err_plan_not_supported
    const val errPlanSelectionChanged = "تم تغيير الباقة المختارة. يرجى إعادة اختيار الباقة." // err_plan_selection_changed
    const val errRouterNotFound = "لم يتم العثور على الراوتر" // err_router_not_found
    const val errSaveFolderNotDir = "المسار المحدد للحفظ ليس مجلداً" // err_save_folder_not_dir
    const val errSelectBatchFirst = "اختر دفعة أولاً" // err_select_batch_first
    const val errSelectPlanFirst = "اختر باقة أولاً" // err_select_plan_first
    const val errSelectRouterFirst = "اختر راوتر أولاً" // err_select_router_first
    const val errSequenceInvalid = "يجب أن تكون البداية والنهاية أرقاماً." // err_sequence_invalid
    const val errSequenceRange = "يجب أن تكون النهاية أكبر من أو تساوي البداية." // err_sequence_range
    const val errSequenceStartEnd = "يجب إدخال البداية والنهاية معاً." // err_sequence_start_end
    const val errUmApplySettingsFailed = "تعذر ضبط إعدادات اليوزرمنجر. تم إيقاف التفعيل." // err_um_apply_settings_failed
    const val errUmCardsSyncRequired = "عمليات اليوزرمنجر موقوفة حتى تكتمل مزامنة المستخدمين بنجاح. نفّذ المزامنة أولاً ثم أعد المحاولة." // err_um_cards_sync_required
    const val errUmCustomerRequired = "حقل Customer في User Manager مطلوب" // err_um_customer_required
    const val errUmProfileRequired = "حقل Profile في User Manager مطلوب" // err_um_profile_required
    const val errUmSyncRequired = "مطلوب مزامنة قاعدة بيانات اليوزرمنجر للتحقق من الكروت. نفّذ مزامنة قاعدة البيانات أولاً." // err_um_sync_required
    const val errUmUsersTableLoadingWait = "ما زال تحميل جدول مستخدمي اليوزرمنجر الخاص بالتحقق جارياً. انتظر حتى يكتمل جدول المستخدمين ثم حاول مرة أخرى." // err_um_users_table_loading_wait
    const val errUnexpectedError = "حدث خطأ. حاول مرة أخرى." // err_unexpected_error
    const val errUsernameCodeConstraintsCharset = "البداية/النهاية تحتوي رموز غير مسموحة حسب التنسيق المختار." // err_username_code_constraints_charset
    const val errUsernameCodeConstraintsSingle = "لا يمكن توليد أكثر من كرت لأن (البداية + النهاية) تملأ طول اليوزر بالكامل." // err_username_code_constraints_single
    const val errUsernameCodeConstraintsTooLong = "طول (البداية + النهاية) أكبر من طول اسم المستخدم." // err_username_code_constraints_too_long
    const val errUsernameExists = "اسم المستخدم موجود مسبقاً: {username}" // err_username_exists

    // ---- dialog ----
    const val dialogAlertTitle = "تنبيه" // dialog_alert_title

    // ---- choose ----
    const val chooseAction = "اختيار" // choose_action
    const val choosePlanTitle = "اختر الباقة" // choose_plan_title
    const val chooseRouterTitle = "اختر الراوتر" // choose_router_title

    // ---- add ----
    const val addPlan = "إضافة باقة" // add_plan
    const val addRouter = "إضافة راوتر" // add_router

    // ---- auth ----
    const val authUsermanager = "RADIUS + User Manager" // auth_usermanager

    // ---- a4 ----
    const val a4AutoFit = "ملاءمة تلقائية لمقاس الكرت حسب A4" // a4_auto_fit

    // ---- access ----
    const val accessPolicyPaidFeatureTitle = "ميزة متاحة بالوضع المدفوع" // access_policy_paid_feature_title
    const val accessPolicyQuotaTitle = "تم بلوغ الحد اليومي للكروت" // access_policy_quota_title
    const val accessPolicyUnavailableTitle = "تعذر التحقق من صلاحيات الاشتراك" // access_policy_unavailable_title

    // ---- background ----
    const val backgroundOperationCardProvisioning = "إضافة الكروت وتفعيلها" // background_operation_card_provisioning
    const val backgroundOperationDistributorAccounting = "تسجيل القيد المحاسبي للموزع" // background_operation_distributor_accounting

    // ---- batches ----
    const val batchesEmpty = "لا توجد دفعات. أنشئ دفعة للبدء." // batches_empty

    // ---- cancel ----
    const val cancel = "إلغاء" // cancel

    // ---- cards ----
    const val cardsCountPagesEmptyHint = "اجعل حقل عدد الصفحات فارغ لتغير" // cards_count_pages_empty_hint
    const val cardsPerPage = "عدد الكروت" // cards_per_page

    // ---- close ----
    const val close = "إغلاق" // close

    // ---- coming ----
    const val comingSoon = "قريباً." // coming_soon

    // ---- connecting ----
    const val connectingTo = "جارٍ الاتصال بـ {host}:{port}" // connecting_to

    // ---- delete ----
    const val delete = "حذف" // delete

    // ---- display ----
    const val displayUnit = "عرض الوحدة" // display_unit

    // ---- edit ----
    const val edit = "تعديل" // edit

    // ---- element ----
    const val elementLabel = "العنوان" // element_label
    const val elementLabelText = "نص العنوان" // element_label_text
    const val elementPosition = "مكان العنصر في الكرت" // element_position

    // ---- excel ----
    const val excelImportAnalyzing = "جارٍ قراءة الملف وفحص التكرار المحلي…" // excel_import_analyzing
    const val excelImportBatchAction = "استيراد الدفعة" // excel_import_batch_action
    const val excelImportButton = "استيراد ملف كروت" // excel_import_button
    const val excelImportCardType = "صنف الكرت" // excel_import_card_type
    const val excelImportChooseFile = "اختيار ملف الكروت" // excel_import_choose_file
    const val excelImportColumnLayout = "طريقة فصل الأعمدة" // excel_import_column_layout
    const val excelImportConfirm = "استيراد وإضافة للراوتر" // excel_import_confirm
    const val excelImportDone = "الدفعة #{batch_id}: تم استيراد {imported} كرت. MikroTik: نجح {succeeded}/{total} وفشل {failed}. تم تجاهل {skipped} بأمان." // excel_import_done
    const val excelImportDoneTitle = "اكتمل استيراد الكروت" // excel_import_done_title
    const val excelImportDuplicateFileCount = "مكرر داخل الملف" // excel_import_duplicate_file_count
    const val excelImportExistingCount = "موجود محليًا" // excel_import_existing_count
    const val excelImportFailedTitle = "فشل استيراد الكروت" // excel_import_failed_title
    const val excelImportFile = "الملف" // excel_import_file
    const val excelImportImporting = "جارٍ حفظ الكروت بعد التحقق…" // excel_import_importing
    const val excelImportInvalidCount = "صفوف غير صالحة" // excel_import_invalid_count
    const val excelImportLayoutCells = "خلايا منفصلة" // excel_import_layout_cells
    const val excelImportLayoutComma = "حقول نصية مفصولة" // excel_import_layout_comma
    const val excelImportModeLocal = "حفظ محلي فقط" // excel_import_mode_local
    const val excelImportModeMikrotik = "إضافة إلى MikroTik" // excel_import_mode_mikrotik
    const val excelImportModePrompt = "هل تريد حفظ الدفعة المستوردة محليًا أم إضافتها إلى MikroTik الآن؟" // excel_import_mode_prompt
    const val excelImportModeTitle = "اختر طريقة إضافة الدفعة المستوردة" // excel_import_mode_title
    const val excelImportPasswordColumn = "عمود كلمة المرور" // excel_import_password_column
    const val excelImportPasswordColumnNote = "سيُقرأ عمودا اسم المستخدم وكلمة المرور كما هما تمامًا، ويُسمح بخلايا كلمة مرور فارغة." // excel_import_password_column_note
    const val excelImportPasswordEmptyNote = "سيُقرأ عمود اسم المستخدم فقط، وتُحفظ كلمة المرور فارغة لكل كرت." // excel_import_password_empty_note
    const val excelImportPasswordFixedNote = "سيُقرأ عمود اسم المستخدم فقط، وتُطبق كلمة المرور الثابتة المدخلة على جميع الكروت." // excel_import_password_fixed_note
    const val excelImportPasswordSameNote = "سيُقرأ عمود اسم المستخدم فقط، وتكون كلمة المرور مساوية لاسم المستخدم." // excel_import_password_same_note
    const val excelImportPlan = "الباقة" // excel_import_plan
    const val excelImportPreviewTitle = "مراجعة استيراد الكروت" // excel_import_preview_title
    const val excelImportProvisioning = "جارٍ إضافة الكروت المستوردة إلى MikroTik…" // excel_import_provisioning
    const val excelImportReadyCount = "جاهز للاستيراد" // excel_import_ready_count
    const val excelImportRenderingPdf = "جارٍ إنشاء ملف PDF للدفعة المستوردة وحفظه…" // excel_import_rendering_pdf
    const val excelImportRepairAvailable = "يوجد عدد قليل من التكرارات ({count}) ويمكن استبدالها تلقائيًا بأسماء مستخدمين غير مستخدمة قبل الحفظ." // excel_import_repair_available
    const val excelImportRepairDuplicates = "استبدال المكرر بأرقام فريدة" // excel_import_repair_duplicates
    const val excelImportRepairedCount = "تم استبدال {count} اسم مستخدم مكرر تلقائيًا." // excel_import_repaired_count
    const val excelImportRowsFound = "صفوف البيانات" // excel_import_rows_found
    const val excelImportSaveLocalConfirm = "استيراد وحفظ محليًا" // excel_import_save_local_confirm
    const val excelImportSavedLocal = "الدفعة #{batch_id}: تم حفظ {imported} كرت محليًا وتجاهل {skipped}. يمكنك إضافتها إلى MikroTik لاحقًا من إدارة الدفعات." // excel_import_saved_local
    const val excelImportSavedLocalTitle = "تم حفظ الكروت محليًا" // excel_import_saved_local_title
    const val excelImportSetupHint = "تدعم الميزة PDF وExcel ‏(.xlsx/.xlsm) وCSV والملفات النصية (.txt). يُستخرج من PDF أرقام الكروت فقط ولا تُستورد منه كلمات المرور، وتُطبّق خيارات كلمة المرور الفارغة أو المطابقة للرقم أو الثابتة كالمعتاد. يمكن أن يحتوي الملف النصي اسم مستخدم واحدًا في كل سطر، أو حقلي اسم المستخدم وكلمة المرور مفصولين بفاصلة منقوطة أو فاصلة أو Tab أو |، مع دعم العناوين العربية والإنجليزية." // excel_import_setup_hint
    const val excelImportSheet = "ورقة العمل" // excel_import_sheet
    const val excelImportStepFile = "اختر ملف الكروت وراجعه" // excel_import_step_file
    const val excelImportStepMode = "اختر طريقة حفظ الدفعة" // excel_import_step_mode
    const val excelImportStepPlanType = "اختر الباقة وصنف الكرت" // excel_import_step_plan_type
    const val excelImportTabHint = "استورد ملف كروت موجودًا. يُفحص تكرار أسماء المستخدمين محليًا فقط، وفي User Manager تتم قراءة مسار القاعدة الرئيسية دون البحث في كروتها." // excel_import_tab_hint
    const val excelImportTitle = "استيراد كروت من PDF أو Excel أو ملف نصي" // excel_import_title
    const val excelImportUsernameColumn = "عمود اسم المستخدم" // excel_import_username_column

    // ---- font ----
    const val fontColor = "لون الخط" // font_color
    const val fontFamily = "نوع الخط" // font_family
    const val fontSettings = "إعدادات الخط" // font_settings
    const val fontSize = "حجم الخط" // font_size

    // ---- gap ----
    const val gapXMm = "أفقي (مم)" // gap_x_mm
    const val gapYMm = "رأسي (مم)" // gap_y_mm

    // ---- go ----
    const val goToCardDesigns = "الانتقال إلى تصاميم الكروت" // go_to_card_designs

    // ---- link ----
    const val linkPlanNow = "ربط الباقة الآن" // link_plan_now

    // ---- live ----
    const val livePreview = "معاينة حية" // live_preview

    // ---- loading ----
    const val loadingData = "جارٍ تحميل البيانات…" // loading_data

    // ---- logo ----
    const val logoHeightMm = "الطول (مم)" // logo_height_mm
    const val logoWidthMm = "العرض (مم)" // logo_width_mm

    // ---- margin ----
    const val marginXMm = "هامش أفقي (مم)" // margin_x_mm
    const val marginYMm = "هامش رأسي (مم)" // margin_y_mm

    // ---- msg ----
    const val msgBatchCreated = "تم إنشاء الدفعة." // msg_batch_created
    const val msgPdfSaved = "تم حفظ ملف PDF." // msg_pdf_saved
    const val msgPdfSavedOpened = "تم حفظ وفتح ملف PDF:" // msg_pdf_saved_opened
    const val msgSequenceShifted = "تم تعديل بداية التسلسل لتجنب التكرار: {old} -> {new}" // msg_sequence_shifted
    const val msgUmOfficialExportReady = "تم تجهيز ملف التصدير الرسمي لكروت User Manager: {path}" // msg_um_official_export_ready

    // ---- no ----
    const val no = "لا" // no

    // ---- page ----
    const val pageCols = "عدد الأعمدة" // page_cols
    const val pageData = "بيانات الصفحة" // page_data
    const val pageNote = "ملاحظة على الصفحة" // page_note
    const val pageNumbering = "ترقيم الصفحة" // page_numbering
    const val pageRows = "عدد الصفوف" // page_rows
    const val pageSpecs = "بيانات الصفحة" // page_specs

    // ---- pattern ----
    const val patternCountShort = "عدد الأرقام بالكرت" // pattern_count_short
    const val patternTypeShort = "النمط" // pattern_type_short

    // ---- pick ----
    const val pickImage = "اختيار صورة" // pick_image
    const val pickSaveFolder = "تحديد مسار الحفظ" // pick_save_folder

    // ---- position ----
    const val positionXMm = "الموضع الأفقي (مم)" // position_x_mm
    const val positionYMm = "الموضع الرأسي (مم)" // position_y_mm

    // ---- preview ----
    const val previewA4Pdf = "معاينة" // preview_a4_pdf
    const val previewCardKindDigits = "أرقام فقط" // preview_card_kind_digits
    const val previewCardKindLetters = "حروف فقط" // preview_card_kind_letters
    const val previewCardKindMixed = "حروف وأرقام" // preview_card_kind_mixed
    const val previewCardNumberKind = "اختر صنف الكرت" // preview_card_number_kind
    const val previewCardNumberLength = "عدد أرقام الكرت" // preview_card_number_length
    const val previewPdfHint = "يفتح ملف PDF لمشاهدة شكل الكروت النهائي قبل الطباعة." // preview_pdf_hint
    const val previewPlan = "باقة تجريبية" // preview_plan
    const val previewRouter = "راوتر تجريبي" // preview_router

    // ---- qr ----
    const val qrHeightMm = "طول الباركود (مم)" // qr_height_mm
    const val qrSizeMm = "حجم الباركود (مم)" // qr_size_mm
    const val qrWidthMm = "عرض الباركود (مم)" // qr_width_mm

    // ---- refresh ----
    const val refresh = "تحديث" // refresh

    // ---- regenerating ----
    const val regeneratingCards = "جارٍ إعادة توليد الكروت المكررة…" // regenerating_cards

    // ---- render ----
    const val renderPdf = "تصدير PDF" // render_pdf

    // ---- routers ----
    const val routersEmpty = "لا يوجد راوترات. أضف راوتر للبدء." // routers_empty

    // ---- save ----
    const val save = "حفظ" // save
    const val saveFileName = "اسم الملف" // save_file_name
    const val saveFileNameHint = "اكتب اسم الملف (اختياري)" // save_file_name_hint
    const val saveFolderBrowse = "استعراض" // save_folder_browse
    const val saveFolderContinue = "متابعة" // save_folder_continue
    const val saveFolderHint = "أدخل مسار المجلد" // save_folder_hint
    const val saveFolderTitle = "مجلد الحفظ" // save_folder_title

    // ---- search ----
    const val searchNoResults = "لا توجد نتائج مطابقة." // search_no_results

    // ---- sync ----
    const val syncCounter = "{done}/{total}" // sync_counter
    const val syncDone = " 😉 تمت المزامنة بنجاح 😉" // sync_done
    const val syncElapsed = "الوقت المستغرق: {time}" // sync_elapsed

    // ---- text ----
    const val textTemplate = "النص" // text_template

    // ---- verifying ----
    const val verifyingCards = "جارٍ التحقق من الكروت…" // verifying_cards

    // ---- voucher ----
    const val voucherUsername = "اسم المستخدم" // voucher_username

    // ---- yes ----
    const val yes = "نعم" // yes

    // ---- border ----
    const val borderColor = "لون الاطار" // border_color
    const val borderWidth = "حجم الاطار (مم)" // border_width

    // ---- card ----
    const val cardInspectionAction = "فحص الكرت" // card_inspection_action
    const val cardInspectionAddress = "عنوان الاستخدام" // card_inspection_address
    const val cardInspectionAddresses = "عناوين الاستخدام ({count})" // card_inspection_addresses
    const val cardInspectionAgain = "فحص آخر" // card_inspection_again
    const val cardInspectionArchiveTitle = "بيانات من الأرشيف" // card_inspection_archive_title
    const val cardInspectionCardNumber = "اسم المستخدم / التسلسل" // card_inspection_card_number
    const val cardInspectionCopyCustomer = "نسخ للعميل" // card_inspection_copy_customer
    const val cardInspectionLoading = "جارٍ جلب تفاصيل الكرت…" // card_inspection_loading
    const val cardInspectionNumberRequired = "أدخل اسم مستخدم أو رقماً تسلسلياً صحيحاً." // card_inspection_number_required
    const val cardInspectionOnline = "متصل الآن" // card_inspection_online
    const val cardInspectionPrompt = "أدخل اسم المستخدم أو الرقم التسلسلي للاطلاع على تفاصيل الكرت واستهلاكه." // card_inspection_prompt
    const val cardInspectionTitle = "فحص كرت" // card_inspection_title
    const val cardInspectionUnableTitle = "تعذر فحص هذا الكرت" // card_inspection_unable_title
    const val cardInspectionUnavailable = "غير متاح" // card_inspection_unavailable
    const val cardInspectionUnlimited = "غير محدود" // card_inspection_unlimited

    // ---- create ----
    const val createBatch = "إنشاء دفعة" // create_batch

    // ---- decrease ----
    const val decrease = "نقصان" // decrease

    // ---- err ----
    const val errNumberInvalid = "رقم غير صالح: {field}" // err_number_invalid

    // ---- increase ----
    const val increase = "زيادة" // increase

    // ---- new ----
    const val new = "جديد" // new

    // ---- preview ----
    const val preview = "معاينة" // preview

    // ---- provision ----
    const val provision = "تفعيل" // provision

    // ---- render ----
    const val renderPdfFailed = "تعذر تجهيز ملف الطباعة." // render_pdf_failed

    // ---- working ----
    const val working = "جارٍ التنفيذ…" // working

    // ---- accounting ----
    const val accountingFilterDevice = "الجهاز" // accounting_filter_device
    const val accountingGroupAllDevices = "كل الأجهزة" // accounting_group_all_devices
    const val accountingTotalSale = "إجمالي البيع" // accounting_total_sale

    // ---- advanced ----
    const val advancedActivate = "تفعيل" // advanced_activate
    const val advancedActivateTooltip = "يفحص التكرار ويصلح بيانات الكروت المتعارضة ثم يضيف الدفعة المؤجلة ويفعلها." // advanced_activate_tooltip
    const val advancedActivationDone = "تم تفعيل الدفعة المؤجلة: {succeeded}/{total}، فشل {failed}." // advanced_activation_done

    // ---- appbar ----
    const val appbarInternetConnected = "متصل" // appbar_internet_connected
    const val appbarInternetDisconnected = "غير متصل" // appbar_internet_disconnected

    // ---- batches ----
    const val batchesLoadFailedHint = "تعذر التحميل. اضغط تحديث للمحاولة مرة أخرى." // batches_load_failed_hint

    // ---- change ----
    const val changeBatchPlanCurrent = "الباقة الحالية: {name}" // change_batch_plan_current
    const val changeBatchPlanFinishing = "جارٍ إنهاء التعديل…" // change_batch_plan_finishing
    const val changeBatchPlanLoading = "جارٍ تعديل باقة الدفعة…" // change_batch_plan_loading
    const val changeBatchPlanProgress = "جارٍ تطبيق الباقة: {done}/{total}" // change_batch_plan_progress
    const val changeBatchPlanReport = "اليوزرمنجر: تم {succeeded}، فشل {failed}." // change_batch_plan_report

    // ---- clear ----
    const val clear = "مسح" // clear

    // ---- client ----
    const val clientApiContactInstagram = "إنستغرام" // client_api_contact_instagram

    // ---- cloud ----
    const val cloudCreate = "إنشاء كلاود" // cloud_create
    const val cloudCreating = "جاري إنشاء اتصال الكلاود…" // cloud_creating
    const val cloudReconfiguring = "جاري إعادة تجهيز الكلاود…" // cloud_reconfiguring
    const val cloudShort = "كلاود" // cloud_short

    // ---- copy ----
    const val copy = "نسخ" // copy
    const val copyDone = "تم النسخ." // copy_done
    const val copyFullRow = "نسخ الصف كامل" // copy_full_row
    const val copyRowOptionsTitle = "خيارات النسخ" // copy_row_options_title
    const val copyRowPreview = "معاينة الصف" // copy_row_preview
    const val copyUsername = "نسخ اسم المستخدم" // copy_username

    // ---- delete ----
    const val deleteByDateRangeChecking = "جارٍ التحقق من الكروت…" // delete_by_date_range_checking
    const val deleteByDateRangeConfirmPrompt = "هل تريد حذف {batches} دفعة ({cards} كرت) تم إنشاؤها بين {start} و {end}؟ سيتم حذفها من الراوتر ومن النظام." // delete_by_date_range_confirm_prompt
    const val deleteByDateRangeFrom = "من" // delete_by_date_range_from
    const val deleteByDateRangeLoading = "جارٍ حذف الكروت…" // delete_by_date_range_loading
    const val deleteByDateRangeTitle = "حذف الكروت حسب تاريخ الإنشاء" // delete_by_date_range_title
    const val deleteByDateRangeTo = "إلى" // delete_by_date_range_to
    const val deleteByDateRangeWithSales = "تنظيف السجلات المحلية مع حفظ الحسابات" // delete_by_date_range_with_sales
    const val deleteExpiredCards = "حذف الكروت المنتهية" // delete_expired_cards
    const val deleteExpiredCardsCardsCount = "{count} كرت منتهي" // delete_expired_cards_cards_count
    const val deleteExpiredCardsConfirmPrompt = "هل تريد حذف {count} من الكروت المنتهية من الراوتر؟" // delete_expired_cards_confirm_prompt
    const val deleteExpiredCardsConfirmTitle = "تأكيد حذف الكروت المنتهية" // delete_expired_cards_confirm_title
    const val deleteExpiredCardsConfirmWarning = "سيُعاد تشغيل الراوتر في النهاية، وقد تتوقف الخدمة مؤقتاً أثناء صيانة القاعدة وإعادة التشغيل." // delete_expired_cards_confirm_warning
    const val deleteExpiredCardsExecutionNote = "أبقِ هذه النافذة مفتوحة حتى يتم إرسال أمر إعادة تشغيل الراوتر." // delete_expired_cards_execution_note
    const val deleteExpiredCardsExecutionTitle = "جارٍ حذف الكروت المنتهية" // delete_expired_cards_execution_title
    const val deleteExpiredCardsFinishing = "جارٍ إنهاء الحذف…" // delete_expired_cards_finishing
    const val deleteExpiredCardsLoading = "جارٍ حذف الكروت المنتهية…" // delete_expired_cards_loading
    const val deleteExpiredCardsMaintenanceNotice = "سيتم حذف الكروت المنتهية، وإعادة بناء القاعدة، ثم إعادة تشغيل الراوتر." // delete_expired_cards_maintenance_notice
    const val deleteExpiredCardsProgress = "جارٍ الحذف: {done}/{total}" // delete_expired_cards_progress
    const val deleteExpiredCardsReport = "الراوتر: تم حذف {deleted}، غير موجود {missing}، فشل {failed}. تم حفظ سجل الحسابات المالي." // delete_expired_cards_report
    const val deleteExpiredCardsStageDbRebuild = "جارٍ إعادة بناء قاعدة بيانات User Manager…" // delete_expired_cards_stage_db_rebuild
    const val deleteExpiredCardsStageReboot = "جارٍ إرسال أمر إعادة تشغيل الراوتر…" // delete_expired_cards_stage_reboot
    const val deleteExpiredCardsStartProcess = "بدء العملية" // delete_expired_cards_start_process
    const val deleteExpiredCardsStepsTitle = "مسار التنفيذ" // delete_expired_cards_steps_title
    const val deleteExpiredCardsWithSales = "تنظيف السجلات المحلية مع حفظ الحسابات" // delete_expired_cards_with_sales
    const val deleteLocalAnyway = "حذف من النظام على أي حال" // delete_local_anyway
    const val deleteScriptBatchProgress = "دفعة سكربت الحذف {batch}" // delete_script_batch_progress
    const val deleteScriptRunning = "جارٍ تشغيل سكربت الحذف…" // delete_script_running

    // ---- err ----
    const val errBatchHasNoVouchers = "لا توجد كروت داخل هذه الدفعة." // err_batch_has_no_vouchers
    const val errBatchNotFound = "لم يتم العثور على الدفعة" // err_batch_not_found
    const val errBatchPlanModeMismatch = "يجب أن تكون الباقة الجديدة بنفس نوع المصادقة للباقة الحالية." // err_batch_plan_mode_mismatch
    const val errBatchPlanRemoteFailed = "فشل تعديل بعض الكروت إلى الباقة الجديدة في اليوزرمنجر. لم يتم تعديل باقة الدفعة في النظام." // err_batch_plan_remote_failed
    const val errBatchPlanSame = "الدفعة مرتبطة بهذه الباقة بالفعل." // err_batch_plan_same
    const val errCardNotFound = "لم يتم العثور على الكرت في سجلات البرنامج." // err_card_not_found
    const val errDateFuture = "لا يمكن اختيار تواريخ مستقبلية." // err_date_future
    const val errDateInvalid = "تاريخ/وقت غير صحيح. استخدم YYYY-MM-DD أو YYYY-MM-DD HH:MM" // err_date_invalid
    const val errDateRangeInvalid = "يجب أن يكون (إلى) بعد (من)." // err_date_range_invalid
    const val errNoAlternativePlans = "لا توجد باقات بديلة متاحة لهذه الدفعة." // err_no_alternative_plans
    const val errNoCardsInRange = "لا توجد كروت ضمن هذا النطاق." // err_no_cards_in_range
    const val errNoExpiredCards = "لا توجد كروت منتهية للحذف." // err_no_expired_cards
    const val errProvisionSyncRequiredFirst = "قم بعمل مزامنة جديدة لهذا الراوتر أولًا. الاستكمال الآمن سيفحص محليًا بعد المزامنة." // err_provision_sync_required_first
    const val errSelectRouterPlanFirst = "اختر الراوتر والباقه أولاً" // err_select_router_plan_first
    const val errUmAddedDateFtpRequired = "الحذف بتاريخ الإضافة متاح فقط عند مزامنة اليوزرمنجر عبر FTP." // err_um_added_date_ftp_required
    const val errUmAddedDateV7Unsupported = "الحذف بتاريخ الإضافة غير مدعوم في الإصدار السابع." // err_um_added_date_v7_unsupported

    // ---- expired ----
    const val expiredAccountingMigrationRequired = "تم إيقاف الحذف لأن الترحيل المالي المحلي غير مكتمل. سجلات الكروت الناقصة: {missing_cards}. الجلسات المحلية المُرحّلة: {sessions_saved}/{sessions_expected}. نفّذ الخطوة الأولى «الترحيل المحلي للحسابات المالية» ثم أعد المحاولة." // expired_accounting_migration_required
    const val expiredBackupCancel = "إلغاء" // expired_backup_cancel
    const val expiredBackupSkipStep = "تجاهل النسخة والمتابعة" // expired_backup_skip_step
    const val expiredBackupSkipped = "تم تجاهل خطوة النسخة الاحتياطية." // expired_backup_skipped
    const val expiredBackupStorageLowMessage = "المساحة الحرة: {free}. المطلوب تقريباً: {required}. حجم قاعدة User Manager: {db_size}. يمكنك تجاهل خطوة النسخة الاحتياطية والمتابعة يدوياً." // expired_backup_storage_low_message
    const val expiredBackupStorageLowTitle = "المساحة غير كافية للنسخة الاحتياطية" // expired_backup_storage_low_title
    const val expiredMaintenanceBusyBlocked = "انتظر حتى تنتهي خطوة الحذف الحالية." // expired_maintenance_busy_blocked
    const val expiredMaintenanceConfirmStepAction = "تأكيد وتنفيذ" // expired_maintenance_confirm_step_action
    const val expiredMaintenanceConfirmStepPrompt = "هل تريد تنفيذ هذه الخطوة: {step}؟" // expired_maintenance_confirm_step_prompt
    const val expiredMaintenanceConfirmStepTitle = "تأكيد خطوة الحذف" // expired_maintenance_confirm_step_title
    const val expiredMaintenanceConnectionFailed = "فشل اختبار الاتصال بالراوتر أثناء تنفيذ عملية الحذف." // expired_maintenance_connection_failed
    const val expiredMaintenanceCountFailed = "تعذر تحميل عدد الكروت المنتهية. أعد فتح الصفحة للمحاولة مرة أخرى." // expired_maintenance_count_failed
    const val expiredMaintenanceDone = "تم" // expired_maintenance_done
    const val expiredMaintenanceErrorRecoveryAck = "فهمت" // expired_maintenance_error_recovery_ack
    const val expiredMaintenanceFailed = "فشل" // expired_maintenance_failed
    const val expiredMaintenanceLastDone = "آخر خطوة مكتملة: {step}" // expired_maintenance_last_done
    const val expiredMaintenanceLastFailed = "فشلت الخطوة: {step}" // expired_maintenance_last_failed
    const val expiredMaintenanceNoRouter = "اختر الراوتر قبل تنفيذ الصيانة." // expired_maintenance_no_router
    const val expiredMaintenancePageSubtitle = "نفّذ كل خطوة يدوياً بالترتيب. أثناء تنفيذ أي خطوة سيتم تعطيل بقية الأزرار." // expired_maintenance_page_subtitle
    const val expiredMaintenancePageTitle = "حذف الكروت المنتهية" // expired_maintenance_page_title
    const val expiredMaintenancePeakWarning = "يُنصح بتنفيذ الصيانة خارج أوقات الذروة؛ فقد تتأثر الخدمة أثناء بناء القاعدة أو إعادة تشغيل الراوتر." // expired_maintenance_peak_warning
    const val expiredMaintenancePending = "بانتظار التنفيذ" // expired_maintenance_pending
    const val expiredMaintenanceReady = "جاهز لتنفيذ خطوات حذف الكروت المنتهية." // expired_maintenance_ready
    const val expiredMaintenanceRebuildSlowWait = "إعادة بناء القاعدة استغرقت وقتاً أطول من المعتاد. انتظر رد الراوتر قبل بدء خطوة أخرى." // expired_maintenance_rebuild_slow_wait
    const val expiredMaintenanceRunStep = "تنفيذ الخطوة" // expired_maintenance_run_step
    const val expiredMaintenanceRunning = "جارٍ التنفيذ: {step}" // expired_maintenance_running
    const val expiredMaintenanceStepBackupDesc = "يتم حفظ نسخة احتياطية من قاعدة User Manager قبل حذف الكروت المنتهية." // expired_maintenance_step_backup_desc
    const val expiredMaintenanceStepBackupTitle = "أخذ نسخة احتياطية" // expired_maintenance_step_backup_title
    const val expiredMaintenanceStepDbRebuildDesc = "يعيد بناء قاعدة User Manager بعد الحذف." // expired_maintenance_step_db_rebuild_desc
    const val expiredMaintenanceStepDbRebuildTitle = "إعادة بناء قاعدة User Manager" // expired_maintenance_step_db_rebuild_title
    const val expiredMaintenanceStepDelete = "حذف الكروت المنتهية" // expired_maintenance_step_delete
    const val expiredMaintenanceStepDeleteDesc = "سيتم حذف الكروت المنتهية وعددها {count}." // expired_maintenance_step_delete_desc
    const val expiredMaintenanceStepFinancialMigrationDesc = "يرحّل الكروت المنتهية وجلساتها المحفوظة محلياً إلى الحسابات المالية دون الاتصال بالراوتر، وإعادة التنفيذ تحدّث السجلات نفسها بلا تكرار." // expired_maintenance_step_financial_migration_desc
    const val expiredMaintenanceStepFinancialMigrationTitle = "ترحيل محلي للحسابات المالية" // expired_maintenance_step_financial_migration_title
    const val expiredMaintenanceStepRebootDesc = "يرسل أمر إعادة تشغيل الراوتر بعد الصيانة." // expired_maintenance_step_reboot_desc
    const val expiredMaintenanceStepRebootTitle = "إعادة تشغيل الراوتر" // expired_maintenance_step_reboot_title

    // ---- export ----
    const val exportExcel = "تصدير Excel" // export_excel
    const val exportNumbersOnly = "تصدير الأرقام فقط" // export_numbers_only
    const val exportText = "تصدير ملف نصي" // export_text

    // ---- grocery ----
    const val groceryLedgerTitle = "دفتر حساب بقالات" // grocery_ledger_title

    // ---- hotspot ----
    const val hotspotCardDeleteAction = "حذف كرت Hotspot" // hotspot_card_delete_action
    const val hotspotCardDeleteConfirmPrompt = "هل تريد حذف الكرت {username} من راوتر Hotspot ومن سجلات البرنامج؟" // hotspot_card_delete_confirm_prompt
    const val hotspotCardDeleteConfirmTitle = "تأكيد حذف كرت Hotspot" // hotspot_card_delete_confirm_title
    const val hotspotCardDeleteFailed = "تعذر حذف كرت Hotspot." // hotspot_card_delete_failed
    const val hotspotCardDeleteSuccess = "تم حذف كرت Hotspot ‏{username}." // hotspot_card_delete_success
    const val hotspotCardRenewAction = "تجديد الكرت" // hotspot_card_renew_action
    const val hotspotCardRenewNoPlans = "لا توجد باقات Hotspot صالحة لهذا الراوتر." // hotspot_card_renew_no_plans
    const val hotspotCardRenewPlanRequired = "يجب تحديد باقة Hotspot قبل المتابعة." // hotspot_card_renew_plan_required
    const val hotspotCardShareAction = "مشاركة الكرت" // hotspot_card_share_action
    const val hotspotDeleteExpiredAction = "حذف الكروت" // hotspot_delete_expired_action
    const val hotspotDeleteExpiredConfirmNote = "سيتم حذف الكروت المنتهية من الراوتر مع الاحتفاظ بسجلها في أرشيف وحسابات الهوتسبوت." // hotspot_delete_expired_confirm_note
    const val hotspotDeleteExpiredConfirmTitle = "حذف كروت الهوتسبوت المنتهية" // hotspot_delete_expired_confirm_title
    const val hotspotDeleteExpiredMissingIds = "سيبقى {count} كرت دون حذف. زامن كروت الهوتسبوت ثم أعد المحاولة." // hotspot_delete_expired_missing_ids
    const val hotspotDeleteExpiredRunning = "جارٍ حذف كروت الهوتسبوت المنتهية…" // hotspot_delete_expired_running
    const val hotspotDeleteExpiredSyncRequired = "زامن كروت الهوتسبوت أولاً، ثم أعد محاولة حذف الكروت المنتهية." // hotspot_delete_expired_sync_required
    const val hotspotHintCreateOpensPdf = "بعد إنشاء الدفعة سيتم توليد وفتح ملف PDF تلقائياً، ثم اضغط (تفعيل) لإضافة المستخدمين للراوتر." // hotspot_hint_create_opens_pdf
    const val hotspotLimitsBatchScopeNote = "سيتم تغيير جميع كروت دفعة الهوستبوت المحددة فقط." // hotspot_limits_batch_scope_note
    const val hotspotLimitsScopeNote = "سيتم تغيير كروت الهوستبوت المحددة فقط." // hotspot_limits_scope_note
    const val hotspotRouterCardsChangeProfile = "تغيير بروفايل الهوستبوت" // hotspot_router_cards_change_profile
    const val hotspotRouterCardsProfileChoose = "اختر بروفايل الهوستبوت." // hotspot_router_cards_profile_choose
    const val hotspotRouterCardsProfileConfirm = "هل تريد تطبيق بروفايل الهوستبوت المحدد على الكروت المحددة وعددها {count}؟ سيتغير اسم البروفايل وسرعة التحميل والرفع وعدد المستخدمين المتزامنين، ولن تتغير حدود الاستهلاك." // hotspot_router_cards_profile_confirm
    const val hotspotRouterCardsProfileDefaultValue = "إعداد البروفايل الافتراضي" // hotspot_router_cards_profile_default_value
    const val hotspotRouterCardsProfileDone = "النتيجة: تم تعديل {updated}، دون تغيير {unchanged}، تم تجاهل {skipped}، فشل {failed}." // hotspot_router_cards_profile_done
    const val hotspotRouterCardsProfileEffectNote = "تغيير البروفايل يغيّر اسم البروفايل وسرعة التحميل والرفع وعدد المستخدمين المتزامنين المسموح بهم لكل كرت." // hotspot_router_cards_profile_effect_note
    const val hotspotRouterCardsProfileLoading = "جارٍ تغيير بروفايلات كروت الهوستبوت المحددة…" // hotspot_router_cards_profile_loading
    const val hotspotRouterCardsProfileOptionDetails = "السرعة: {rate} • المستخدمون المتزامنون: {shared}" // hotspot_router_cards_profile_option_details
    const val hotspotRouterCardsProfilePicker = "بروفايل الهوستبوت" // hotspot_router_cards_profile_picker
    const val hotspotRouterCardsProfileProgress = "جارٍ تعديل البروفايلات: {done}/{total}" // hotspot_router_cards_profile_progress
    const val hotspotRouterCardsProfileScopeNote = "لن تتغير حدود الاستهلاك: الصلاحية ووقت الاستخدام وكمية التحميل ستبقى كما هي." // hotspot_router_cards_profile_scope_note
    const val hotspotSingleCardPlanSearch = "ابحث في باقات Hotspot…" // hotspot_single_card_plan_search
    const val hotspotSyncUsersBrief = "مستخدمو الراوتر: {remote}. تم الاستيراد: {imported}. تمت المطابقة: {matched}." // hotspot_sync_users_brief

    // ---- info ----
    const val info = "تنبيه" // info

    // ---- ip ----
    const val ipBindingsTitle = "قائمة الحظر IP Bindings" // ip_bindings_title

    // ---- lang ----
    const val langAr = "العربية" // lang_ar
    const val langEn = "English" // lang_en

    // ---- local ----
    const val localRouterSyncAccountTitle = "الوصول إلى دفتر الشبكة" // local_router_sync_account_title
    const val localRouterSyncContinue = "متابعة" // local_router_sync_continue
    const val localRouterSyncCounter = "{done}/{total}" // local_router_sync_counter
    const val localRouterSyncSuccess = "اكتملت مزامنة بيانات التطبيق المحلية بنجاح." // local_router_sync_success
    const val localRouterSyncSuccessHint = "تم تحديث البيانات المحلية لهذا الراوتر." // local_router_sync_success_hint
    const val localRouterSyncTitle = "مزامنة بيانات التطبيق المحلية" // local_router_sync_title

    // ---- menu ----
    const val menuReadOnly = "للقراءة فقط" // menu_read_only

    // ---- mikrotik ----
    const val mikrotikManagementTitle = "إدارة المايكروتك" // mikrotik_management_title

    // ---- msg ----
    const val msgBatchDeleted = "تم حذف الدفعة." // msg_batch_deleted
    const val msgBatchPlanChanged = "تم تعديل باقة الدفعة." // msg_batch_plan_changed
    const val msgDeletedByDateRange = "تم حذف {batches} دفعة ({cards} كرت)." // msg_deleted_by_date_range
    const val msgExpiredCardsDeleted = "تم حذف الكروت المنتهية." // msg_expired_cards_deleted
    const val msgSyncBackBlocked = "المزامنة ما زالت تعمل. انتظر حتى تنتهي قبل الرجوع." // msg_sync_back_blocked

    // ---- netwatch ----
    const val netwatchMonitorNeighborActions = "إجراءات الجهاز" // netwatch_monitor_neighbor_actions
    const val netwatchMonitorTitle = "مراقبة الأجهزة" // netwatch_monitor_title

    // ---- pagination ----
    const val paginationFirst = "الصفحة الأولى" // pagination_first
    const val paginationLast = "الصفحة الأخيرة" // pagination_last
    const val paginationNext = "التالي" // pagination_next
    const val paginationPrevious = "السابق" // pagination_previous

    // ---- provision ----
    const val provisionBatchAlreadyDone = "هذه الدفعة مفعّلة بالكامل بالفعل." // provision_batch_already_done
    const val provisionConfirmAction = "تفعيل" // provision_confirm_action
    const val provisionConfirmPrompt = "سيتم الاتصال بالراوتر وتفعيل جميع الكروت في الدفعة المحددة. هل تريد المتابعة؟" // provision_confirm_prompt
    const val provisionConfirmTitle = "تأكيد التفعيل" // provision_confirm_title
    const val provisionDoneReadonly = "تم التفعيل" // provision_done_readonly
    const val provisionProgress = "جارٍ التفعيل: {done}/{total}" // provision_progress
    const val provisionReconcile = "مطابقة" // provision_reconcile
    const val provisionReconcileDone = "انتهت المطابقة: مكتمل {completed}، يحتاج مزامنة {sync_required}، يحتاج إضافة {needs_add}، يحتاج تفعيل {needs_activation}، تعارض {conflict}." // provision_reconcile_done
    const val provisionReconcileTooltip = "تصنيف هذه الدفعة من آخر مزامنة محلية بدون استعلامات على المايكروتك." // provision_reconcile_tooltip
    const val provisionSafeResume = "استكمال آمن" // provision_safe_resume
    const val provisionSafeResumeLoading = "جارٍ استكمال الدفعة بأمان…" // provision_safe_resume_loading
    const val provisionSafeResumeTooltip = "إضافة الكروت غير الموجودة فقط وتفعيل الموجودة غير المفعلة فقط." // provision_safe_resume_tooltip

    // ---- purchase ----
    const val purchaseRequestImagePickFailed = "تعذر اختيار صورة الإيداع." // purchase_request_image_pick_failed
    const val purchaseRequestImageRequired = "اختر صورة الإيداع أولاً." // purchase_request_image_required
    const val purchaseRequestShareFailed = "تم حفظ الطلب لكن تعذر فتح نافذة المشاركة. يمكنك إعادة مشاركة الصورة من تبويب طلباتي." // purchase_request_share_failed

    // ---- renewal ----
    const val renewalInvoiceAccountNumber = "رقم الحساب" // renewal_invoice_account_number

    // ---- router ----
    const val routerCpu = "المعالج" // router_cpu
    const val routerDeleteFailed = "تعذر إكمال الحذف من الراوتر. تحقق من الاتصال ثم حاول مرة أخرى." // router_delete_failed
    const val routerInfoRefreshFailed = "فشل تحديث معلومات الراوتر." // router_info_refresh_failed
    const val routerInfoRefreshed = "تم تحديث معلومات الراوتر." // router_info_refreshed
    const val routerInfoRefreshing = "جاري تحديث معلومات الراوتر…" // router_info_refreshing
    const val routerInfoSelectRouter = "اختر راوتر لعرض معلوماته." // router_info_select_router
    const val routerNeighborsEmpty = "لا توجد أجهزة ظاهرة حالياً في IP > Neighbor." // router_neighbors_empty
    const val routerNeighborsSelectRouter = "اختر راوتر لعرض بيانات IP > Neighbor." // router_neighbors_select_router
    const val routerNeighborsTableHint = "اسحب الجدول أفقياً لعرض جميع حقول Neighbor التي أعادها الراوتر." // router_neighbors_table_hint
    const val routerNeighborsTitle = "الأجهزة المتصلة" // router_neighbors_title
    const val routerNeighborsTotal = "إجمالي الأجهزة: {count}" // router_neighbors_total
    const val routerTemperature = "الحرارة" // router_temperature
    const val routerVersion = "اصدار الراوتر" // router_version

    // ---- service ----
    const val serviceAddPlaceholder = "إضافة خدمة" // service_add_placeholder
    const val serviceAddPlaceholderHint = "مكان مخصص لخدمة مستقبلية" // service_add_placeholder_hint

    // ---- settings ----
    const val settingsBackupsSubtitle = "تصفّح ملفات قاعدة البيانات المحفوظة عند مزامنة الراوتر المحدد." // settings_backups_subtitle

    // ---- single ----
    const val singleCardServiceTitle = "إضافة كرت واحد" // single_card_service_title

    // ---- temporary ----
    const val temporaryCardBackgroundAction = "تعديل خلفية الكرت مؤقت" // temporary_card_background_action
    const val temporaryCardBackgroundBatchDefault = "خلفية الدفعة الافتراضية — {name}" // temporary_card_background_batch_default
    const val temporaryCardBackgroundDefaultName = "القالب الافتراضي" // temporary_card_background_default_name
    const val temporaryCardBackgroundEmpty = "هذا القالب لا يحتوي على خلفية مفعّلة." // temporary_card_background_empty
    const val temporaryCardBackgroundNote = "تُستخدم في ملف PDF الحالي فقط، ولن يتغير قالب الدفعة أو أي إعداد محفوظ." // temporary_card_background_note
    const val temporaryCardBackgroundSelected = "الخلفية المختارة: {name}" // temporary_card_background_selected
    const val temporaryCardBackgroundTemplate = "قالب الخلفية" // temporary_card_background_template

    // ---- theme ----
    const val themeToggleToDark = "تحويل إلى الوضع الداكن" // theme_toggle_to_dark
    const val themeToggleToLight = "تحويل إلى الوضع الفاتح" // theme_toggle_to_light

    // ---- um ----
    const val umAdvancedAccessBlockedTitle = "ميزة متقدم في اليوزرمنجر مقفلة" // um_advanced_access_blocked_title
    const val umAdvancedAccessRequirements = "تتطلب هذه الميزة تسجيل الدخول عبر IP أو كلاود MkCards واكتمال مزامنة اليوزرمنجر." // um_advanced_access_requirements
    const val umAdvancedDeepMaintenance = "حذف بتاريخ الإضافة لليوزرمنجر" // um_advanced_deep_maintenance
    const val umAdvancedExternalRepairs = "إصلاح أخطاء البرامج الخارجية" // um_advanced_external_repairs
    const val umAdvancedExternalRepairsSubtitle = "استورد كروت التطبيقات الخارجية وقارنها بجميع الكروت من الراوتر، ثم أدرها وأعد تفعيل المفقود منها من دفعات الكروت." // um_advanced_external_repairs_subtitle
    const val umAdvancedExternalRepairsTitle = "إصلاح أخطاء البرامج الخارجية" // um_advanced_external_repairs_title
    const val umCardDeleteAction = "حذف الكرت" // um_card_delete_action
    const val umCardRenewAction = "تجديد الكرت" // um_card_renew_action
    const val umCardRenewPlanRequired = "يجب تحديد الباقة قبل المتابعة." // um_card_renew_plan_required
    const val umCardShareAction = "مشاركة الكرت" // um_card_share_action
    const val umDeepColAddedAt = "تاريخ الإضافة" // um_deep_col_added_at
    const val umDeepColCustomer = "العميل" // um_deep_col_customer
    const val umDeepColProfile = "الباقة" // um_deep_col_profile
    const val umDeepColStatus = "الحالة" // um_deep_col_status
    const val umDeepColUsername = "اسم المستخدم" // um_deep_col_username
    const val umDeepCopyDialogHint = "اختر البيانات التي تريد نسخها من هذا الصف." // um_deep_copy_dialog_hint
    const val umDeepCopyPreview = "معاينة الصف" // um_deep_copy_preview
    const val umDeepDeleteConfirmFrom = "من: {value}" // um_deep_delete_confirm_from
    const val umDeepDeleteConfirmPrompt = "أنت على وشك حذف {count} من كروت اليوزرمنجر ضمن هذا النطاق الدقيق." // um_deep_delete_confirm_prompt
    const val umDeepDeleteConfirmTitle = "تأكيد حذف الكروت المحددة" // um_deep_delete_confirm_title
    const val umDeepDeleteConfirmTo = "إلى: {value}" // um_deep_delete_confirm_to
    const val umDeepDeleteIrreversibleWarning = "تحذير نهائي: ستُحذف الكروت نهائياً من الراوتر (User Manager)، وستُؤرشف في التخزين المحلي داخل MkCards لتختفي من قوائم الكروت الحالية. لا يمكن التراجع عن حذفها من الراوتر بعد التأكيد." // um_deep_delete_irreversible_warning
    const val umDeepDeleteReport = "تم حذف {deleted}، غير موجود {missing}، فشل {failed}. تم حفظ سجلات الحسابات." // um_deep_delete_report
    const val umDeepDeleteSelected = "حذف الكروت المحددة" // um_deep_delete_selected
    const val umDeepFilterClear = "مسح الفلتر" // um_deep_filter_clear
    const val umDeepFilterFailedSafe = "تعذر تحميل الكروت. تحقق من مزامنة اليوزرمنجر ثم أعد المحاولة." // um_deep_filter_failed_safe
    const val umDeepFilterHour = "الساعة" // um_deep_filter_hour
    const val umDeepFilterLoading = "جارٍ تحميل الكروت المطابقة…" // um_deep_filter_loading
    const val umDeepFilterMinute = "الدقيقة" // um_deep_filter_minute
    const val umDeepFilterRequired = "أدخل تاريخ ووقت بداية ونهاية صالحين." // um_deep_filter_required
    const val umDeepFilterRouterChanged = "تم تغيير الراوتر المحدد. اضغط عرض مرة أخرى قبل حذف الكروت." // um_deep_filter_router_changed
    const val umDeepFilterSecond = "الثانية" // um_deep_filter_second
    const val umDeepFilterShow = "عرض" // um_deep_filter_show
    const val umDeepInitialHint = "حدد نطاقاً دقيقاً لتاريخ ووقت الإضافة ثم اضغط عرض." // um_deep_initial_hint
    const val umDeepMaintenanceSubtitle = "اعرض الكروت ضمن نطاق دقيق لتاريخ ووقت الإضافة؛ جميع النتائج المطابقة تدخل في خطوة الحذف." // um_deep_maintenance_subtitle
    const val umDeepMaintenanceTitle = "حذف بتاريخ الإضافة لليوزرمنجر" // um_deep_maintenance_title
    const val umDeepNoResults = "لا توجد كروت يوزرمنجر ضمن نطاق التاريخ والوقت المحدد." // um_deep_no_results
    const val umDeepPageStatus = "صفحة {page} من {pages}" // um_deep_page_status
    const val umDeepPickerDateSection = "التاريخ" // um_deep_picker_date_section
    const val umDeepPickerTimeSection = "الوقت" // um_deep_picker_time_section
    const val umDeepResultsCount = "الكروت المطابقة: {count}" // um_deep_results_count
    const val umDeepSelectCardsFirst = "اعرض أولاً نطاق تاريخ ووقت يحتوي على كرت واحد على الأقل." // um_deep_select_cards_first
    const val umDeepStatusActive = "فعال" // um_deep_status_active
    const val umDeepStatusDisabled = "معطل" // um_deep_status_disabled
    const val umDeepStatusExpired = "منتهي" // um_deep_status_expired
    const val umDeepStepDone = "اكتملت الخطوة: {step}" // um_deep_step_done
    const val umDeepStepFailed = "فشلت الخطوة: {step}" // um_deep_step_failed
    const val umDeepStepFailedSafe = "تعذر إكمال الخطوة. تحقق من الاتصال ومزامنة اليوزرمنجر ثم أعد المحاولة." // um_deep_step_failed_safe
    const val umDeepStepUnavailableForCount = "هذه الخطوة غير مطلوبة للعدد الحالي من الكروت." // um_deep_step_unavailable_for_count
    const val umDeepStepsSubtitle = "خذ نسخة احتياطية ثم احذف الكروت المطابقة. تُنفّذ كل خطوة بشكل مستقل دون تغيير حالة الهوتسبوت." // um_deep_steps_subtitle
    const val umDeepStepsTitle = "خطوات الحذف المستقلة" // um_deep_steps_title
    const val umExternalRepairsImportMore = "استيراد ملف كروت آخر" // um_external_repairs_import_more
    const val umInterfacesLoadingAfterSync = "جارٍ تحميل بيانات الواجهات بعد المزامنة..." // um_interfaces_loading_after_sync
    const val umRouterCardsDeleteConfirm = "هل تريد حذف الكروت المحددة وعددها {count} نهائيًا؟" // um_router_cards_delete_confirm
    const val umRouterCardsDeleteDone = "تم حذف {deleted}، غير موجود {missing}، فشل {failed}." // um_router_cards_delete_done
    const val umRouterCardsDeleteProgress = "جارٍ حذف الكروت: {done}/{total}" // um_router_cards_delete_progress
    const val umRouterCardsOperationFailed = "تعذر إكمال العملية. حدّث القائمة ثم أعد المحاولة." // um_router_cards_operation_failed
    const val umRouterCardsProfileActive = "بروفايل مفعّل (سيُتجاهل): {count}" // um_router_cards_profile_active
    const val umRouterCardsProfileApply = "تطبيق البروفايلات" // um_router_cards_profile_apply
    const val umRouterCardsProfileChoose = "اختر بروفايل للكروت التي لا تملك بروفايل." // um_router_cards_profile_choose
    const val umRouterCardsProfileConfirm = "هل تريد معالجة الكروت المحددة وعددها {count}؟ سيُضاف بروفايل إلى {added}، ويُفعّل البروفايل الموجود لعدد {activated}، ويُتجاهل {ignored} كرتًا مفعّلًا، ويُستبعد {expired} كرتًا منتهيًا له استخدام." // um_router_cards_profile_confirm
    const val umRouterCardsProfileDone = "النتيجة: تمت إضافة {added}، وتفعيل {activated}، وتجاهل {ignored}، وفشل {failed}." // um_router_cards_profile_done
    const val umRouterCardsProfileExpired = "منتهي بسبب الاستخدام (سيُستبعد): {count}" // um_router_cards_profile_expired
    const val umRouterCardsProfileInactive = "بروفايل غير مفعّل: {count}" // um_router_cards_profile_inactive
    const val umRouterCardsProfileLoading = "جارٍ إضافة البروفايلات وتفعيلها…" // um_router_cards_profile_loading
    const val umRouterCardsProfileMissing = "تعذر معالجته: {count}" // um_router_cards_profile_missing
    const val umRouterCardsProfilePicker = "بروفايل الكروت التي لا تملك بروفايل" // um_router_cards_profile_picker
    const val umRouterCardsProfileProgress = "جارٍ معالجة البروفايلات: {done}/{total}" // um_router_cards_profile_progress
    const val umRouterCardsProfileResultsHint = "كل كرت استخدامه أكبر من صفر يُصنّف منتهيًا ويُستبعد. أما الكروت غير المستخدمة فيُتجاهل منها ذو البروفايل المفعّل، ويُفعّل البروفايل غير المفعّل، ويُضاف البروفايل المختار لمن لا يملك بروفايل." // um_router_cards_profile_results_hint
    const val umRouterCardsProfileResultsTitle = "نتائج تصنيف البروفايلات" // um_router_cards_profile_results_title
    const val umRouterCardsProfileWithout = "بدون بروفايل: {count}" // um_router_cards_profile_without
    const val umRouterCardsSelect = "تحديد" // um_router_cards_select
    const val umRouterCardsSelectAll = "تحديد الكل" // um_router_cards_select_all
    const val umRouterCardsSelectFirst = "حدد كرتًا واحدًا أو أكثر أولًا." // um_router_cards_select_first
    const val umRouterCardsSelectedSummary = "الكروت المحددة: {count}" // um_router_cards_selected_summary
    const val umSessionBlockConfirmAction = "تأكيد الحظر" // um_session_block_confirm_action
    const val umSessionBlockConfirmPrompt = "هل تريد حظر {mac}؟ \\n النطاق: {scope} \\n السبب: {reason} \\n سيتم فصل الجلسة النشطة فوراً." // um_session_block_confirm_prompt
    const val umSessionBlockConfirmTitle = "تأكيد حظر عنوان MAC" // um_session_block_confirm_title
    const val umSessionBlockConnecting = "جارٍ حظر عنوان MAC..." // um_session_block_connecting
    const val umSessionBlockConnectingSubtitle = "جارٍ تطبيق الحظر على {mac}" // um_session_block_connecting_subtitle
    const val umSessionBlockDeviceId = "جهاز الجلسة" // um_session_block_device_id
    const val umSessionBlockFailed = "تعذر حظر عنوان MAC" // um_session_block_failed
    const val umSessionBlockMacAction = "حظر عنوان MAC الحالي" // um_session_block_mac_action
    const val umSessionBlockMacTitle = "حظر عنوان MAC" // um_session_block_mac_title
    const val umSessionBlockNext = "متابعة" // um_session_block_next
    const val umSessionBlockReasonEmpty = "لم يتم إدخال سبب" // um_session_block_reason_empty
    const val umSessionBlockReasonHint = "ملاحظة اختيارية تُحفظ مع سجل الحظر في MikroTik" // um_session_block_reason_hint
    const val umSessionBlockReasonLabel = "سبب الحظر (Comment)" // um_session_block_reason_label
    const val umSessionBlockScopeDevice = "هذا الجهاز فقط" // um_session_block_scope_device
    const val umSessionBlockScopeDeviceHint = "حظر الجهاز على خادم Hotspot المستخدم في هذه الجلسة فقط." // um_session_block_scope_device_hint
    const val umSessionBlockScopeLabel = "اختر نطاق الحظر" // um_session_block_scope_label
    const val umSessionBlockScopeNetwork = "الشبكة كاملة" // um_session_block_scope_network
    const val umSessionBlockScopeNetworkHint = "حظر الجهاز على جميع خوادم Hotspot في الراوتر الحالي." // um_session_block_scope_network_hint
    const val umSessionBlockSuccess = "تم حظر عنوان MAC ‏{mac} بنجاح" // um_session_block_success
    const val umSessionFilterFrom = "من تاريخ" // um_session_filter_from
    const val umSessionFilterTo = "إلى تاريخ" // um_session_filter_to
    const val umSessionMacAddress = "عنوان MAC" // um_session_mac_address
    const val umSessionUser = "المستخدم" // um_session_user
    const val umSingleCardPlanSearch = "ابحث في الباقات…" // um_single_card_plan_search

    // ---- unknown ----
    const val unknown = "غير معروف" // unknown

    // ---- urgent ----
    const val urgentCardsTitle = "⚡️كروت مستعجلة⚡️" // urgent_cards_title

    // ---- usermanager ----
    const val usermanagerServicesTitle = "خدمات اليوزرمنجر" // usermanager_services_title

    // ---- voucher ----
    const val voucherPassword = "كلمة المرور" // voucher_password
    const val voucherPreviousSerial = "الرقم السابق: {serial}" // voucher_previous_serial
    const val voucherPreviousSerialCompact = "{serial} (السابق)" // voucher_previous_serial_compact
    const val voucherStatusMissingSync = "مفقود من المزامنة" // voucher_status_missing_sync

    // ---- verified screen keys (bytecode-checked) ----
    const val cloudChrApiConnectionFailed = "تعذر على الخادم الوصول إلى CHR لإكمال عملية الكلاود." // cloud_chr_api_connection_failed
    const val cloudChrPppProfileMissing = "تم اتصال الخادم بـCHR، لكن بروفايل PPP باسم mkcards غير موجود." // cloud_chr_ppp_profile_missing
    const val cloudChrPppSecretProvisionFailed = "تعذر على CHR تفعيل حساب VPN الخاص بالكلاود." // cloud_chr_ppp_secret_provision_failed
    const val cloudCreated = "تم إنشاء الكلاود: {host}:{port}" // cloud_created
    const val cloudFirewallConfigurationFailed = "رفض الراوتر قاعدة Firewall الخاصة بكلاود MKCards. تحقق من صلاحيات مستخدم API." // cloud_firewall_configuration_failed
    const val cloudFirewallRuleIdMissing = "تعذر على التطبيق تحديد قاعدة Firewall الخاصة بالكلاود داخل الراوتر." // cloud_firewall_rule_id_missing
    const val cloudGateway = "بوابة كلاود" // cloud_gateway
    const val cloudGatewayPublicHostMissing = "عنوان بوابة الكلاود غير موجود في إعدادات الخادم." // cloud_gateway_public_host_missing
    const val cloudGatewayVerificationFailed = "تم إعداد الكلاود، لكن تعذر التحقق من الوصول إلى الراوتر عبر بوابة الكلاود المخصصة." // cloud_gateway_verification_failed
    const val cloudL2tpCredentialsRequired = "لم يُرسل الخادم بيانات دخول L2TP الخاصة بالكلاود." // cloud_l2tp_credentials_required
    const val cloudL2tpInterfaceConfigurationFailed = "رفض الراوتر إعدادات واجهة L2TP الخاصة بكلاود MKCards." // cloud_l2tp_interface_configuration_failed
    const val cloudL2tpInterfaceIdMissing = "تعذر على التطبيق تحديد واجهة L2TP الخاصة بالكلاود داخل الراوتر." // cloud_l2tp_interface_id_missing
    const val cloudL2tpInterfaceNameConflict = "توجد واجهة L2TP أخرى تستخدم الاسم mkcards-cloud." // cloud_l2tp_interface_name_conflict
    const val cloudL2tpIpsecSecretRequired = "سر IPsec لاتصال L2TP غير متوفر." // cloud_l2tp_ipsec_secret_required
    const val cloudL2tpServerRequired = "لم يُرسل الخادم عنوان L2TP الخاص بالكلاود." // cloud_l2tp_server_required
    const val cloudL2tpServerResolveFailed = "تعذر تحويل دومين الكلاود إلى عنوان IPv4. تحقق من DNS في هذا الجهاز ثم أعد المحاولة." // cloud_l2tp_server_resolve_failed
    const val cloudL2tpTunnelNotConnected = "تم إنشاء حساب الكلاود، لكن راوتر العميل لم يتصل بخادم L2TP." // cloud_l2tp_tunnel_not_connected
    const val cloudL2tpTunnelPending = "تم حفظ الكلاود وبانتظار اتصال نفق L2TP. سيتحقق التطبيق منه تلقائياً دون إنشاء بورت آخر." // cloud_l2tp_tunnel_pending
    const val cloudPreviousVersion = "الإصدار السابق المحفوظ في الكلاود" // cloud_previous_version
    const val cloudPrivateSourceAddressInvalid = "عنوان المصدر الداخلي للـCHR الذي أرسله الخادم غير صالح." // cloud_private_source_address_invalid
    const val cloudRouterApiConnectionFailed = "تعذر على الخادم التحقق من بورت API واسم المستخدم وكلمة المرور للراوتر." // cloud_router_api_connection_failed
    const val cloudRouterApiPortInvalid = "أدخل بورت API داخلياً صحيحاً للراوتر." // cloud_router_api_port_invalid
    const val cloudRouterApiPortLabel = "بورت RouterOS API الداخلي" // cloud_router_api_port_label
    const val cloudRouterApiPortMismatch = "بورت API المدخل لا يطابق البورت الذي أبلغ عنه RouterOS." // cloud_router_api_port_mismatch
    const val cloudRouterApiServiceMissing = "خدمة RouterOS API العادية غير متوفرة على راوتر العميل." // cloud_router_api_service_missing
    const val cloudRouterConnectionRestoreFailed = "تعذر على الخادم استعادة مسار الكلاود السابق. تواصل مع الأدمن." // cloud_router_connection_restore_failed
    const val cloudRouterEndpointNotSaved = "بيانات بوابة الكلاود هذه غير مرتبطة براوتر كلاود محفوظ في هذا الجهاز." // cloud_router_endpoint_not_saved
    const val cloudRouterFtpAuthenticationFailed = "رفض RouterOS اسم المستخدم أو كلمة المرور لاتصال FTP." // cloud_router_ftp_authentication_failed
    const val cloudRouterFtpControlConnectionFailed = "تعذر على خادم الكلاود فتح اتصال التحكم الخاص بـFTP مع الراوتر." // cloud_router_ftp_control_connection_failed
    const val cloudRouterFtpHelperDisabled = "مساعد اتصال FTP معطل في RouterOS." // cloud_router_ftp_helper_disabled
    const val cloudRouterFtpHelperMissing = "مساعد اتصال FTP غير موجود في RouterOS." // cloud_router_ftp_helper_missing
    const val cloudRouterFtpHelperPortMissing = "مساعد FTP في RouterOS لا يتضمن بورت FTP الداخلي الحالي." // cloud_router_ftp_helper_port_missing
    const val cloudRouterFtpPassiveConnectionFailed = "نجح اتصال FTP الأساسي لكن جرى منع قناة بيانات Passive FTP." // cloud_router_ftp_passive_connection_failed
    const val cloudRouterFtpPermissionMissing = "مستخدم RouterOS المرتبط بالكلاود لا يملك صلاحية FTP." // cloud_router_ftp_permission_missing
    const val cloudRouterFtpPortLabel = "بورت RouterOS FTP الداخلي" // cloud_router_ftp_port_label
    const val cloudRouterFtpPortMismatch = "تغير بورت FTP الداخلي ولم يتمكن الخادم من مطابقته مع مسار الكلاود." // cloud_router_ftp_port_mismatch
    const val cloudRouterFtpPortReconcileFailed = "تعذر على الخادم حفظ بورت FTP الداخلي المحدث." // cloud_router_ftp_port_reconcile_failed
    const val cloudRouterFtpRouteRestoreFailed = "تعذر على الخادم استعادة مسار FTP السابق على CHR." // cloud_router_ftp_route_restore_failed
    const val cloudRouterFtpServiceInvalid = "خدمة FTP مفعلة لكنها ليست في حالة استماع صالحة داخل RouterOS." // cloud_router_ftp_service_invalid
    const val cloudRouterFtpServiceMissing = "خدمة FTP غير موجودة في راوتر العميل." // cloud_router_ftp_service_missing
    const val cloudRouterFtpServiceStartFailed = "لم يبدأ RouterOS خدمة FTP عند طلب المزامنة." // cloud_router_ftp_service_start_failed
    const val cloudRouterFtpServiceUnavailable = "خدمة FTP في RouterOS غير متاحة مؤقتاً أو بلغت الحد الأقصى للجلسات." // cloud_router_ftp_service_unavailable
    const val cloudRouterFtpUserDisabled = "مستخدم RouterOS المرتبط بالكلاود معطل." // cloud_router_ftp_user_disabled
    const val cloudRouterIdentityConflict = "حجز الكلاود هذا مرتبط براوتر مختلف." // cloud_router_identity_conflict
    const val cloudRouterIdentityMismatch = "هوية الراوتر المتصل لا تطابق الحساب المرخص." // cloud_router_identity_mismatch
    const val cloudRouterLocalConnectionFailed = "انقطع الاتصال المحلي براوتر العميل. اتصل به محلياً ثم أعد تجهيز الراوتر." // cloud_router_local_connection_failed
    const val cloudRouterNotCreated = "لم يتم إنشاء كلاود لهذا الراوتر بعد." // cloud_router_not_created
    const val cloudRouterProfileIdentityConflict = "ملف الكلاود المحلي يتعارض مع راوتر آخر محفوظ." // cloud_router_profile_identity_conflict
    const val cloudRouterReconfigureFailed = "تعذر إعادة تجهيز الراوتر لكلاود MKCards." // cloud_router_reconfigure_failed
    const val cloudRouterServiceAddressUpdateFailed = "لم يسمح RouterOS بإضافة عنوان نفق CHR إلى قوائم السماح لخدمتي API وFTP." // cloud_router_service_address_update_failed
    const val cloudRouterTunnelNotActive = "نفق L2TP الخاص بكلاود MKCards غير متصل حالياً." // cloud_router_tunnel_not_active
    const val cloudRouterUidRequired = "اتصل محلياً بالراوتر أولاً للتحقق من هويته." // cloud_router_uid_required
    const val cloudRouterVpnPoolExhausted = "جميع عناوين رنجات عملاء الكلاود المحفوظة محجوزة حالياً." // cloud_router_vpn_pool_exhausted
    const val cloudRouterVpnPoolMissing = "يجب على الأدمن إضافة رنج عناوين عملاء الكلاود من إعدادات الخادم أولاً." // cloud_router_vpn_pool_missing
    const val cloudServicePortsInvalid = "أدخل منافذ صحيحة من 1 إلى 65535." // cloud_service_ports_invalid
    const val cloudServicePortsPrompt = "أدخل منافذ API وFTP الحالية المضبوطة داخل الراوتر {router}، وليس بورت التحويل الخارجي للكلاود." // cloud_service_ports_prompt
    const val cloudServicePortsSave = "متابعة" // cloud_service_ports_save
    const val cloudServicePortsTitle = "منافذ RouterOS الداخلية" // cloud_service_ports_title
    const val cloudSessionRequired = "سجّل الدخول إلى حساب MKCards للمتابعة." // cloud_session_required
    const val cloudTransferred = "تم نقل الكلاود إلى هذا الراوتر: {host}:{port}" // cloud_transferred
    const val deleteByDateRangeHint = "الصيغة: YYYY-MM-DD أو YYYY-MM-DD HH:MM" // delete_by_date_range_hint
    const val deleteByDateRangeReport = "الراوتر: تم حذف {deleted}، غير موجود {missing}، فشل {failed}. تم حفظ سجل الحسابات المالي." // delete_by_date_range_report
    const val deleteExpiredCardsDomainConditionDone = "أكمل RouterOS شرط حذف الكروت المنتهية داخل الراوتر. ستتطابق البيانات المحلية في المزامنة التالية." // delete_expired_cards_domain_condition_done
    const val deleteExpiredCardsStageDbOptimize = "جارٍ تحسين قاعدة User Manager الخاصة بـ RouterOS 7…" // delete_expired_cards_stage_db_optimize
    const val deleteExpiredCardsStageDbRebuildWaitReady = "أُرسل أمر إعادة البناء مرة واحدة؛ جارٍ فقط التحقق من عودة قاعدة User Manager للعمل…" // delete_expired_cards_stage_db_rebuild_wait_ready
    const val deleteExpiredCardsStageDeleteIds = "جارٍ حذف الكروت المنتهية ({total})…" // delete_expired_cards_stage_delete_ids
    const val deleteExpiredCardsStageFinancialMigration = "جارٍ ترحيل الكروت المنتهية والجلسات المحلية إلى الحسابات المالية ({total})…" // delete_expired_cards_stage_financial_migration
    const val deleteExpiredCardsStageHotspotDisable = "جارٍ تعطيل الهوتسبوت مؤقتاً…" // delete_expired_cards_stage_hotspot_disable
    const val deleteExpiredCardsStageHotspotEnable = "جارٍ تفعيل الهوتسبوت…" // delete_expired_cards_stage_hotspot_enable
    const val deleteExpiredCardsStageLocalCleanup = "جارٍ تحديث السجلات المحلية…" // delete_expired_cards_stage_local_cleanup
    const val deleteExpiredCardsStageLogCleanup = "جارٍ تنظيف سجلات User Manager…" // delete_expired_cards_stage_log_cleanup
    const val deleteExpiredCardsStageNotRequiredV7 = "هذه الخطوة خاصة بـ RouterOS 6 ولا يحتاجها RouterOS 7." // delete_expired_cards_stage_not_required_v7
    const val deleteExpiredCardsStageRebuildLog = "جارٍ إعادة بناء سجلات User Manager…" // delete_expired_cards_stage_rebuild_log
    const val deleteExpiredCardsStageRebuildLogWaitReady = "أُرسل أمر إعادة بناء السجلات مرة واحدة؛ جارٍ فقط التحقق من عودة سجلات User Manager للعمل…" // delete_expired_cards_stage_rebuild_log_wait_ready
    const val deleteExpiredCardsStageWaitAfterDelete = "انتظار بعد حذف الكروت المنتهية…" // delete_expired_cards_stage_wait_after_delete
    const val deleteExpiredCardsStageWaitAfterLogCleanup = "انتظار بعد تنظيف السجلات…" // delete_expired_cards_stage_wait_after_log_cleanup
    const val deleteExpiredCardsStageWaitAfterOptimize = "انتظار بعد تحسين قاعدة User Manager…" // delete_expired_cards_stage_wait_after_optimize
    const val deleteExpiredCardsStageWaitAfterRebuild = "انتظار بعد إعادة بناء قاعدة البيانات…" // delete_expired_cards_stage_wait_after_rebuild
    const val deleteExpiredCardsStageWaitAfterRebuildLog = "انتظار بعد إعادة بناء السجلات…" // delete_expired_cards_stage_wait_after_rebuild_log
    const val deleteExpiredCardsStageWaitBeforeReboot = "انتظار قبل إعادة تشغيل الراوتر…" // delete_expired_cards_stage_wait_before_reboot
    const val expiredBackupCreateFailed = "فشل إنشاء نسخة User Manager. تحقق من مساحة التخزين وقائمة Files في الراوتر." // expired_backup_create_failed
    const val expiredBackupFileNotCreated = "أنهى RouterOS الأمر لكن ملف النسخة المتوقع بصيغة .umb لم يُنشأ. تحقق من المساحة وقائمة Files في الراوتر." // expired_backup_file_not_created
    const val expiredMaintenanceErrorRecoveryEnabled = "تعذر إكمال خطوة الحذف.\n\nتم فتح الهوتسبوت تلقائياً كإجراء أمان، وتم التحقق من حالته. قبل تنفيذ خطوة أخرى على الراوتر نفّذ تعطيل الهوتسبوت مرة أخرى." // expired_maintenance_error_recovery_enabled
    const val expiredMaintenanceErrorRecoveryFailed = "تعذر إكمال خطوة الحذف.\n\nتعذر فتح الهوتسبوت تلقائياً. افحص الراوتر وافتح الهوتسبوت يدوياً، ولا تعاود عملية الحذف حتى تتأكد من عمله، ثم نفّذ تعطيل الهوتسبوت مرة أخرى." // expired_maintenance_error_recovery_failed
    const val expiredMaintenanceErrorRecoveryTitle = "خطأ في عملية الحذف — إجراء أمان للهوتسبوت" // expired_maintenance_error_recovery_title
    const val expiredMaintenanceErrorTitle = "تعذر إكمال الخطوة" // expired_maintenance_error_title
    const val expiredMaintenanceHotspotConnectionUnknown = "لم يتم تغيير الهوتسبوت لتعذر التحقق من مسار الاتصال أو واجهات LAN. تحقق من الاتصال وصلاحيات القراءة في الراوتر ثم أعد المحاولة." // expired_maintenance_hotspot_connection_unknown
    const val expiredMaintenanceHotspotDisableNotConfirmed = "لم يؤكد الراوتر تعطيل خوادم الهوتسبوت المحددة وبقاء الخوادم المستثناة على حالتها." // expired_maintenance_hotspot_disable_not_confirmed
    const val expiredMaintenanceHotspotEnableNotConfirmed = "لم يؤكد الراوتر فتح جميع خوادم الهوتسبوت." // expired_maintenance_hotspot_enable_not_confirmed
    const val expiredMaintenanceHotspotEnableSettling = "تم تفعيل الهوتسبوت. يرجى الانتظار قرابة 20 ثانية قبل إتاحة الخطوة التالية…" // expired_maintenance_hotspot_enable_settling
    const val expiredMaintenanceHotspotMissing = "لم يتم العثور على خادم هوتسبوت في الراوتر." // expired_maintenance_hotspot_missing
    const val expiredMaintenanceRebuildSlowSafety = "إعادة بناء قاعدة البيانات استغرقت وقتاً طويلاً. سيتم فتح الهوتسبوت تلقائياً مع انتظار انتهاء أمر الراوتر." // expired_maintenance_rebuild_slow_safety
    const val expiredMaintenanceRetryRequiresHotspotDisable = "تم فتح الهوتسبوت للأمان. قبل تنفيذ خطوة أخرى على الراوتر نفّذ تعطيل الهوتسبوت مرة أخرى." // expired_maintenance_retry_requires_hotspot_disable
    const val expiredMaintenanceSafetyHotspotEnableFailed = "تعذر فتح الهوتسبوت تلقائياً. افحص الراوتر يدوياً." // expired_maintenance_safety_hotspot_enable_failed
    const val expiredMaintenanceSafetyHotspotEnabled = "تم فتح الهوتسبوت تلقائياً بعد حدوث المشكلة." // expired_maintenance_safety_hotspot_enabled
    const val expiredMaintenanceSafetyHotspotEnabling = "إجراء أمان: يتم فتح الهوتسبوت تلقائياً..." // expired_maintenance_safety_hotspot_enabling
    const val expiredMaintenanceStepDelayedUnlocked = "خطوة {step} استغرقت أكثر من 5 دقائق. تم إتاحة الخطوات التالية أثناء انتظار رد الراوتر." // expired_maintenance_step_delayed_unlocked
    const val expiredMaintenanceStepHotspotDisableDesc = "يعطّل الهوتسبوت مؤقتاً قبل حذف الكروت المنتهية، مع إبقاء هوتسبوت واجهات LAN والهوتسبوت الذي يمر عبره اتصال البرنامج على حالتهما." // expired_maintenance_step_hotspot_disable_desc
    const val expiredMaintenanceStepHotspotDisableTitle = "تعطيل الهوتسبوت" // expired_maintenance_step_hotspot_disable_title
    const val expiredMaintenanceStepHotspotEnableDesc = "يعيد تفعيل الهوتسبوت بعد الحذف وتنظيف السجلات." // expired_maintenance_step_hotspot_enable_desc
    const val expiredMaintenanceStepHotspotEnableTitle = "تفعيل الهوتسبوت" // expired_maintenance_step_hotspot_enable_title
    const val expiredMaintenanceStepLocalCleanupDesc = "يحدّث حالة الكروت محلياً ويمكن حذفها من سجل المبيعات حسب الخيار." // expired_maintenance_step_local_cleanup_desc
    const val expiredMaintenanceStepLogCleanupDesc = "ينظف سجلات User Manager القديمة من الراوتر." // expired_maintenance_step_log_cleanup_desc
    const val expiredMaintenanceStepLogCleanupTitle = "تنظيف سجلات User Manager" // expired_maintenance_step_log_cleanup_title
    const val expiredMaintenanceStepRebuildLogDesc = "يعيد بناء مخزن سجلات User Manager." // expired_maintenance_step_rebuild_log_desc
    const val expiredMaintenanceStepRebuildLogTitle = "إعادة بناء سجلات User Manager" // expired_maintenance_step_rebuild_log_title
    const val ipBindingsAddDisabled = "إضافة السجل معطّلاً" // ip_bindings_add_disabled
    const val ipBindingsAddSuccess = "تمت إضافة IP Binding بنجاح" // ip_bindings_add_success
    const val ipBindingsAddTitle = "إضافة IP Binding" // ip_bindings_add_title
    const val ipBindingsAddressOrMacRequired = "أدخل العنوان أو عنوان MAC قبل إضافة السجل." // ip_bindings_address_or_mac_required
    const val ipBindingsApply = "تطبيق" // ip_bindings_apply
    const val ipBindingsColAddress = "العنوان" // ip_bindings_col_address
    const val ipBindingsColComment = "الملاحظة" // ip_bindings_col_comment
    const val ipBindingsColMac = "عنوان MAC" // ip_bindings_col_mac
    const val ipBindingsColServer = "الخادم" // ip_bindings_col_server
    const val ipBindingsColStatus = "الحالة" // ip_bindings_col_status
    const val ipBindingsColToAddress = "إلى عنوان" // ip_bindings_col_to_address
    const val ipBindingsColType = "النوع" // ip_bindings_col_type
    const val ipBindingsDeleteConfirmPrompt = "هل تريد حذف سجل IP Binding؟\nMAC: {mac}\nالعنوان: {address}" // ip_bindings_delete_confirm_prompt
    const val ipBindingsDeleteConfirmTitle = "تأكيد حذف IP Binding" // ip_bindings_delete_confirm_title
    const val ipBindingsDeleteSuccess = "تم حذف IP Binding بنجاح" // ip_bindings_delete_success
    const val ipBindingsDisableSuccess = "تم تعطيل IP Binding بنجاح" // ip_bindings_disable_success
    const val ipBindingsDoubleClickHint = "يمكن تعديل جميع الحقول، بما فيها خيارات الخادم والنوع المعروفة في MikroTik." // ip_bindings_double_click_hint
    const val ipBindingsEmpty = "لا توجد سجلات IP Binding على هذا الراوتر." // ip_bindings_empty
    const val ipBindingsEnableSuccess = "تم تفعيل IP Binding بنجاح" // ip_bindings_enable_success
    const val ipBindingsLoaded = "تم التحميل مباشرة من MikroTik" // ip_bindings_loaded
    const val ipBindingsLoading = "جارٍ تحميل IP Bindings..." // ip_bindings_loading
    const val ipBindingsOk = "موافق" // ip_bindings_ok
    const val ipBindingsOperationFailed = "فشلت عملية IP Binding" // ip_bindings_operation_failed
    const val ipBindingsOperationLoading = "جارٍ تحديث IP Bindings..." // ip_bindings_operation_loading
    const val ipBindingsOperationSubtitle = "تطبيق التغيير مباشرة على MikroTik" // ip_bindings_operation_subtitle
    const val ipBindingsPropertiesTitle = "خصائص ربط الهوتسبوت" // ip_bindings_properties_title
    const val ipBindingsRouter = "الراوتر" // ip_bindings_router
    const val ipBindingsSearchEmpty = "لا يوجد سجل IP Binding مطابق لعنوان MAC." // ip_bindings_search_empty
    const val ipBindingsSearchMac = "البحث بواسطة عنوان MAC" // ip_bindings_search_mac
    const val ipBindingsSearchMacHint = "أدخل عنوان MAC كاملاً أو جزءًا منه" // ip_bindings_search_mac_hint
    const val ipBindingsSearchShow = "عرض" // ip_bindings_search_show
    const val ipBindingsStatusDisabled = "معطّل" // ip_bindings_status_disabled
    const val ipBindingsStatusDynamic = "ديناميكي" // ip_bindings_status_dynamic
    const val ipBindingsStatusEnabled = "مفعّل" // ip_bindings_status_enabled
    const val ipBindingsSubtitle = "إدارة مباشرة لقائمة Hotspot IP Bindings في MikroTik مع الإضافة والتفعيل والتعطيل والحذف." // ip_bindings_subtitle
    const val ipBindingsTotal = "الإجمالي: {count}" // ip_bindings_total
    const val ipBindingsTypeBlocked = "محظور (blocked)" // ip_bindings_type_blocked
    const val ipBindingsTypeBypassed = "متجاوز (bypassed)" // ip_bindings_type_bypassed
    const val ipBindingsTypeRegular = "عادي (regular)" // ip_bindings_type_regular
    const val ipBindingsUpdateSuccess = "تم تحديث خصائص IP Binding بنجاح" // ip_bindings_update_success
    const val localRouterSyncAccountHint = "يمكنك متابعة استخدام الراوتر. يبقى الدفتر محفوظًا، ويتطلب فتحه ارتباطًا معتمدًا من الخادم." // local_router_sync_account_hint
    const val localRouterSyncAccountRequired = "يلزم التحقق من ارتباط الدفتر بالشبكة." // local_router_sync_account_required
    const val localRouterSyncDecisionSaveFailed = "تعذر حفظ قرار المتابعة محليًا. يمكنك المتابعة، وقد يظهر الحوار مرة أخرى عند الدخول القادم." // local_router_sync_decision_save_failed
    const val localRouterSyncDeferredHint = "يمكنك المتابعة بسجل مستقل للراوتر الجديد، وتبقى بيانات الراوتر السابق محفوظة." // local_router_sync_deferred_hint
    const val localRouterSyncFailed = "فشلت مزامنة بيانات التطبيق المحلية." // local_router_sync_failed
    const val localRouterSyncReasonAccount = "ارتباط الدفتر المحفوظ لا يطابق تصريح الشبكة الحالي." // local_router_sync_reason_account
    const val localRouterSyncReasonBusy = "ما زالت عملية أخرى تستخدم بيانات الراوتر المحلية." // local_router_sync_reason_busy
    const val localRouterSyncReasonConflict = "تعذرت مطابقة السجلات المحفوظة بأمان." // local_router_sync_reason_conflict
    const val localRouterSyncReasonStorage = "تعذر حفظ التحديث في تخزين التطبيق المحلي." // local_router_sync_reason_storage
    const val localRouterSyncStageChecking = "جارٍ مطابقة الحساب مع سجلات الراوترات المحفوظة…" // local_router_sync_stage_checking
    const val localRouterSyncStageFinishing = "جارٍ تحديث عرض بيانات التطبيق…" // local_router_sync_stage_finishing
    const val localRouterSyncStagePreparing = "جارٍ تجهيز تحديث بيانات التطبيق المحلية…" // local_router_sync_stage_preparing
    const val localRouterSyncStagePreserving = "جارٍ حفظ البيانات المحلية للراوتر السابق…" // local_router_sync_stage_preserving
    const val localRouterSyncStageUpdating = "جارٍ تحديث سجل الراوتر المحفوظ…" // local_router_sync_stage_updating
    const val mikrotikManagementBack = "العودة للخدمات" // mikrotik_management_back
    const val mikrotikManagementHint = "اختر خدمة للراوتر المحدد. مراقبة الأجهزة ومساحة إدارة الراوتر في بطاقات مستقلة داخل هذا القسم." // mikrotik_management_hint
    const val mikrotikManagementMonitoringHint = "أجهزة مسماة وفحص Ping يدوي بضغطة واحدة." // mikrotik_management_monitoring_hint
    const val mikrotikManagementWorkspace = "واجهات الراوتر / WinBox" // mikrotik_management_workspace
    const val mikrotikManagementWorkspaceBack = "العودة لإدارة المايكروتك" // mikrotik_management_workspace_back
    const val mikrotikManagementWorkspaceHint = "فتح مساحة الراوتر الحالية وإجراءات إدارة الواجهات." // mikrotik_management_workspace_hint
    const val netwatchMonitorAdd = "إضافة جهاز" // netwatch_monitor_add
    const val netwatchMonitorAlertsHint = "حدّد ما إذا كان الراوتر يرسل تنبيهاً عند نجاح الفحص أو تعذّر الوصول." // netwatch_monitor_alerts_hint
    const val netwatchMonitorAlertsOff = "مراقبة فقط" // netwatch_monitor_alerts_off
    const val netwatchMonitorAlertsOn = "تنبيهات تليجرام مفعّلة" // netwatch_monitor_alerts_on
    const val netwatchMonitorAlertsSection = "تنبيهات الجهاز" // netwatch_monitor_alerts_section
    const val netwatchMonitorAlias = "اسم محلي" // netwatch_monitor_alias
    const val netwatchMonitorAliasClear = "إزالة الاسم المحلي" // netwatch_monitor_alias_clear
    const val netwatchMonitorAliasCleared = "أُزيل الاسم المحلي للجهاز." // netwatch_monitor_alias_cleared
    const val netwatchMonitorAliasDetailsSaved = "حُفظت بيانات الجهاز محلياً." // netwatch_monitor_alias_details_saved
    const val netwatchMonitorAliasEmptyHint = "اترك الاسم فارغاً لإزالة الاسم المحلي وعرض الهوية التي يبلّغها الجهاز." // netwatch_monitor_alias_empty_hint
    const val netwatchMonitorAliasHint = "اسم محلي للعرض داخل MkCards، خاص بهذا الحساب والراوتر على هذا الجهاز فقط، ويُحفظ مشفّراً. لكل IP اسم مستقل؛ يُستخدم MAC عند غياب IP." // netwatch_monitor_alias_hint
    const val netwatchMonitorAliasIdentityInvalid = "يلزم MAC أو IP صالح لربط الاسم المحلي بهذا الجهاز." // netwatch_monitor_alias_identity_invalid
    const val netwatchMonitorAliasName = "الاسم المحلي" // netwatch_monitor_alias_name
    const val netwatchMonitorAliasNameInvalid = "أدخل اسماً محلياً صحيحاً للجهاز." // netwatch_monitor_alias_name_invalid
    const val netwatchMonitorAliasSave = "حفظ الاسم ورقم الهاتف" // netwatch_monitor_alias_save
    const val netwatchMonitorAliasSaved = "حُفظ الاسم المحلي للجهاز." // netwatch_monitor_alias_saved
    const val netwatchMonitorAliasTitle = "تعديل الاسم ورقم الهاتف" // netwatch_monitor_alias_title
    const val netwatchMonitorAlreadyWatched = "موجود في القائمة" // netwatch_monitor_already_watched
    const val netwatchMonitorBack = "العودة للأجهزة" // netwatch_monitor_back
    const val netwatchMonitorBrowserOpenFailed = "تعذر فتح صفحة الجهاز في المتصفح." // netwatch_monitor_browser_open_failed
    const val netwatchMonitorBudget = "{active} هدف نشط · نحو {checks} فحص مجدول بالدقيقة. زيادة الأهداف تزيد عمل الراوتر." // netwatch_monitor_budget
    const val netwatchMonitorBytesIn = "وارد: {count} بايت" // netwatch_monitor_bytes_in
    const val netwatchMonitorBytesOut = "صادر: {count} بايت" // netwatch_monitor_bytes_out
    const val netwatchMonitorCachedHint = "اضغط التحديث لقراءة حالة المراقبة من الراوتر." // netwatch_monitor_cached_hint
    const val netwatchMonitorCallOwner = "فتح رقم صاحب الجهاز في تطبيق الاتصال" // netwatch_monitor_call_owner
    const val netwatchMonitorCardSourceLegacy = "Netwatch" // netwatch_monitor_card_source_legacy
    const val netwatchMonitorCardSourceManual = "يدوي" // netwatch_monitor_card_source_manual
    const val netwatchMonitorCardSourceNeighbors = "الجوار" // netwatch_monitor_card_source_neighbors
    const val netwatchMonitorChat = "معرّف المحادثة Chat ID" // netwatch_monitor_chat
    const val netwatchMonitorChoose = "إضافة للقائمة" // netwatch_monitor_choose
    const val netwatchMonitorCloudBrowserAddressInvalid = "فتح الجهاز عبر الكلاود يدعم عناوين الشبكة المحلية IPv4 فقط." // netwatch_monitor_cloud_browser_address_invalid
    const val netwatchMonitorCloudBrowserFailed = "تعذر فتح صفحة الجهاز عبر الكلاود. أعد المحاولة لاحقًا." // netwatch_monitor_cloud_browser_failed
    const val netwatchMonitorCloudBrowserUnavailable = "تصفح الأجهزة عبر الكلاود غير مفعّل حاليًا." // netwatch_monitor_cloud_browser_unavailable
    const val netwatchMonitorCopyDevice = "نسخة جهاز جديدة" // netwatch_monitor_copy_device
    const val netwatchMonitorCopyHint = "هذه النسخة مستقلة. استخدم عنوان IP جديداً قبل الحفظ." // netwatch_monitor_copy_hint
    const val netwatchMonitorCopySave = "حفظ النسخة" // netwatch_monitor_copy_save
    const val netwatchMonitorCopySaved = "حُفظت نسخة الجهاز الجديدة محلياً." // netwatch_monitor_copy_saved
    const val netwatchMonitorCountDisabled = "متوقف مؤقتاً" // netwatch_monitor_count_disabled
    const val netwatchMonitorCountDown = "غير متاح" // netwatch_monitor_count_down
    const val netwatchMonitorCountUnknown = "بانتظار الفحص" // netwatch_monitor_count_unknown
    const val netwatchMonitorCountUp = "متاح" // netwatch_monitor_count_up
    const val netwatchMonitorDefaultNotifyDown = "تنبيه الانقطاع افتراضياً للأهداف الجديدة" // netwatch_monitor_default_notify_down
    const val netwatchMonitorDefaultNotifyUp = "تنبيه العودة افتراضياً للأهداف الجديدة" // netwatch_monitor_default_notify_up
    const val netwatchMonitorDeviceInterval = "الفاصل" // netwatch_monitor_device_interval
    const val netwatchMonitorDeviceProbe = "الفحص" // netwatch_monitor_device_probe
    const val netwatchMonitorDeviceTimeout = "المهلة" // netwatch_monitor_device_timeout
    const val netwatchMonitorDevicesHeading = "الأجهزة" // netwatch_monitor_devices_heading
    const val netwatchMonitorDisabledLabel = "المراقبة متوقفة" // netwatch_monitor_disabled_label
    const val netwatchMonitorDiscover = "جلب الأجهزة" // netwatch_monitor_discover
    const val netwatchMonitorDiscoverRun = "قراءة المصدر المحدد" // netwatch_monitor_discover_run
    const val netwatchMonitorDiscovered = "قُرئت العناوين المعروفة. اختر جهازاً لإضافته؛ لم تُضف أجهزة تلقائياً." // netwatch_monitor_discovered
    const val netwatchMonitorDiscoveryCount = "{count} عنوان مكتشف ضمن هذه التصفية" // netwatch_monitor_discovery_count
    const val netwatchMonitorDiscoveryHint = "قراءة العناوين المعروفة لدى الراوتر. لا يمسح الشبكات ولا يرسل حزم فحص إلى الأجهزة التي يجلبها." // netwatch_monitor_discovery_hint
    const val netwatchMonitorDiscoveryIntro = "اختر مصدر العناوين ثم أضف الجهاز لقائمة الفحص اليدوي." // netwatch_monitor_discovery_intro
    const val netwatchMonitorDiscoveryMacConflict = "تبلّغ المصادر عن عناوين MAC مختلفة لهذا IP: {macs}. تحقّق من عنوان الجهاز؛ لن يُملأ MAC تلقائياً." // netwatch_monitor_discovery_mac_conflict
    const val netwatchMonitorDiscoveryResultsHeading = "الأجهزة المكتشفة" // netwatch_monitor_discovery_results_heading
    const val netwatchMonitorDiscoveryTruncated = "وصلت النتائج إلى الحد المحدد. اختر مصدراً واحداً لتقليل النتائج." // netwatch_monitor_discovery_truncated
    const val netwatchMonitorDiscoveryUnread = "اختر المصدر واقرأه عند الحاجة. لا يبدأ الجلب تلقائياً." // netwatch_monitor_discovery_unread
    const val netwatchMonitorEdit = "إعدادات المراقبة" // netwatch_monitor_edit
    const val netwatchMonitorEditDevice = "تعديل الجهاز" // netwatch_monitor_edit_device
    const val netwatchMonitorEditHint = "عدّل الاسم المحلي وIP وMAC ورقم صاحب الجهاز." // netwatch_monitor_edit_hint
    const val netwatchMonitorEditLocalSaveFailed = "تعذر حفظ تعديل الجهاز في القائمة المحلية المشفّرة. حاول مرة أخرى." // netwatch_monitor_edit_local_save_failed
    const val netwatchMonitorEditSave = "حفظ التعديل" // netwatch_monitor_edit_save
    const val netwatchMonitorEditSaved = "حُفظ تعديل الجهاز محلياً." // netwatch_monitor_edit_saved
    const val netwatchMonitorEditorHint = "حدّد اسم الجهاز وإعدادات فحصه وتنبيهاته الاختيارية، ثم طبّقها على الراوتر." // netwatch_monitor_editor_hint
    const val netwatchMonitorEmpty = "حدّث لقراءة المراقبة الحالية، أو اجلب الأجهزة المعروفة، أو أضف IP يدوياً." // netwatch_monitor_empty
    const val netwatchMonitorEnabled = "تفعيل المراقبة" // netwatch_monitor_enabled
    const val netwatchMonitorFilter = "تصفية الحالة" // netwatch_monitor_filter
    const val netwatchMonitorFilterAll = "الكل" // netwatch_monitor_filter_all
    const val netwatchMonitorFilterDown = "بلا رد" // netwatch_monitor_filter_down
    const val netwatchMonitorFilterError = "خطأ" // netwatch_monitor_filter_error
    const val netwatchMonitorFilterUnknown = "لم يُفحص" // netwatch_monitor_filter_unknown
    const val netwatchMonitorFilterUp = "متصل" // netwatch_monitor_filter_up
    const val netwatchMonitorGroup = "المجموعة (اختياري)" // netwatch_monitor_group
    const val netwatchMonitorGroupNone = "بدون مجموعة" // netwatch_monitor_group_none
    const val netwatchMonitorHost = "عنوان IP المراد مراقبته" // netwatch_monitor_host
    const val netwatchMonitorHotspotAuthorized = "جهاز مصرح له" // netwatch_monitor_hotspot_authorized
    const val netwatchMonitorHotspotBypassed = "جهاز متجاوز للمصادقة" // netwatch_monitor_hotspot_bypassed
    const val netwatchMonitorHotspotCounters = "عدادات جدول الأجهزة للبيانات خلال عدم المصادقة، وقت الجلب: {values}" // netwatch_monitor_hotspot_counters
    const val netwatchMonitorHotspotFact = "Hotspot: {status}" // netwatch_monitor_hotspot_fact
    const val netwatchMonitorHotspotUnauthorized = "جهاز غير مصرح له" // netwatch_monitor_hotspot_unauthorized
    const val netwatchMonitorHotspotUnknown = "لم تُبلّغ حالة التصريح" // netwatch_monitor_hotspot_unknown
    const val netwatchMonitorHotspotUptime = "مدة التشغيل المبلّغ عنها: {time}" // netwatch_monitor_hotspot_uptime
    const val netwatchMonitorIdentityHint = "أدخل IP للفحص اليدوي. الاسم وMAC معرفان اختياريان." // netwatch_monitor_identity_hint
    const val netwatchMonitorIdentitySection = "هوية الجهاز" // netwatch_monitor_identity_section
    const val netwatchMonitorImportDevices = "استيراد الأجهزة" // netwatch_monitor_import_devices
    const val netwatchMonitorImportEmpty = "لا توجد أجهزة ذات IP مناسب في قائمة Neighbor." // netwatch_monitor_import_empty
    const val netwatchMonitorImportHint = "اجلب الأجهزة من قائمة Neighbor واحفظ عناوينها محلياً. الاستيراد لا يرسل Ping." // netwatch_monitor_import_hint
    const val netwatchMonitorImportLimitHint = "عرضت القراءة أول 500 عنوان صالح فقط. تبقى الأجهزة المستوردة سابقاً في قائمتك." // netwatch_monitor_import_limit_hint
    const val netwatchMonitorImportMissingIpHint = "بعض أجهزة Neighbor لا تُبلّغ عنوان IP مناسباً. أضف عنوانها يدوياً إذا كان معروفاً." // netwatch_monitor_import_missing_ip_hint
    const val netwatchMonitorImported = "أُضيف {added} جهاز. تضم القائمة {total} جهازاً." // netwatch_monitor_imported
    const val netwatchMonitorInitialAlertsHint = "في RouterOS 7.4 فأحدث، يكتم هذا الإعداد تنبيه Up الأول ويسمح بتنبيه Down الأول إن فعّلته. قد يبدأ Netwatch بعد تأخير تشغيل الراوتر؛ افتراضي RouterOS خمس دقائق." // netwatch_monitor_initial_alerts_hint
    const val netwatchMonitorInterval = "الفاصل بالثواني" // netwatch_monitor_interval
    const val netwatchMonitorIntervalHint = "من 60 إلى 86400 ثانية. الافتراضي الخفيف 120 ثانية؛ جلب الجهاز لا يفعّل مراقبته." // netwatch_monitor_interval_hint
    const val netwatchMonitorIpStabilityHint = "يستهدف Ping عنوان IP المحفوظ. لا يتتبع MAC تغيّر العنوان تلقائياً. يفضل عنوان ثابت أو حجز DHCP ثابت." // netwatch_monitor_ip_stability_hint
    const val netwatchMonitorLastChange = "آخر تغيّر" // netwatch_monitor_last_change
    const val netwatchMonitorLegacyDirectionsHint = "الإدخال السابق لا يحفظ اتجاهات التنبيه. تظهر الافتراضيات المحفوظة؛ راجعها قبل تطبيق هذا الهدف." // netwatch_monitor_legacy_directions_hint
    const val netwatchMonitorLoadHint = "كل هدف مفعّل يضيف فحصاً مجدولاً. استخدم فواصل أطول وراقب الأجهزة التي تحتاجها فقط." // netwatch_monitor_load_hint
    const val netwatchMonitorMac = "عنوان MAC (اختياري)" // netwatch_monitor_mac
    const val netwatchMonitorMacHint = "للتعريف فقط؛ يُفحص عنوان IP." // netwatch_monitor_mac_hint
    const val netwatchMonitorManualAddHint = "احفظ عنوان الجهاز محلياً. لا يُنفذ Ping إلا عند الضغط على زر الفحص." // netwatch_monitor_manual_add_hint
    const val netwatchMonitorManualAdded = "حُفظ الجهاز في القائمة المحلية." // netwatch_monitor_manual_added
    const val netwatchMonitorManualAllDone = "فُحص {completed}/{total}: {up} متاح، {down} بلا رد، {errors} تعذر فحصها." // netwatch_monitor_manual_all_done
    const val netwatchMonitorManualAllPrepareFailed = "تعذر تحديد العناوين المتبقية لهذا الفحص. حاول مرة أخرى." // netwatch_monitor_manual_all_prepare_failed
    const val netwatchMonitorManualAllStopped = "أُوقف الفحص بعد {completed}/{total}: {up} متاح، {down} بلا رد، {errors} تعذر فحصها. لم تُفحص الأجهزة المتبقية." // netwatch_monitor_manual_all_stopped
    const val netwatchMonitorManualAllUpToDate = "أعادت كل عناوين IP المدرجة ردًا ناجحًا في جلسة الدخول هذه. استخدم زر فحص البطاقة لإعادة فحص جهاز بعينه." // netwatch_monitor_manual_all_up_to_date
    const val netwatchMonitorManualChecked = "اكتمل الفحص." // netwatch_monitor_manual_checked
    const val netwatchMonitorManualCheckedAt = "وقت الفحص {time}" // netwatch_monitor_manual_checked_at
    const val netwatchMonitorManualHint = "ترسل كل ضغطة Ping واحداً من الراوتر لكل IP. تظهر النتائج في هذه الشاشة فقط، دون إنشاء فحوص مجدولة." // netwatch_monitor_manual_hint
    const val netwatchMonitorManualInitialHint = "اضغط فحص للتحقق الآن. لا تُستخدم حالة Netwatch القديمة هنا." // netwatch_monitor_manual_initial_hint
    const val netwatchMonitorManualLastRun = "آخر فحص {time}" // netwatch_monitor_manual_last_run
    const val netwatchMonitorManualLatency = "استجابة {ms} ms" // netwatch_monitor_manual_latency
    const val netwatchMonitorManualLegacySource = "إدخال Netwatch سابق" // netwatch_monitor_manual_legacy_source
    const val netwatchMonitorManualNoDevices = "أضف أو استورد عنوان IP قبل فحص الجميع." // netwatch_monitor_manual_no_devices
    const val netwatchMonitorManualNoReply = "لم يصل رد Ping" // netwatch_monitor_manual_no_reply
    const val netwatchMonitorManualNoReplyFiltered = "الراوتر رفض الحزمة أو حجبها" // netwatch_monitor_manual_no_reply_filtered
    const val netwatchMonitorManualNoReplyMtuExceeded = "تجاوزت الحزمة الحجم المسموح (MTU)" // netwatch_monitor_manual_no_reply_mtu_exceeded
    const val netwatchMonitorManualNoReplyNoReply = "لم يصل رد Ping" // netwatch_monitor_manual_no_reply_no_reply
    const val netwatchMonitorManualNoReplyNoRoute = "لا يوجد مسار إلى العنوان" // netwatch_monitor_manual_no_reply_no_route
    const val netwatchMonitorManualNoReplyTimeout = "انتهت مهلة الرد ({interval})" // netwatch_monitor_manual_no_reply_timeout
    const val netwatchMonitorManualNoReplyTtlExceeded = "تجاوزت الحزمة حد القفزات (TTL)" // netwatch_monitor_manual_no_reply_ttl_exceeded
    const val netwatchMonitorManualNoReplyUnreachable = "تعذر الوصول إلى العنوان" // netwatch_monitor_manual_no_reply_unreachable
    const val netwatchMonitorManualNotChecked = "بانتظار الفحص" // netwatch_monitor_manual_not_checked
    const val netwatchMonitorManualProbeError = "تعذر إكمال Ping" // netwatch_monitor_manual_probe_error
    const val netwatchMonitorManualProgress = "فُحص {completed}/{total} جهاز…" // netwatch_monitor_manual_progress
    const val netwatchMonitorManualRemoveLegacy = "إزالة إدخال Netwatch السابق" // netwatch_monitor_manual_remove_legacy
    const val netwatchMonitorManualSaveDevice = "حفظ الجهاز محلياً" // netwatch_monitor_manual_save_device
    const val netwatchMonitorManualSource = "أُضيف يدوياً" // netwatch_monitor_manual_source
    const val netwatchMonitorManualStateDown = "لا يستجيب" // netwatch_monitor_manual_state_down
    const val netwatchMonitorManualStateError = "تعذر الفحص" // netwatch_monitor_manual_state_error
    const val netwatchMonitorManualStateUnknown = "لم يُفحص" // netwatch_monitor_manual_state_unknown
    const val netwatchMonitorManualStateUp = "متصل" // netwatch_monitor_manual_state_up
    const val netwatchMonitorManualStopRequired = "يلزم إيقاف فحوص Netwatch المجدولة السابقة قبل بدء Ping اليدوي." // netwatch_monitor_manual_stop_required
    const val netwatchMonitorMessageOwner = "فتح رسالة نصية إلى رقم صاحب الجهاز" // netwatch_monitor_message_owner
    const val netwatchMonitorMonitoringHint = "يُنفذ الفحص اليدوي عند طلبك من هذه الشاشة فقط." // netwatch_monitor_monitoring_hint
    const val netwatchMonitorName = "اسم الجهاز" // netwatch_monitor_name
    const val netwatchMonitorNameInvalid = "أدخل اسماً للجهاز." // netwatch_monitor_name_invalid
    const val netwatchMonitorNeighborMissingIpHint = "لم يبلّغ Neighbor عن IP مناسب. أدخل عنوان الجهاز قبل حفظه في القائمة." // netwatch_monitor_neighbor_missing_ip_hint
    const val netwatchMonitorNewCopy = "نسخة جديدة" // netwatch_monitor_new_copy
    const val netwatchMonitorNext = "التالي" // netwatch_monitor_next
    const val netwatchMonitorNoDevicesHint = "حدّث لقراءة المراقبة الحالية، أو أضف جهازاً من عناوين الراوتر أو بإدخال IP." // netwatch_monitor_no_devices_hint
    const val netwatchMonitorNoDevicesTitle = "لا توجد أجهزة في القائمة بعد" // netwatch_monitor_no_devices_title
    const val netwatchMonitorNoMatches = "لا توجد أجهزة تطابق البحث أو تصفية الحالة." // netwatch_monitor_no_matches
    const val netwatchMonitorNotMonitored = "لم تبدأ المراقبة" // netwatch_monitor_not_monitored
    const val netwatchMonitorNotifyDown = "تنبيه عند الانقطاع" // netwatch_monitor_notify_down
    const val netwatchMonitorNotifyUp = "تنبيه عند العودة" // netwatch_monitor_notify_up
    const val netwatchMonitorObservationHint = "الحالة هي آخر رصد للراوتر لهذا IP أو منفذ TCP. حدّث يدوياً لقراءتها؛ لا تفحص هذه النافذة دورياً." // netwatch_monitor_observation_hint
    const val netwatchMonitorOpenBrowser = "فتح بالمتصفح" // netwatch_monitor_open_browser
    const val netwatchMonitorOverviewHint = "افحص اتصال الأجهزة وقت الحاجة." // netwatch_monitor_overview_hint
    const val netwatchMonitorPage = "الصفحة {current} من {total}" // netwatch_monitor_page
    const val netwatchMonitorPause = "إيقاف مؤقت" // netwatch_monitor_pause
    const val netwatchMonitorPeriodicStopDone = "توقفت الفحوص المجدولة السابقة التابعة لـ MkCards. Ping اليدوي جاهز." // netwatch_monitor_periodic_stop_done
    const val netwatchMonitorPeriodicStopFailed = "تعذر التأكد من توقف الفحوص المجدولة السابقة. أعد المحاولة لتفعيل Ping اليدوي." // netwatch_monitor_periodic_stop_failed
    const val netwatchMonitorPeriodicStopPending = "جارٍ إيقاف الفحوص المجدولة السابقة التابعة لـ MkCards على هذا الراوتر…" // netwatch_monitor_periodic_stop_pending
    const val netwatchMonitorPeriodicStopRetry = "إعادة محاولة إيقاف الفحوص" // netwatch_monitor_periodic_stop_retry
    const val netwatchMonitorPeriodicStopped = "أُوقف {disabled}؛ وكان {already_disabled} متوقفًا بالفعل (الإجمالي {total} إدخالًا تابعًا لـ MkCards)." // netwatch_monitor_periodic_stopped
    const val netwatchMonitorPhoneNumber = "رقم صاحب الجهاز (اختياري)" // netwatch_monitor_phone_number
    const val netwatchMonitorPhoneOpenFailed = "تعذر فتح تطبيق الاتصال على هذا الجهاز." // netwatch_monitor_phone_open_failed
    const val netwatchMonitorPingAll = "فحص الجميع" // netwatch_monitor_ping_all
    const val netwatchMonitorPingAllConfirmCount = "هل تريد فحص {total} عنوان IP ما زال يحتاج للفحص يدوياً؟" // netwatch_monitor_ping_all_confirm_count
    const val netwatchMonitorPingAllConfirmProbeHint = "طلب Ping واحد لكل IP؛ عدم الرد خلال 300 مللي ثانية لا يعني أن الجهاز مطفأ." // netwatch_monitor_ping_all_confirm_probe_hint
    const val netwatchMonitorPingAllConfirmTitle = "تأكيد فحص الجميع" // netwatch_monitor_ping_all_confirm_title
    const val netwatchMonitorPingAllDoneTitle = "اكتمل الفحص" // netwatch_monitor_ping_all_done_title
    const val netwatchMonitorPingAllErrorTitle = "تعذر متابعة الفحص" // netwatch_monitor_ping_all_error_title
    const val netwatchMonitorPingAllProgressHint = "تُفحص العناوين بدفعات صغيرة. يمكنك الإيقاف بعد الطلب الجاري." // netwatch_monitor_ping_all_progress_hint
    const val netwatchMonitorPingAllProgressTitle = "فحص الأجهزة جارٍ" // netwatch_monitor_ping_all_progress_title
    const val netwatchMonitorPingAllSkippedUp = "سيُتجاوز {count} عنوان IP أعاد ردًا ناجحًا في جلسة الدخول هذه." // netwatch_monitor_ping_all_skipped_up
    const val netwatchMonitorPingAllStart = "بدء الفحص" // netwatch_monitor_ping_all_start
    const val netwatchMonitorPingAllStop = "إيقاف الفحص" // netwatch_monitor_ping_all_stop
    const val netwatchMonitorPingAllStoppedTitle = "أُوقف الفحص" // netwatch_monitor_ping_all_stopped_title
    const val netwatchMonitorPingAllStopping = "جارٍ الإيقاف بعد الطلب الجاري…" // netwatch_monitor_ping_all_stopping
    const val netwatchMonitorPingOne = "فحص الآن" // netwatch_monitor_ping_one
    const val netwatchMonitorPort = "منفذ TCP" // netwatch_monitor_port
    const val netwatchMonitorPortHint = "يُستخدم مع فحص TCP فقط، ويتطلب RouterOS 7.4 أو أحدث." // netwatch_monitor_port_hint
    const val netwatchMonitorPrevious = "السابق" // netwatch_monitor_previous
    const val netwatchMonitorProbe = "نوع الفحص" // netwatch_monitor_probe
    const val netwatchMonitorProbeHint = "يفحص الراوتر عنوان IP أو منفذ TCP بالفاصل الذي تختاره." // netwatch_monitor_probe_hint
    const val netwatchMonitorProbePing = "Ping / بسيط" // netwatch_monitor_probe_ping
    const val netwatchMonitorProbeSection = "إعدادات الفحص" // netwatch_monitor_probe_section
    const val netwatchMonitorProbeTcp = "اتصال TCP" // netwatch_monitor_probe_tcp
    const val netwatchMonitorReadTime = "آخر قراءة للراوتر: {time}" // netwatch_monitor_read_time
    const val netwatchMonitorRefresh = "تحديث الحالة" // netwatch_monitor_refresh
    const val netwatchMonitorRefreshed = "قُرئت حالات الراوتر. هذه لقطة وقت القراءة، وليست متابعة مباشرة." // netwatch_monitor_refreshed
    const val netwatchMonitorRemove = "إزالة" // netwatch_monitor_remove
    const val netwatchMonitorRemoveConfirm = "إزالة مراقبة {name} ({host})؟" // netwatch_monitor_remove_confirm
    const val netwatchMonitorRemoveConfirmButton = "إزالة هذا الهدف" // netwatch_monitor_remove_confirm_button
    const val netwatchMonitorRemoveHint = "تُزال مراقبة MkCards لهذا الهدف فقط. يبقى الجهاز وإعداد شبكته كما هو." // netwatch_monitor_remove_hint
    const val netwatchMonitorRemoveLocal = "إزالة من القائمة" // netwatch_monitor_remove_local
    const val netwatchMonitorRemoveLocalConfirm = "إزالة {name} ({host}) من القائمة المحلية على هذا الجهاز؟" // netwatch_monitor_remove_local_confirm
    const val netwatchMonitorRemoveLocalHint = "يُزال الإدخال المستورد من القائمة المحلية فقط. تُدار مراقبة Netwatch المثبّتة بشكل منفصل." // netwatch_monitor_remove_local_hint
    const val netwatchMonitorRemoveTitle = "حذف الجهاز؟" // netwatch_monitor_remove_title
    const val netwatchMonitorRemoved = "تمت إزالة هدف المراقبة المحدد." // netwatch_monitor_removed
    const val netwatchMonitorResume = "استئناف" // netwatch_monitor_resume
    const val netwatchMonitorSaveDevice = "تطبيق إعدادات الجهاز" // netwatch_monitor_save_device
    const val netwatchMonitorSaveTelegram = "حفظ إعدادات البوت" // netwatch_monitor_save_telegram
    const val netwatchMonitorSaved = "تم إعداد الهدف على الراوتر. تستمر المراقبة بعد إغلاق التطبيق." // netwatch_monitor_saved
    const val netwatchMonitorSavedBot = "البوت محفوظ محلياً" // netwatch_monitor_saved_bot
    const val netwatchMonitorSearch = "بحث بالاسم أو IP أو MAC" // netwatch_monitor_search
    const val netwatchMonitorSince = "آخر تغيّر: {time}" // netwatch_monitor_since
    const val netwatchMonitorSmsOpenFailed = "تعذر فتح تطبيق الرسائل النصية على هذا الجهاز." // netwatch_monitor_sms_open_failed
    const val netwatchMonitorSource = "مصدر العناوين" // netwatch_monitor_source
    const val netwatchMonitorSourceAddresses = "عناوين الراوتر" // netwatch_monitor_source_addresses
    const val netwatchMonitorSourceAll = "كل المصادر المعروفة" // netwatch_monitor_source_all
    const val netwatchMonitorSourceArp = "جدول ARP" // netwatch_monitor_source_arp
    const val netwatchMonitorSourceDhcp = "عناوين DHCP" // netwatch_monitor_source_dhcp
    const val netwatchMonitorSourceHelp = "DHCP يعطي العناوين المؤجرة المرتبطة وأسماء الأجهزة؛ ARP يربط IP بـ MAC؛ الجوار يعطي الهوية المعلنة؛ Hotspot يعطي معلومات الأجهزة المعروفة. وجود عنوان بالقائمة لا يثبت أنه متاح الآن." // netwatch_monitor_source_help
    const val netwatchMonitorSourceHint = "تُقرأ عناوين مسجلة لدى الراوتر. لا تُمسح الشبكة ولا تُفعّل المراقبة تلقائياً." // netwatch_monitor_source_hint
    const val netwatchMonitorSourceHotspot = "أجهزة Hotspot" // netwatch_monitor_source_hotspot
    const val netwatchMonitorSourceIpv6Addresses = "عناوين IPv6 للراوتر" // netwatch_monitor_source_ipv6_addresses
    const val netwatchMonitorSourceNeighbors = "أجهزة الجوار" // netwatch_monitor_source_neighbors
    const val netwatchMonitorSourcePartial = "تعذرت قراءة بعض المصادر: {sources}. تظهر نتائج المصادر الأخرى." // netwatch_monitor_source_partial
    const val netwatchMonitorStartMonitoring = "إعداد المراقبة" // netwatch_monitor_start_monitoring
    const val netwatchMonitorStatDown = "غير متاح" // netwatch_monitor_stat_down
    const val netwatchMonitorStatPaused = "متوقف" // netwatch_monitor_stat_paused
    const val netwatchMonitorStatTotal = "الكل" // netwatch_monitor_stat_total
    const val netwatchMonitorStatUnknown = "بانتظار الفحص" // netwatch_monitor_stat_unknown
    const val netwatchMonitorStatUp = "متاح" // netwatch_monitor_stat_up
    const val netwatchMonitorTabDevices = "الأجهزة" // netwatch_monitor_tab_devices
    const val netwatchMonitorTabVlans = "الفيلانات" // netwatch_monitor_tab_vlans
    const val netwatchMonitorTargetDetails = "{probe} · كل {interval} ثانية · المهلة {timeout} ثانية" // netwatch_monitor_target_details
    const val netwatchMonitorTelegram = "إعدادات تليجرام" // netwatch_monitor_telegram
    const val netwatchMonitorTelegramChangesHint = "تُحفظ إعدادات البوت مشفّرة محلياً. أعد تطبيق كل هدف سابق لنقل تغيير التوكن أو المحادثة إلى الراوتر. افتراضيات التنبيه للأهداف الجديدة؛ عدّل أهدافك السابقة منفردة لتغيير اتجاهات تنبيهاتها." // netwatch_monitor_telegram_changes_hint
    const val netwatchMonitorTelegramDeliveryHint = "يرسل الراوتر مباشرة إلى تليجرام عند تغيّر الحالة. قد يمنع انقطاع الإنترنت الكامل إرسال Down. يختلف سلوك التنبيه الأول في إصدارات RouterOS الأقدم." // netwatch_monitor_telegram_delivery_hint
    const val netwatchMonitorTelegramEnabled = "تنبيهات تليجرام لهذا الجهاز" // netwatch_monitor_telegram_enabled
    const val netwatchMonitorTelegramHint = "ابدأ محادثة البوت بالأمر /start، أو أضفه إلى المجموعة واسمح له بالإرسال. أدخل معرّف المحادثة وتوكن BotFather." // netwatch_monitor_telegram_hint
    const val netwatchMonitorTelegramHintShort = "اربط البوت لاستقبال التنبيهات مباشرة من الراوتر." // netwatch_monitor_telegram_hint_short
    const val netwatchMonitorTelegramNeeded = "احفظ إعدادات تليجرام أولاً لتفعيل تنبيهات هذا الهدف. المراقبة وحدها لا تحتاج بوتاً." // netwatch_monitor_telegram_needed
    const val netwatchMonitorTelegramReady = "إعدادات تليجرام محفوظة محلياً. يمكن لكل جهاز استخدام التنبيهات أو المراقبة فقط." // netwatch_monitor_telegram_ready
    const val netwatchMonitorTelegramSaved = "حُفظت إعدادات البوت مشفّرة على هذا الجهاز. طبّق الأهداف لاستخدامها على الراوتر." // netwatch_monitor_telegram_saved
    const val netwatchMonitorTelegramSection = "ربط تليجرام" // netwatch_monitor_telegram_section
    const val netwatchMonitorTelegramSecurityHint = "التوكن مشفّر على هذا الجهاز؛ يستطيع مسؤولو الراوتر المصرّح لهم الاطلاع عليه في سكربتات Netwatch المثبّتة." // netwatch_monitor_telegram_security_hint
    const val netwatchMonitorTelegramTested = "أُرسل طلب الاختبار من الراوتر. تحقّق من محادثة تليجرام." // netwatch_monitor_telegram_tested
    const val netwatchMonitorTelegramTlsHint = "يبقى التحقق من شهادة HTTPS مفعّلاً. اضبط وقت الراوتر وثبّت شهادة الجهة المصدرة الموثوقة المطلوبة." // netwatch_monitor_telegram_tls_hint
    const val netwatchMonitorTestTelegram = "إرسال اختبار فعلي" // netwatch_monitor_test_telegram
    const val netwatchMonitorTimeout = "المهلة (1–10 ثوانٍ)" // netwatch_monitor_timeout
    const val netwatchMonitorToken = "توكن بوت تليجرام" // netwatch_monitor_token
    const val netwatchMonitorUnsavedBot = "البوت غير مضاف" // netwatch_monitor_unsaved_bot
    const val netwatchMonitorUpdated = "تم تحديث تفعيل مراقبة الهدف." // netwatch_monitor_updated
    const val netwatchMonitorUseVlanAddress = "استخدام عنوان واجهة الراوتر" // netwatch_monitor_use_vlan_address
    const val netwatchMonitorVlanInterfaceAddressHint = "عنوان واجهة الراوتر: {address}" // netwatch_monitor_vlan_interface_address_hint
    const val netwatchMonitorVlanInterfaceAddresses = "عناوين واجهة الراوتر" // netwatch_monitor_vlan_interface_addresses
    const val netwatchMonitorVlanInterfaceAddressesHint = "اختر عنوان واجهة الراوتر فقط إذا كان هو الهدف المراد فحصه." // netwatch_monitor_vlan_interface_addresses_hint
    const val netwatchMonitorVlansAddTarget = "إضافة عنوان جهاز" // netwatch_monitor_vlans_add_target
    const val netwatchMonitorVlansColActions = "إجراءات الأجهزة" // netwatch_monitor_vlans_col_actions
    const val netwatchMonitorVlansColAddresses = "عناوين الراوتر / الشبكات" // netwatch_monitor_vlans_col_addresses
    const val netwatchMonitorVlansColDownload = "إجمالي TX" // netwatch_monitor_vlans_col_download
    const val netwatchMonitorVlansColName = "واجهة الفيلان" // netwatch_monitor_vlans_col_name
    const val netwatchMonitorVlansColParent = "الواجهة الأم" // netwatch_monitor_vlans_col_parent
    const val netwatchMonitorVlansColStatus = "حالة الواجهة" // netwatch_monitor_vlans_col_status
    const val netwatchMonitorVlansColUpload = "إجمالي RX" // netwatch_monitor_vlans_col_upload
    const val netwatchMonitorVlansColVlanId = "الفيلان" // netwatch_monitor_vlans_col_vlan_id
    const val netwatchMonitorVlansDisabled = "الفيلانات المعطلة" // netwatch_monitor_vlans_disabled
    const val netwatchMonitorVlansDiscoverDevices = "أجهزة الفيلان" // netwatch_monitor_vlans_discover_devices
    const val netwatchMonitorVlansEmpty = "لا توجد واجهات فيلان معروضة." // netwatch_monitor_vlans_empty
    const val netwatchMonitorVlansEndpointHint = "اختر IP لجهاز داخل الفيلان. فحص عنوان الراوتر نفسه لا يثبت إمكانية الوصول إلى جهاز آخر أو سلامة الوصلة." // netwatch_monitor_vlans_endpoint_hint
    const val netwatchMonitorVlansHint = "اعرض حالة كل فيلان وأضف عناوين الأجهزة المعروفة إلى قائمة الفحص اليدوي." // netwatch_monitor_vlans_hint
    const val netwatchMonitorVlansHostRequired = "أدخل IP لجهاز داخل هذا الفيلان. لا تستخدم عنوان الراوتر نفسه لإثبات إمكانية الوصول إلى الجهاز." // netwatch_monitor_vlans_host_required
    const val netwatchMonitorVlansMonitoredTargets = "{count} هدف مراقبة" // netwatch_monitor_vlans_monitored_targets
    const val netwatchMonitorVlansNoMatches = "لا يوجد فيلان يطابق هذا الرقم." // netwatch_monitor_vlans_no_matches
    const val netwatchMonitorVlansPartial = "تعذرت قراءة بعض تفاصيل الفيلانات: {sources}. تظهر النتائج المتاحة." // netwatch_monitor_vlans_partial
    const val netwatchMonitorVlansRefresh = "قراءة الفيلانات" // netwatch_monitor_vlans_refresh
    const val netwatchMonitorVlansRefreshed = "قُرئت واجهات الفيلانات. القيم لقطة من الراوتر وقت القراءة." // netwatch_monitor_vlans_refreshed
    const val netwatchMonitorVlansRunning = "الفيلانات العاملة" // netwatch_monitor_vlans_running
    const val netwatchMonitorVlansScrollHint = "اسحب الجدول أفقياً لعرض بقية الأعمدة وإجراءات الأجهزة." // netwatch_monitor_vlans_scroll_hint
    const val netwatchMonitorVlansSearch = "رقم الفيلان" // netwatch_monitor_vlans_search
    const val netwatchMonitorVlansSearchHint = "أدخل رقم الفيلان" // netwatch_monitor_vlans_search_hint
    const val netwatchMonitorVlansSelected = "{name} · فيلان {vlan_id}" // netwatch_monitor_vlans_selected
    const val netwatchMonitorVlansSelectionHint = "الفيلان المحدد: {name} (فيلان {vlan_id}). أدخل عنوان الجهاز الذي تريد فحصه." // netwatch_monitor_vlans_selection_hint
    const val netwatchMonitorVlansSourcesAddresses = "عناوين الفيلانات" // netwatch_monitor_vlans_sources_addresses
    const val netwatchMonitorVlansSourcesStats = "عدادات الواجهات" // netwatch_monitor_vlans_sources_stats
    const val netwatchMonitorVlansStateHint = "حالة الواجهة من جدول الفيلانات. لا يُفحص الجهاز إلا عند الضغط على Ping." // netwatch_monitor_vlans_state_hint
    const val netwatchMonitorVlansStatusDisabled = "معطلة" // netwatch_monitor_vlans_status_disabled
    const val netwatchMonitorVlansStatusInactive = "غير نشطة" // netwatch_monitor_vlans_status_inactive
    const val netwatchMonitorVlansStatusRunning = "تعمل" // netwatch_monitor_vlans_status_running
    const val netwatchMonitorVlansStatusUnknown = "غير معروفة" // netwatch_monitor_vlans_status_unknown
    const val netwatchMonitorVlansTitle = "الأجهزة حسب الفيلان" // netwatch_monitor_vlans_title
    const val netwatchMonitorVlansTotal = "إجمالي الفيلانات" // netwatch_monitor_vlans_total
    const val netwatchMonitorVlansTrafficHint = "قيم TX/RX هي عدادات بايتات الواجهة وقت القراءة عند توفرها. لا تُجرى قياسات مباشرة لحركة المرور." // netwatch_monitor_vlans_traffic_hint
    const val netwatchMonitorVlansUnassigned = "استُبعد {count} سجل عنوان لتعذّر تأكيد الفيلان الذي يتبعه." // netwatch_monitor_vlans_unassigned
    const val netwatchMonitorVlansUnread = "اقرأ الفيلانات عند الحاجة لعرض واجهات الراوتر. لا تُحدّث هذه الصفحة تلقائياً." // netwatch_monitor_vlans_unread
    const val netwatchMonitorWorking = "جارٍ تنفيذ العملية للراوتر المحدد…" // netwatch_monitor_working
    const val netwatchMonitoringLocalSaveFailed = "نجحت عملية الراوتر، لكن تعذر حفظ النسخة المحلية المشفّرة. اقرأ حالة الراوتر لمعرفة النتيجة المطبّقة." // netwatch_monitoring_local_save_failed
    const val preparing = "preparing" // preparing
    const val purchaseRequestAccountMismatch = "طلب الشراء لا يطابق الحساب الحالي." // purchase_request_account_mismatch
    const val purchaseRequestAccountMissing = "لم يتم العثور على الحساب المرتبط بطلب الشراء." // purchase_request_account_missing
    const val purchaseRequestAlreadyPending = "لديك طلب شراء قيد المراجعة لهذا الحساب بالفعل." // purchase_request_already_pending
    const val purchaseRequestNameRequired = "أدخل اسم صاحب الإيداع." // purchase_request_name_required
    const val purchaseRequestPhoneRequired = "أدخل رقم هاتف صاحب الإيداع." // purchase_request_phone_required
    const val purchaseRequestSubmitted = "تم رفع طلب الشراء. شارك صورة الإيداع عبر واتساب أو تليجرام." // purchase_request_submitted
    const val routerInfoNotLoaded = "لا توجد معلومات بعد. اضغط تحديث." // router_info_not_loaded
    const val routerInfoTitle = "معلومات الراوتر" // router_info_title
    const val routerRebootBusy = "يجري إرسال أمر إعادة تشغيل الراوتر بالفعل." // router_reboot_busy
    const val routerRebootConfirmHint = "هل تريد إعادة تشغيل هذا الراوتر؟ ستتوقف خدمة الإنترنت والاتصال بالراوتر مؤقتًا حتى يكتمل إقلاعه." // router_reboot_confirm_hint
    const val routerRebootContextChanged = "تغير الراوتر أو الجلسة. أغلق النافذة وافتحها مجددًا للراوتر الحالي." // router_reboot_context_changed
    const val routerRebootHint = "إعادة تشغيل الراوتر المحدد بعد التأكيد." // router_reboot_hint
    const val routerRebootSent = "تم إرسال أمر إعادة تشغيل الراوتر. انتظر إقلاعه وعودة الاتصال." // router_reboot_sent
    const val routerRebootTitle = "إعادة تشغيل الراوتر" // router_reboot_title
    const val routerRebootUnconfirmed = "انقطع الاتصال أثناء إرسال أمر إعادة التشغيل. تعذر تأكيد تنفيذه؛ انتظر وتحقق من الراوتر قبل المحاولة مجددًا." // router_reboot_unconfirmed
    const val routerRebootWorking = "جارٍ إرسال أمر إعادة تشغيل الراوتر…" // router_reboot_working
    const val umRouterCardsRepairConfirmAction = "تأكيد وتنفيذ" // um_router_cards_repair_confirm_action
    const val umRouterCardsRepairConfirmTitle = "تأكيد إصلاح الكروت المحددة" // um_router_cards_repair_confirm_title
}
