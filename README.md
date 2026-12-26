# Time Cost

See what a price costs in your own working time, on the Light Phone III.

- Type a price and see the work it takes to earn it, updated with every key.
- For a monthly salary, enter your take-home pay, hours per workday and days per week. Results are in
  workdays, hours and minutes.
- For hourly pay, enter the take-home pay and hours from one paycheck. Results are in hours and minutes.

It works offline and collects nothing: your pay settings stay on the phone, and prices aren't saved.
Android lists internet and camera permissions for it because the Light SDK adds them to every tool; this
one uses neither.

## Build

Built with Kotlin and the [Light SDK](https://github.com/lightphone/light-sdk), v0.4.8. You need JDK 17, the
Android SDK at `~/Library/Android/sdk`, and a clone of the Light SDK at `~/workspace/light-sdk`.

```bash
tool/gradlew-sdk :tool:testDebugUnitTest     # unit tests
tool/gradlew-sdk :tool:assembleDebug         # APK in tool/build/outputs/apk/debug/
```

To install it on a phone, open the phone's Tool Manager, save its key with
`tool/scripts/save-device-key.sh`, then run:

```bash
tool/gradlew-sdk :tool:uploadTool -Pdevice.url=http://<name>.local:54448 \
  -Pdevice.token="$(cat ~/.config/light-phone/device-token.txt)"
```

How it works: [docs/design.md](docs/design.md)

## Support

If this tool is useful to you, you can [support my work on Ko-fi](https://ko-fi.com/dnwogu).

## Licence

[MIT](LICENSE)
