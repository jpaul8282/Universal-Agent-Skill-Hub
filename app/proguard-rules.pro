# ==============================================================================
# Supersonic Bot — Hardened R8 / ProGuard Configuration
# Target: Android API 24-36 (Kotlin + Jetpack Compose + Firebase + Moshi/Retrofit)
# ==============================================================================

# Preserve line numbers for Crashlytics / de-obfuscated stack traces while hiding
# internal source file names for release security hardening.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations

# ---- Kotlin & Coroutines ----
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }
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

# ---- Firestore & Domain Models (No-arg constructors + getters/setters) ----
-keepclassmembers class com.example.data.model.** {
    <init>(...);
    <fields>;
    <methods>;
}
-keep class com.example.data.quant.** { *; }

# ---- Firebase SDKs (Firestore, Auth, Firebase AI Logic, App Check) ----
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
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
# Prevent leaking runtime market telemetry or debug tokens in release builds.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}
