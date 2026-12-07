# Security Architecture & Hardened ProGuard / R8 Documentation

**Supersonic Bot** follows **OpenSSF Best Practices**, **OWASP MASVS-STORAGE / MASVS-NETWORK / MASVS-AUTH**, and **Google Play Developer Policies**.

---

## 1. Security Defense Layers

| Layer | Mechanism | Artifact |
| :--- | :--- | :--- |
| **Authentication** | Credential Manager (`GetSignInWithGoogleOption` / `GetGoogleIdOption`); anonymous auth strictly disabled | [`GoogleAuthHelper.kt`](../app/src/main/java/com/example/auth/GoogleAuthHelper.kt) |
| **App Attestation** | Firebase App Check initialized synchronously on launch before ViewModels (`DebugAppCheckProviderFactory` in debug, `RecaptchaAppCheckProviderFactory` in release) | [`AppCheckInit.kt`](../app/src/main/java/com/example/core/AppCheckInit.kt) |
| **Cloud Database AuthZ** | Zero-trust deny-by-default Firestore rules enforcing `request.auth.uid == userId`, strict field allowlists, immutable `createdAt`/`userId`, and skill cap (`1..12`) | [`firestore.rules`](../firestore.rules) |
| **Secret Hygiene** | Zero hardcoded API keys; Gemini calls route exclusively through App-Check-protected Firebase AI Logic | [`.env.example`](../.env.example) |
| **Code Shrinking / Obfuscation** | Release R8/ProGuard rules stripping verbose `Log.v`/`Log.d` while keeping serialization & reflection entry points intact | [`app/proguard-rules.pro`](../app/proguard-rules.pro) |

---

## 2. ProGuard / R8 Rules Walkthrough (`app/proguard-rules.pro`)

1. **Stack Trace Sanitization (`SourceFile`, `LineNumberTable`):**
   - `-renamesourcefileattribute SourceFile` strips internal Kotlin file paths from stack traces in release APKs/AABs while keeping line numbers for crash diagnostics.
2. **Firestore Entity & Enum Preservation:**
   - Keeps `@androidx.annotation.Keep` annotated models (`TradingAccount`, `BotStrategy`, `PaperTrade`), zero-arg constructors, and `@PropertyName` members inside `com.example.data.model.**` so Cloud Firestore reflection never breaks under R8 obfuscation.
3. **EVT Quant Engine Protection:**
   - Keeps `com.example.data.quant.**` intact so mathematical telemetry models remain traceable.
4. **Moshi & Retrofit Serialization:**
   - Preserves `@JsonClass`, `@FromJson`, `@ToJson`, and Retrofit `@retrofit2.http.*` service interfaces in `com.example.data.network.**`.
5. **Credential Manager & Google ID:**
   - Retains `androidx.credentials.**` and `com.google.android.libraries.identity.googleid.**` classes invoked dynamically via Play Services IPC.
6. **Release Log Stripping:**
   - Uses `-assumenosideeffects` on `android.util.Log.d` and `android.util.Log.v` so sensitive runtime telemetry cannot leak to system `logcat` in release builds.

---

## 3. Enabling Full R8 Minification for Play Store Release

`app/proguard-rules.pro` is already configured and referenced in `app/build.gradle.kts` (`proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")`). When cutting a production Play Store AAB, verify `isMinifyEnabled = true` and `isShrinkResources = true` against the existing release signing configuration and run full regression tests before upload.

---

## 4. Emulator Rules Verification

All Firestore security rules are tested against the local Firebase Emulator (`127.0.0.1:8085`):

```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```
