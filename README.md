# Cost Time

A Light Phone III tool that shows what a purchase really costs in time: enter a price and see it as hours of work at your hourly rate. Built with Kotlin and Compose against the Light SDK.

- SDK tag: `v0.4.2` (pinned worktree `~/workspace/light-sdk-v0.4.2-costtime`, created by `tool/scripts/sdk-worktree.sh`)
- Package: `com.davidnwogu.costtime`

## Build

Requires JDK 17 and the Android SDK at `~/Library/Android/sdk`. Always build through the wrapper:

```bash
tool/scripts/sdk-worktree.sh                      # once: create the SDK worktree
tool/gradlew-sdk :tool:testDebugUnitTest          # unit tests
tool/gradlew-sdk :tool:assembleDebug              # APK in tool/build/outputs/apk/debug/
tool/gradlew-sdk :tool:uploadTool -Pdevice.ip=<phone IP> -Pdevice.token="$(cat ~/.config/light-phone/device-token.txt)"
```

## Device checklist

- [ ] Each screen renders and fits (no clipped or truncated text, nothing drawn over the top bar).
- [ ] Every disabled, loading, offline and error state.
- [ ] Background: lock screen, leaving the tool while it works, reopening it.
- [ ] Offline for more than 15 minutes with the tool closed, then back online.
- [ ] Sign-in expiry and re-pairing (if there is a server).
- [ ] Install over an older build (raise `versionCode`).
