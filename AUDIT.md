# Phase 1 audit, 23 December 2026

Method: manual review. Nothing was compiled, unit-tested or run on a device.
No Kotlin compiler, Android SDK or internet for dependencies was available.

## Fixed
1. Network screen followed only the default network, so offline Wi-Fi could be hidden while mobile data was on. It now watches Wi-Fi directly.
2. Android 12+: allowBackup=false may not stop device-to-device transfer. Added data extraction rules.
3. QR and Settings screens could not scroll, cutting off content in landscape. QR size is now capped.
4. Typed, unsaved chat text was lost on rotation.
5. Workflow used Node 20 action versions that GitHub has retired. Updated to checkout v7, setup-java v6, setup-gradle v6 (basic cache), upload-artifact v7.

## Reviewed, no change
- Compile: no errors found by reading. Only a real build can confirm this.
- Gradle: AGP 8.7.3, Gradle 8.9, JDK 17, Kotlin 2.0.21, KSP and SDK 35 versions are consistent as far as known.
- QR: signing and checking logic are consistent; four unit tests cover it. Camera scanning is handled by ZXing and is untested.
- Identity: the Keystore alias should survive restarts and updates. Uninstall or Clear data destroys it. Untested.

## Feature status
| Feature | Status |
|---|---|
| Navigation, identity, QR, contacts, settings, Wi-Fi status | Implemented, unverified |
| Chat | Saves local drafts only |
| Calls | UI only |
| Unit tests | QR card logic only; none for database, Keystore or UI |

## Known limitations
- Database is plaintext inside the app sandbox.
- Deleting a contact also deletes its drafts, with no confirmation.
- The scanner may open in landscape.
- A very long name ending in an emoji can be cut mid-character.
- QR codes have no expiry or revocation; a signature proves key ownership, not who the person is.
- No database migrations yet. A schema change needs one.
- Cloud debug builds may be signed differently each run; reinstalling then erases identity.
- Phase 2 must add the INTERNET permission (needed even for local sockets), and update the Settings text.

## Free security improvements (not yet applied)
1. SQLCipher for Android, with a random passphrase wrapped by a Keystore AES key.
2. Optional app lock with the device's screen lock or fingerprint.
3. Confirm before deleting a contact.
4. A fixed signing key stored as a GitHub Actions secret, never committed.
