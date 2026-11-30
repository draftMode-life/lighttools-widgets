# Permanent Android signing
Run locally on a trusted computer with Java keytool and GitHub CLI (gh) installed. Never commit the keystore or password. Keep a secure offline backup of both; the same key is required for every future update.

```bash
umask 077
mkdir -p "$HOME/.lighttools-signing"
keytool -genkeypair -keystore "$HOME/.lighttools-signing/widgets.p12" -storetype PKCS12 -alias lighttools -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=LightTools Widgets"
gh auth login
base64 -w0 "$HOME/.lighttools-signing/widgets.p12" | gh secret set LTW_KEYSTORE_B64 --repo draftMode-life/lighttools-widgets
gh secret set LTW_KEYSTORE_PASSWORD --repo draftMode-life/lighttools-widgets
gh workflow run android.yml --repo draftMode-life/lighttools-widgets
```
Enter the same keystore password when prompted by gh. Do not generate a replacement key for later versions. The workflow fails closed if signing secrets are absent. The initial switch from a debug signer requires uninstalling the old app; Android removes its widgets and private preferences. Save your setup links securely before that transition. Future builds retain application ID life.draftmode.widgets, provider class and preferences, and increment versionCode. No automatic APK download is included yet.
