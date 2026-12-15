# Bulk Message Pro — Android starter (v0.1.0)

This is the initial native Android source project. It is a development starter, not a finished production APK.

## Included
- Android Kotlin application shell
- Import `.xlsx` (first sheet; column A = name, column B = phone) using Apache POI
- Import simple `.csv` (first row is treated as a header; column A = name, column B = phone)
- Read saved phone contacts after Android permission
- De-duplicate imported numbers in the app's in-memory contact list
- Open a pre-filled WhatsApp chat for one number using `wa.me`
- Send a single SMS after Android `SEND_SMS` permission

## Not yet implemented
- Persistent database and contact groups
- Multi-recipient campaign queue and delivery reporting
- Background campaign scheduling
- Official WhatsApp Cloud API backend and Meta account connection
- Consent/opt-out database and production-grade import column mapping
- Automated tests, signing configuration, and release APK

## Build
Open this folder in Android Studio or AndroidIDE with JDK 17 and Android SDK 35 installed. Sync Gradle, then build:
`app > Tasks > build > assembleDebug`

Debug APK output:
`app/build/outputs/apk/debug/app-debug.apk`

The first build downloads Android Gradle Plugin, AndroidX and Apache POI dependencies, so internet access is needed during build.

## Excel format
Use the first worksheet with:
- Column A: Name
- Column B: Phone
- First row: headers

CSV uses the same two-column format.

## Important messaging and compliance notes
- WhatsApp handoff opens a chat with a prefilled message; the user must review and press Send. This app does not automate consumer WhatsApp sending.
- Official WhatsApp Business Platform automation requires Meta business onboarding, approved templates where applicable, valid opt-in, API credentials, a secure backend, and applicable Meta charges. Do not embed access tokens in the APK.
- SMS may incur carrier charges. SMS permissions and Google Play policy restrictions apply. Use only for opted-in recipients and provide opt-out handling.
- The current starter keeps contacts in memory only; it does not write Excel-imported contacts into the phone address book.
