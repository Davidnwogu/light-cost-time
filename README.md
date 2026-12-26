# Time Cost

A Light Phone III tool that shows what a purchase really costs in time: enter a price and see how much work it takes to earn it, based on your monthly net salary, or for hourly pay, the take-home pay and hours on one paycheck. The result is shown in hours and minutes, plus workdays for a monthly salary. Built with Kotlin and Compose against the Light SDK.

- SDK tag: `v0.4.2` (pinned worktree `~/workspace/light-sdk-v0.4.2-timecost`, created by `tool/scripts/sdk-worktree.sh`)
- Package: `com.davidnwogu.timecost`

## Build

Requires JDK 17 and the Android SDK at `~/Library/Android/sdk`. Always build through the wrapper:

```bash
tool/scripts/sdk-worktree.sh                      # once: create the SDK worktree
tool/gradlew-sdk :tool:testDebugUnitTest          # unit tests
tool/gradlew-sdk :tool:assembleDebug              # APK in tool/build/outputs/apk/debug/
tool/gradlew-sdk :tool:uploadTool -Pdevice.ip=<phone IP> -Pdevice.token="$(cat ~/.config/light-phone/device-token.txt)"
# If the Tool Manager shows a `<name>.local:54448` address, pass it instead of device.ip:
tool/gradlew-sdk :tool:uploadTool -Pdevice.url=http://<name>.local:54448 -Pdevice.token="$(cat ~/.config/light-phone/device-token.txt)"
```

## Device checklist

Items were checked on a Light Phone III by 2026-12-26 (v0.4.0, SDK v0.4.2), except where marked.

- [x] Each screen fits: no clipping, nothing drawn over the top bar.
- [x] The main screen has no ← button; the phone's home button leaves the tool.
- [x] Number-pad taps register reliably.
- [x] The ⌫ and ⚙ glyphs render.
- [x] First run → Settings → back without saving shows the hint (no loop).
- [x] Save monthly 2200 / 8 / 5, then type 120 → "1 day 1 h 27 min of work".
- [x] First use, for both pay types: every settings field shows 0 with an example under it, nothing is clipped, and Save stays dimmed until all of them are filled in.
- [x] Paid hourly asks only for take-home and hours on that paycheck.
- [x] With 120 typed, change to Paid hourly and save 1240 take-home / 80 hours → the price is kept and the result becomes "7 h 45 min of work". 6000 gives "387 h 6 min of work", with no days.
- [x] Hourly settings saved in 0.3.0 still work after updating.
- [x] On a new install, after saving Paid hourly, switching to Monthly shows 0 for Hours per workday and Days per week (emulator only).
- [x] The number pad stops at two decimals, and Days per week has no decimal key.
- [x] Largest price 999999999.99 with Paid hourly at 0.01 take-home for 1 hour: nothing is clipped (the price itself is too short to reach the screen edge).
- [x] Settings persist after closing and reopening the tool.
- [x] Install over an older build (raise `versionCode`).

## Support

If this tool is useful to you, you can [support my work on Ko-fi](https://ko-fi.com/dnwogu).
