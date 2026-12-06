# Ledgerly Android Studio project

Native Android app built with Kotlin + Jetpack Compose, preserving the original Ledgerly light theme, purple accent, dashboard, POS, inventory, customers, invoices, reports and settings layout.

## Open and run
1. Extract the ZIP.
2. Open the `LedgerlyAndroid` folder in Android Studio.
3. Allow Gradle sync (internet is required to download Android dependencies).
4. Run on an Android 7.0+ device/emulator (minSdk 24).

Package: `com.ledgerly.app`

## Included in this build
- Existing Ledgerly screens and visual style retained.
- POS cart with quantity controls, GST estimate, cash/UPI split, and one held bill that can be resumed during the current app session.
- Inventory CSV export through Android's share sheet.
- Shareable product-label preview containing a product name and barcode/SKU text.
- WhatsApp payment reminder: opens a prefilled message for the user to review and send.
- Shareable JSON snapshot of the sample product catalogue/customer count.
- Invoices includes a Returned filter; Tools page groups the new utilities.

## Important limitations
This is still a front-end/local demo, not a production accounting system. The original uploaded website is itself a UI starter and has no connected backend. This build does not yet implement camera barcode scanning, real barcode/QR image encoding, direct A4/thermal printer integration, file-based restore/import, persistent database/cloud sync, real invoice posting, actual return/credit-note ledger entries, GST-compliant filing/export, authentication/team permissions, or automatic WhatsApp sending. The WhatsApp action only opens a prefilled message. Held bills are in-memory and reset when the app process is closed. Sample GSTIN, names, amounts and records are placeholders; do not use them as business records.

## Build
Use Android Studio **Build > Make Project**. Or on Windows from the project root: `gradlew.bat assembleDebug`.
