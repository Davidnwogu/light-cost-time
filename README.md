# Cost Time

A Light Phone III tool that shows what a purchase really costs in time: enter a price and see how much work it takes to earn it, based on your monthly net salary, or for hourly pay, the take-home pay and hours on one paycheck. The result is shown in minutes, hours or days. Built with Kotlin and Compose against the Light SDK.

- SDK tag: `v0.4.2` (pinned worktree `~/workspace/light-sdk-v0.4.2-costtime`, created by `tool/scripts/sdk-worktree.sh`)
- Package: `com.davidnwogu.costtime`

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

All checked on a Light Phone III, 2026-12-10 (v0.1.0, SDK v0.4.2).

- [x] Each screen fits: no clipping, nothing drawn over the top bar.
- [x] ← exits the tool.
- [x] Number-pad taps register reliably.
- [x] The ⌫ and ⚙ glyphs render.
- [x] First run → Settings → back without saving shows the hint (no loop).
- [x] Save monthly 2200 / 8 / 5, then type 120 → "1 day 1 h 27 min of work".
- [x] Change to hourly while a price is typed → the price is kept and the result updates.
- [x] An amount of "2,200" is refused with the hint.
- [x] Largest price 999999999.99 at hourly 0.01 wraps instead of being clipped.
- [x] Settings persist after closing and reopening the tool.
- [x] Install over an older build (raise `versionCode`).
