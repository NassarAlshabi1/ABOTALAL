# Kotlin + Coroutines
-keepclassmembers class **$WhenMappings { <fields>; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** { volatile <fields>; }

# Room
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# OkHttp / Okio
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# org.json is a platform API and models are parsed manually with it;
# no reflection-based (de)serialization exists, so no blanket keeps.
# Persisted enum constant names are kept by the enum rules below.

# Compose compiler artifacts
-dontwarn kotlin.**

# Crash diagnostics: keep line numbers so sanitized last-crash reports
# point at real source lines (class/method names stay obfuscated).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room: generated code calls annotated DAO/converter methods reflectively
# in some configurations; keep only the annotated members, not whole
# packages (a blanket -keep on data.local would defeat shrinking).
-keepclassmembers class * {
    @androidx.room.* <methods>;
}

# Persisted enum names: journal/DB rows store enum names as text and read
# them back with valueOf (CardsCharset, BackgroundType, JournalCardStatus,
# CredentialChangeKind, ItemStatus, CardBatchMode). Renaming a constant
# would break reading existing rows after an update.
-keepclassmembernames enum * {
    <fields>;
}
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
