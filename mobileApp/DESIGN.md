# Lavender Evening UI

Android follows the [Lavender Evening Figma screens](https://www.figma.com/design/WzWuW6RjJDT5GJnSSStXGi/Untitled?node-id=243-9784).

The shared Compose theme lives in `core/designsystem`. Background `#211B29`, surface `#2D2436`, lavender `#C2A6CE`, rose `#F37E9B`, text `#F5F0F7`. Bundled Roboto includes explicit variable-font weights. SVG assets exported from Figma are local assets; the app does not depend on expiring Figma URLs. Font and icon licences accompany the assets.

Shared fields, buttons, centred category chips, cards and labelled bottom navigation are used across authentication, events, Explore, maps, profiles, follows, saved lists, chats and moderation. Interface copy and validation messages are English. User-entered content and API category names retain their original language.

The implementation uses live API data. It preserves the server's validation limits, the recovery-code password-reset flow, optional event dates, persistent drafts, photo upload retries, pagination and chat reconnection. Unknown comment counts are omitted. Event ratings use the average and a separate ratings count. Photo-free events use a title-based editorial cover; the empty photo picker contains only an Add photos action.

For local verification, use JDK 21 and an Android emulator:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Navigation tests use local HTTP fixtures and the default emulator API URL. For an APK connected to the deployed API:

```powershell
.\gradlew.bat :app:assembleDebug -PevmapDebugApiUrl=https://13.50.153.52/
```
