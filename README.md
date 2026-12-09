# Tarakandhi Express

Native Android app (Kotlin + Jetpack Compose) for Tarakandhi Express bus schedules, seat previews, and direct supervisor phone booking.

## How to get the APK

1. Make sure your GitHub repository is **PUBLIC** so the latest release download links work directly.
2. Push your code to `main` or `master` (or trigger **Build Android APKs** from the **Actions** tab).
3. Wait about **8-10 minutes** after the push for the GitHub Actions workflow to finish building and publishing the release.
4. Download the latest APKs using these permanent links (replace `USERNAME` and `REPOSITORY`):
   - Debug APK: `https://github.com/USERNAME/REPOSITORY/releases/latest/download/app-debug.apk`
   - Release APK: `https://github.com/USERNAME/REPOSITORY/releases/latest/download/app-release.apk`

### Signing the Release APK with Your Own Keystore

If you do not add signing secrets, the workflow signs `app-release.apk` with a temporary keystore for testing. To sign with your own release keystore:

1. **Generate a keystore** (run locally on your machine):
   ```bash
   keytool -genkeypair -v -keystore my.jks -alias myalias -keyalg RSA -keysize 2048 -validity 10000
   ```
   Remember the keystore password, alias (`myalias`), and key password you enter.

2. **Convert the keystore to Base64** (single line):
   ```bash
   base64 -w 0 my.jks
   ```
   *(On macOS, use `base64 -i my.jks | tr -d '\n'`.)*

3. **Add the 4 GitHub Secrets** in your repository under **Settings -> Secrets and variables -> Actions -> New repository secret**:
   - `KEYSTORE_BASE64`: The Base64 string from step 2
   - `KEYSTORE_PASSWORD`: Your keystore password
   - `KEY_ALIAS`: Your key alias (for example `myalias`)
   - `KEY_PASSWORD`: Your key password

> **Security Warning:** Keep your `my.jks` file and passwords strictly private in a safe backup. **Never** commit or upload `.jks`/`.keystore` files or passwords to your repository.
