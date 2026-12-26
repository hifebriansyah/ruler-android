# Ruler for Android

The Android app of [Ruler](../ruler-web/README.md): a small Java shell (Android 8 and later, with an up-to-date Android System WebView) around the page in
`assets/`. It tells the page how big the screen really is. It has no permissions, so also no internet.

`assets/` is a copy. Change `../ruler-web`, then run `python3 ../ruler-web/tools/sync_apps.py`.

Build: `./build_apk.sh` makes `ruler.apk`. Install: `adb install -r ruler.apk`.
