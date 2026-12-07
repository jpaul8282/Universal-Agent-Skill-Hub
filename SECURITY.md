# Security Policy

## Supported Versions

| Version | Supported | Security Controls |
| :--- | :--- | :--- |
| `1.x` (Current) | :white_check_mark: Yes | Firebase App Check, Credential Manager Google Sign-In, Zero-Trust Firestore Rules, Hardened R8/ProGuard |

## Threat Model & Guarantees
- **Paper Execution Only:** Supersonic Bot executes simulated paper trades and does not hold real exchange private keys or custody user funds.
- **Per-User Data Isolation:** Every Firestore document under `/users/{userId}` requires `request.auth != null && request.auth.uid == userId` and denies cross-user listing (`allow list: if false` on `/users`).
- **No Static Secrets:** No API keys or OAuth client secrets are committed in source control or `local.properties`.

## Reporting a Vulnerability
If you discover a security issue in `firestore.rules`, ProGuard configuration, authentication handling, or EVT math bounds:
1. Do not open a public issue containing exploit payloads or tokens.
2. Document reproduction steps, affected component, and severity.
3. Submit a private security advisory to the repository maintainers for triage within 72 hours.
