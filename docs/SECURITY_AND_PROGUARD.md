# Security Architecture, Aegis Grid & ProGuard / R8 Documentation

**Supersonic Bot** follows **OpenSSF Best Practices**, **OWASP MASVS-STORAGE / MASVS-NETWORK / MASVS-AUTH**, and **Google Play Developer Policies**.

---

## 1. Security Defense Layers

| Layer | Mechanism | Artifact |
| :--- | :--- | :--- |
| **Aegis Supervision Grid** | 4-node runtime defense layer (`Identity Mesh`, `Prompt Firewall`, `Risk Supervisor`, `Treasury & Egress`) inspired by `jurgen-paul/Aegis-Secure-Identity-Supervision-Gri` | [`AegisSecurityGrid.kt`](../app/src/main/java/com/example/data/security/AegisSecurityGrid.kt) |
| **Authentication** | Credential Manager (`GetSignInWithGoogleOption` / `GetGoogleIdOption`); anonymous auth strictly disabled | [`GoogleAuthHelper.kt`](../app/src/main/java/com/example/auth/GoogleAuthHelper.kt) |
| **App Attestation** | Firebase App Check initialized synchronously before ViewModels (`DebugAppCheckProviderFactory` in debug, `RecaptchaAppCheckProviderFactory` in release) | [`AppCheckInit.kt`](../app/src/main/java/com/example/core/AppCheckInit.kt) |
| **Cloud Database AuthZ** | Zero-trust deny-by-default Firestore rules enforcing `request.auth.uid == userId`, strict field allowlists, immutable ledger records, and skill cap (`1..12`) | [`firestore.rules`](../firestore.rules) |
| **Network & Backup Hygiene** | `android:usesCleartextTraffic="false"` in Manifest; SharedPreferences excluded in `backup_rules.xml` & `data_extraction_rules.xml` | [`AndroidManifest.xml`](../app/src/main/AndroidManifest.xml) |
| **Non-Custodial Payout Guard** | Regex validation of `0x...` EVM, Solana Base58, `.cb.id`, and `.base.eth` destinations; rejects URL schemes; zero private key storage | [`CoinbasePayoutValidator.kt`](../app/src/main/java/com/example/data/payout/CoinbasePayoutValidator.kt) |
| **Code Shrinking & Deobfuscation** | R8 minification (`isMinifyEnabled = true`), resource shrinking, log stripping, and `FULL` Play Store deobfuscation symbols | [`app/proguard-rules.pro`](../app/proguard-rules.pro) |

---

## 2. Aegis Supervision Rules (`AegisSecurityGrid.kt`)

- **`AEGIS-ID-01` (Identity Mesh):** Computes a deterministic SHA-256 session digest binding Google Auth UID, active bot profile, and App Check posture.
- **`AEGIS-INJ-01` / `AEGIS-SEC-02` (Prompt & Wiki Firewall):** Scans Boss AI directives and raw wiki notes prior to inference to block prompt injections, guard-bypass commands, and private-key/mnemonic leaks.
- **`AEGIS-KILL-03` / `AEGIS-CAP-04` (Trade Supervisor):** Enforces the NOFX 3-strike consecutive loss halt and RiskProfile exposure caps.
- **`AEGIS-PAY-01..03` (Treasury & Egress Guard):** Validates Coinbase Wallet payout destinations, enforces cash-balance caps, and restricts external connectors to pinned HTTPS hosts.

---

## 3. ProGuard / R8 & Play Store Deobfuscation (`app/proguard-rules.pro`)

1. **Play Console Crash Deobfuscation (`mapping.txt` & `LineNumberTable`):**
   - `isMinifyEnabled = true` + `isShrinkResources = true` in `app/build.gradle.kts` produces `app/build/outputs/mapping/release/mapping.txt` and embeds it into `app-release.aab`.
   - `ndk { debugSymbolLevel = "FULL" }` packages native `.so` symbol tables into `native-debug-symbols.zip` inside the Play Store bundle.
   - `-renamesourcefileattribute SourceFile` + `-keepattributes SourceFile,LineNumberTable` preserve accurate stack line numbers while hiding local source filenames.
2. **Firestore Entity & Enum Preservation:**
   - Keeps `@Keep` annotated models (`TradingAccount`, `BotStrategy`, `PaperTrade`, `CloudWikiPage`, `CloudWikiLog`, `EvtEdgeScan`, `WalletPayout`), zero-arg constructors, and enum `values()`/`valueOf()`.
3. **Aegis, Payout, Wiki, EVT & AWS/Cloudflare Modules:**
   - Preserves `com.example.data.security.**`, `com.example.data.payout.**`, `com.example.data.quant.**`, `com.example.data.wiki.**`, `com.example.data.skills.**`, and `com.example.data.ai.**`.
4. **Moshi & Retrofit Serialization:**
   - Preserves `@JsonClass`, `*JsonAdapter`, `@FromJson`, `@ToJson`, and Retrofit `@retrofit2.http.*` service interfaces in `com.example.data.network.**`.
5. **Credential Manager, Firebase AI Logic & App Check:**
   - Retains `androidx.credentials.**`, `com.google.android.libraries.identity.googleid.**`, `com.google.firebase.ai.**`, and `com.google.firebase.appcheck.**`.
6. **Release Log Stripping:**
   - Strips `android.util.Log.d` and `android.util.Log.v` via `-assumenosideeffects` so telemetry cannot leak to `logcat` in release builds.

---

## 4. Verification Commands

```bash
# Firestore zero-trust security rules test suite (emulator on port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# Full JVM & Robolectric test suite
./gradlew :app:testDebugUnitTest --rerun-tasks
```
