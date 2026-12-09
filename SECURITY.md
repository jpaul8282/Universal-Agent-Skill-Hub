# Security Policy

## Supported Versions

| Version | Supported | Security Controls |
| :--- | :--- | :--- |
| `1.x` (Current) | :white_check_mark: Yes | Aegis Identity & Supervision Grid, Firebase App Check, Credential Manager Google Sign-In, Zero-Trust Firestore Rules, Hardened R8/ProGuard + Play Store Symbols |

## Threat Model & Guarantees
- **Paper Trading & Non-Custodial Wallet Handoff:** Supersonic Bot executes simulated paper trades and simulated USDC treasury payouts. It never custodies funds or requests, stores, or transmits private keys or recovery phrases.
- **Aegis Secure Identity & Supervision Grid:** Runtime firewall and supervisor layer (`github.com/jurgen-paul/Aegis-Secure-Identity-Supervision-Gri`) enforcing session UID attestation, prompt-injection/secret-leak filtering, 3-strike loss halts, and HTTPS host pinning.
- **Per-User Data Isolation:** Every Firestore document under `/users/{userId}` requires `request.auth != null && request.auth.uid == userId`, validates strict field schemas/bounds, locks immutable receipts (`payouts`, `wikiLogs`, `evtScans`), and denies cross-user listing (`allow list: if false` on `/users`).
- **OS-Level Network & Backup Hardening:** Enforces `android:usesCleartextTraffic="false"` and excludes `sharedpref` domains in `backup_rules.xml` and `data_extraction_rules.xml`.
- **No Static Secrets:** Zero API keys or release upload keystores committed to source control; release R8 strips debug/verbose logs (`Log.d`, `Log.v`).

## Reporting a Vulnerability
If you discover a security issue in `firestore.rules`, `AegisSecurityGrid.kt`, ProGuard rules, payout validation, or authentication handling:
1. Do not open a public issue containing exploit payloads or tokens.
2. Document reproduction steps, affected component, and severity.
3. Submit a private security advisory to the maintainers for triage within 72 hours.
