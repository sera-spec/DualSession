# DualSession physical-device test plan

Target device: Samsung Galaxy S21 Ultra. Record the exact Android version and One UI version before testing.

## Gate 1: Install and start

- [ ] Debug APK installs over no unrelated package.
- [ ] App opens without crashing.
- [ ] Installed-app scan displays expected user apps.
- [ ] Android's install-unknown-apps permission is requested only when needed.

## Gate 2: Clone independence

Use a simple, non-sensitive app first.

- [ ] Create clone 1.
- [ ] Install clone 1 through Android's installer.
- [ ] Create clone 2 of the same original.
- [ ] Confirm original, clone 1, and clone 2 have distinguishable launcher entries.
- [ ] Sign into separate test accounts, where applicable.
- [ ] Confirm changing app data in one copy does not change another copy.

A clone that is rejected because of signing, integrity, licensing, or anti-tamper checks is a compatibility failure, not proof that all apps can be cloned.

## Gate 3: Samsung pop-up view

- [ ] Open the original app and verify it appears in Recents.
- [ ] From Recents, tap its app icon and choose **Open in pop-up view**.
- [ ] Move and resize the window.
- [ ] Minimize it into a floating icon.
- [ ] Restore it from the floating icon.
- [ ] Repeat with a cloned copy.
- [ ] Check whether both remain active when one is in the background.

Samsung's own multi-window implementation controls these window operations. DualSession cannot force an app that opts out of multi-window or stops itself in the background to remain active.

## Gate 4: Roblox-specific test

Only run after Gates 1 to 3 pass.

- [ ] Attempt to create a Roblox clone.
- [ ] Record whether the clone installs.
- [ ] Record whether it opens and reaches the login screen.
- [ ] Test a secondary Roblox account.
- [ ] Open both Roblox apps separately.
- [ ] Test split-screen and pop-up view.
- [ ] Record whether either client pauses, closes, or disconnects when backgrounded.

Do not record passwords, session cookies, or authentication tokens in test logs.
