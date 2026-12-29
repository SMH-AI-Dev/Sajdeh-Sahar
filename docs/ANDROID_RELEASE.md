# Sajdeh Sahar — Android Release Setup

This repository builds a **signed release APK and AAB** and publishes both as GitHub Release assets.

## Signing configuration

The Android module currently fixes the release key alias to `upload`. Keep that alias stable for every update to the same application ID.

Create or use one permanent upload keystore. Do not generate a new key for each release, do not commit the keystore, and do not paste passwords or the keystore into source files or chat.

Add these repository Actions secrets under **Settings → Secrets and variables → Actions**:

| Secret | Value |
|---|---|
| `SAJDEH_RELEASE_KEYSTORE_BASE64` | Base64-encoded bytes of the permanent `my-upload-key.jks` file |
| `SAJDEH_RELEASE_STORE_PASSWORD` | Keystore password |
| `SAJDEH_RELEASE_KEY_PASSWORD` | Password for alias `upload` |

The alias must be exactly `upload`, matching `app/build.gradle.kts`.

### Windows PowerShell: encode the existing keystore

Run locally on the machine that holds the keystore:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\path\to\my-upload-key.jks")) | Set-Clipboard
```

Paste the clipboard contents directly into the GitHub secret value. Never commit the resulting Base64 text or keystore.

If no permanent keystore exists yet, create one once with Android Studio or `keytool`, using alias `upload`, and securely back up the JKS file and both passwords. Loss of the key can prevent updates to existing sideloaded installations; Google Play App Signing has a separate upload-key recovery process.

## Release process

1. Configure all three secrets above.
2. Ensure the app's `versionCode` is greater than the previous published version for every subsequent release.
3. Create and push a version tag, for example:

   ```bash
   git tag v1.0.0
   git push origin v1.0.0
   ```

4. GitHub Actions runs unit/Robolectric tests, builds the signed APK and AAB, verifies both files exist, and creates a GitHub Release with both assets.
5. Verify the release page and install-test the APK on a physical Android device before broad distribution.

## Current project constraints

- Application ID: `com.aistudio.sabavaqt.mhrkpt` — do not change for updates.
- Release key alias: `upload` — do not change for updates.
- Current declared version: `1.0` (`versionCode = 1`).
- Compile SDK: Android 37.
- The repository does not contain a Gradle Wrapper JAR, so CI installs and invokes Gradle 9.3.1 directly rather than relying on `./gradlew`.
- Existing project notes report JVM/Robolectric test success, but emulator/device visual QA and real alarm/notification behavior remain unverified.
