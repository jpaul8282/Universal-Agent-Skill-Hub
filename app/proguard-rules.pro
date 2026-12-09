# ==============================================================================
# Supersonic Bot — Hardened R8 / ProGuard Configuration (Google Play Release)
# Target: Android API 24-36 (Kotlin + Compose + Firebase + Moshi/Retrofit + Aegis)
# ==============================================================================

# Preserve LineNumberTable & Annotation attributes for Google Play Console
# crash deobfuscation (mapping.txt), while normalizing SourceFile strings.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault

# ---- Kotlin, Enums & Coroutines ----
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-dontwarn kotlinx.coroutines.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ---- AndroidX & @Keep Annotations ----
-keep class androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# ---- ViewModels & Lifecycle ----
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# ---- Firestore Domain Models, Payouts & Quant/Security Engines ----
-keep class com.example.data.model.** { *; }
-keepclassmembers class com.example.data.model.** {
    <init>(...);
    <fields>;
    <methods>;
}
-keep class com.example.data.quant.** { *; }
-keep class com.example.data.security.** { *; }
-keep class com.example.data.payout.** { *; }
-keep class com.example.data.wiki.** { *; }
-keep class com.example.data.skills.** { *; }
-keep class com.example.data.ai.** { *; }

# ---- Firebase SDKs (Firestore, Auth, Firebase AI Logic, App Check) ----
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
}
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ---- Credential Manager & Google Identity Services ----
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# ---- Moshi & Network DTOs (Retrofit / OkHttp) ----
-keep class com.example.data.network.** { *; }
-keepclasseswithmembers class * {
    @com.squareup.moshi.JsonClass <init>(...);
}
-keep class *JsonAdapter {
    <init>(...);
}
-keepclassmembers class * {
    @com.squareup.moshi.FromJson <methods>;
    @com.squareup.moshi.ToJson <methods>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes Exceptions
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}

# ---- Release Log Stripping (Security Hygiene) ----
# Prevent leaking runtime market telemetry, wallet previews, or debug tokens in release builds.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
