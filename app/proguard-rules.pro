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

# org.json (used for router REST parsing)
-keep class org.json.** { *; }

# App data models (parsed via org.json / Room)
-keep class com.example.data.model.** { *; }
-keep class com.example.data.local.** { *; }
-keep class com.example.data.Design { *; }
-keep class com.example.data.ElementStyle { *; }
-keep class com.example.data.CardsCharset { *; }
-keep class com.example.data.BackgroundType { *; }
-keep class com.example.data.Converters { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}

# Preserve stack trace line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Compose compiler artifacts & optional warnings
-dontwarn kotlin.**
-dontwarn com.google.firebase.appcheck.**
-dontwarn org.slf4j.**
