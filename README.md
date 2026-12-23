# PLUG NETWORK — Phase 1

Status: written but not yet compiled or run.

| Feature | State |
|---|---|
| Navigation, device identity (Keystore, P-256) | Functional |
| Signed QR contact exchange, contact list | Functional |
| Network status (Wi-Fi/addresses) | Functional |
| Settings: name, screenshot block, wipe | Functional |
| Chat | Local drafts only, nothing is sent |
| Calls | UI only |

P-256 replaces the design's Ed25519: Android 12 Keystore does not provide Ed25519.

## Build with GitHub Actions (free for public repos)
Unzip into a new folder, then:

    git init && git add . && git commit -m "Phase 1"
    git branch -M main
    git remote add origin https://github.com/YOUR_NAME/plug-network.git
    git push -u origin main

Open the repo's Actions tab, pick the run, download `plug-debug-apk`, unzip, install.

Note: each cloud build may use a different debug signing key. Installing a newer
build can then require uninstalling, which deletes your identity and contacts.

## Build in Termux
Needs JDK 17, Gradle 8.9, Android SDK 35 and internet for the first dependency download.

    cd android-app
    echo "sdk.dir=$ANDROID_HOME" > local.properties
    gradle testDebugUnitTest assembleDebug -Pandroid.aapt2FromMavenOverride=$PREFIX/bin/aapt2

## Test on the phone
1. Open My QR, restart the app, confirm the ID is unchanged.
2. Scan a second phone's code (any borrowed Android 8+ phone).
3. Save a chat draft; it must show "not sent".
4. With mobile data on, turn Wi-Fi off and on; the Network screen should follow.
