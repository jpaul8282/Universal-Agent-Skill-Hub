# Google Play Store Go-Live & Deobfuscation Runbook

This guide covers everything required to build, sign, verify, and publish **Supersonic Bot** (`com.aistudio.supersonicbot.kzvqmr`) to **Google Play Console**.

---

## 1. Release Build Configuration (`app/build.gradle.kts`)

The `release` build type is configured for Google Play production distribution:

- `isMinifyEnabled = true` — Enables **R8** code shrinking, obfuscation, and optimization.
- `isShrinkResources = true` — Strips unused drawables/resources before `.aab` packaging.
- `proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")` — Uses hardened ProGuard rules preserving Firestore `@Keep` models, Moshi `@JsonClass` adapters, Credential Manager, Firebase AI Logic, and Aegis/EVT/Payout modules while stripping `Log.d`/`Log.v`.
- `ndk { debugSymbolLevel = "FULL" }` — Packages native `.so` symbol tables for automatic crash deobfuscation in Play Console.
- `dependenciesInfo { includeInApk = false; includeInBundle = true }` — Includes Play Console SDK dependency metadata in the AAB while omitting it from raw APKs.

---

## 2. Signing & Environment Secrets

Never commit keystores or `.env` files (enforced by `.gitignore`). Provide release upload signing credentials via environment variables:

```bash
export KEYSTORE_PATH="/secure/path/my-upload-key.jks"
export STORE_PASSWORD="your-keystore-password"
export KEY_PASSWORD="your-upload-key-password"
```

Optional API keys (such as `BLOCKWORKS_API_KEY`) live in the **AI Studio Secrets panel** or a local untracked `.env` copied from `.env.example`.

---

## 3. Building the Signed App Bundle & Deobfuscation Symbols

Run the full verification suite before cutting the release bundle:

```bash
# 1. Run JVM & Robolectric unit tests
./gradlew :app:testDebugUnitTest --rerun-tasks

# 2. Verify Firestore zero-trust security rules against local emulator (port 8085)
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js

# 3. Build Google Play release Android App Bundle (.aab)
./gradlew :app:bundleRelease
```

### Play Store Upload Artifacts Generated

| Artifact | Path | Google Play Console Destination |
| :--- | :--- | :--- |
| **Signed App Bundle** | `app/build/outputs/bundle/release/app-release.aab` | **Production / Testing -> App bundles** |
| **ProGuard / R8 Deobfuscation Map** | `app/build/outputs/mapping/release/mapping.txt` | **App bundle explorer -> Downloads -> ReTrace mapping file** (also auto-embedded inside `.aab`) |
| **Native Debug Symbols** | `app/build/outputs/native-debug-symbols/release/native-debug-symbols.zip` | **App bundle explorer -> Downloads -> Native debug symbols** (auto-embedded when `debugSymbolLevel = "FULL"`) |

> **Note:** Both `mapping.txt` and native debug symbols are embedded automatically inside `app-release.aab` by Android Gradle Plugin; keep a separate copy of `mapping.txt` archived per `versionCode` for offline ReTrace triage.

---

## 4. Firebase Production & App Signing Checklist

1. **Google Play App Signing Fingerprints:**
   - Copy the **App signing key certificate** `SHA-1` and `SHA-256` from **Play Console -> Setup -> App signing** and register them in **Firebase Console -> Project Settings -> Android App**.
2. **Firebase App Check:**
   - Debug builds use `DebugAppCheckProviderFactory`; release builds use `RecaptchaAppCheckProviderFactory` (with `recaptcha_site_key` in `app/src/main/res/values/firebase_applet_config.xml`).
   - Confirm Firebase App Check enforcement is active for **Firebase AI Logic** and **Cloud Firestore**.
3. **Deploy Firestore Security Rules:**
   ```bash
   firebase deploy --only firestore:rules
   ```

---

## 5. Cloudflare Workers HFT Edge Companion (Optional Edge Backend)

To deploy the companion Cloudflare Worker (`cloudflare-worker/`):

```bash
cd cloudflare-worker
npm install
chmod +x deploy.sh
./deploy.sh
```

---

## 6. Google Play Policy & Data Safety Declarations

- **App Title (`strings.xml` / `metadata.json`):** `Supersonic Bot` (14 characters, no emojis or promotional claims).
- **Network Security:** `android:usesCleartextTraffic="false"` enforces strict HTTPS across all feeds.
- **Permissions:** Only `INTERNET` and `ACCESS_NETWORK_STATE` (install-time). Zero storage, camera, microphone, or location permissions requested.
- **Backup Isolation:** `backup_rules.xml` and `data_extraction_rules.xml` exclude all `sharedpref` files from device backups and cloud transfers.
- **Financial & Crypto Compliance:** Clearly labeled **Paper Trading & Simulated USDC Treasury Settlement**; never requests, stores, or transmits private keys or recovery phrases.
