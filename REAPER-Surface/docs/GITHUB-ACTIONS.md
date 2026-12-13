# GitHub Actions — APK

## Workflow
The workflow `REAPER Surface Android APK` is triggered by:
- pushes that change files under `REAPER-Surface/` or the workflow itself;
- pull requests with changes in those paths;
- manual dispatch from the Actions tab.

## Retrieve the APK
1. Open the repository's **Actions** tab.
2. Select **REAPER Surface Android APK**.
3. Open the latest successful run.
4. Download the artifact `REAPER-Surface-Android10-debug`.

The artifact is a debug APK for testing, not a Play Store release. It is not signed with a production release key.

## If no run appears
Check that GitHub Actions is enabled in repository Settings → Actions → General and that the account/app integration has Actions read/write permissions as required. The GitHub connector used for repository files does not expose all repository settings or workflow-dispatch operations.

## Current limitations
A green Android build validates compilation only. It does not prove the Android app can communicate with REAPER: the Windows Bridge and ReaScript integration are separate work items and must be tested on a real Windows/REAPER setup.
