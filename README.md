# PyOlympiad 2.0 — Android APK starter

This is a **new Android wrapper and browser-based Python learning prototype**, not a compiled APK and not a direct conversion of the Flask server from roboticsapp-jpg/PyOlympiad. It includes an editor, Pyodide-based Python runtime, exercises, themes, local storage, and code import/export. The runtime downloads from a public CDN at first use and requires internet. Browser/WebView compatibility and APK build have **not yet been tested**.

## Build entirely online (no PC tools)

1. Log in to GitHub and create a **new empty repository** under your own account, e.g. `PyOlympiad-Android`. Alternatively, use a repository in which the connected account has push access.
2. Upload the **contents of this ZIP** to the repository root, preserving `.github/workflows/android-apk.yml`, using GitHub's file upload or a Codespace. GitHub's normal browser upload may hide hidden directories; in that case, create `.github/workflows/android-apk.yml` using **Add file → Create new file** with the workflow content supplied in this ZIP.
3. Open **Actions → Build PyOlympiad Android APK → Run workflow**. If Actions are disabled, enable them for that repository in Settings → Actions.
4. Once the run succeeds, open the workflow run → **Artifacts → PyOlympiad-2.0-debug-apk**. Download the ZIP and extract `app-debug.apk`.
5. Transfer the APK to an Android device and install it. You may need to allow installation from that source. This is a debug-signed APK intended only for testing, **not for Play Store distribution**.

## Technical notes

- Application ID: `com.pyolympiad.mobile`; Android 8.0+ (`minSdk 26`).
- Requires network connectivity to load the Pyodide runtime; the editor UI is bundled with the APK.
- Uses a WebViewAssetLoader secure local HTTPS origin with AndroidX WebKit.
- Python execution occurs inside a Web Worker/WebAssembly runtime (no Flask server required).
- This is not a hardened isolation boundary for adversarial programs. Do not submit secrets into student code.
- Challenge descriptions do **not** implement automatic grading yet.
- APK and runtime need device testing before claiming production readiness.

## Attribution

Based on the concept of [PyOlympiad](https://github.com/roboticsapp-jpg/PyOlympiad). The source repository currently does not provide a software license, so this distribution does **not** copy its frontend or backend code. Confirm licensing/ownership before distributing the original project's code or branding.
