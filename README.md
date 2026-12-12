# Money Control — Personal Finance Manager

<p align="center">
  <strong>Track income. Understand spending. Stay in control.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Database-Room-4479A1" alt="Room">
  <img src="https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle" alt="Gradle">
</p>

Money Control is an Android personal finance application built with **Kotlin** and **Jetpack Compose**. It helps users record income and expenses, review spending, set budget targets, and keep track of money lent to or borrowed from other people.

The app can also detect supported bank transaction SMS messages and notifications from selected UPI apps, then save matching transactions locally for the user to review.

## Contents

- [Features](#features)
- [Technology stack](#technology-stack)
- [How transaction detection works](#how-transaction-detection-works)
- [Project structure](#project-structure)
- [Requirements](#requirements)
- [Build and run](#build-and-run)
- [Permissions and privacy](#permissions-and-privacy)
- [Current limitations](#current-limitations)
- [Contributing](#contributing)
- [License](#license)

## Features

### Dashboard and transaction tracking
- View total, cash, and UPI balances.
- Review recent transactions.
- Record income and expenses manually.
- Add a category, note, and payment method to a transaction.
- Review spending grouped by category.

### Automatic bank SMS transaction detection
- Listen for incoming SMS broadcasts.
- Match likely transaction alerts using amount patterns and debit/credit keywords.
- Extract the transaction amount, transaction type, and available merchant or person details.
- Save detected transactions with an `Uncategorized` category so they can be reviewed.

### UPI notification detection
- Monitor notifications from configured payment apps.
- Reuse the transaction text parser to identify likely payment alerts.
- Save detected transactions locally.

The configured package identifiers include Google Pay, PhonePe, Paytm, BHIM, and Amazon Pay. Detection depends on the notification content exposed by each app and on Notification Access being enabled by the user.

### Spending targets
- Set daily, weekly, monthly, or custom-period targets.
- Create an overall spending target or a category-specific target.
- View spending progress against active targets.

### Give & Take
- Record money lent to another person.
- Record money borrowed from another person.
- Add a note and optional due date.
- Track whether a record is settled.
- Receive reminders for unsettled records with a due date.

### Notifications and reminders
- Show a notification when a transaction is detected.
- Schedule periodic background checks for due lending and borrowing records using WorkManager.

## Technology stack

| Technology | Role |
|---|---|
| Kotlin | Main application language |
| Jetpack Compose | Declarative Android UI |
| Material 3 | UI components and theming |
| Room | Local persistence and database access |
| SQLite | Database engine used by Room |
| Kotlin Coroutines and Flow | Asynchronous work and reactive data |
| Android ViewModel | UI state and presentation logic |
| WorkManager | Scheduled background reminders |
| BroadcastReceiver | Incoming SMS broadcast handling |
| NotificationListenerService | UPI app notification monitoring |
| Gradle Kotlin DSL | Build configuration |
| KSP | Room compiler integration |

## How transaction detection works

1. The SMS receiver or notification listener receives relevant text from Android.
2. The app checks whether the text resembles a transaction alert.
3. `SmsParser` looks for an amount and debit/credit indicators.
4. If parsing succeeds, the app creates a transaction record.
5. The record is stored in the local Room database and a notification is displayed.

**Important:** Detection is based on text patterns, not a direct bank or UPI API integration. Bank message formats and payment-app notifications can change, so some transactions may not be recognized or may need user review.

## Project structure

```text
MoneyControl/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/moneycontrol/app/
│   │   │   │   ├── data/          # Room entities, DAOs and database
│   │   │   │   ├── notification/  # Notification listener and reminders
│   │   │   │   ├── repository/    # Data access coordination
│   │   │   │   ├── sms/           # SMS receiver and transaction parser
│   │   │   │   ├── ui/            # Compose screens, components and theme
│   │   │   │   ├── viewmodel/     # UI state and application logic
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── MoneyControlApp.kt
│   │   │   ├── res/               # Android resources
│   │   │   └── AndroidManifest.xml
│   │   └── test/                  # SMS parser unit tests
│   └── build.gradle.kts
├── gradle/
│   └── wrapper/
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── settings.gradle.kts
└── README.md
```

## Requirements

The project configuration currently specifies:

- Android Studio
- JDK 17
- Android SDK Platform 34
- Minimum Android version: Android 8.0 (API 26)
- Gradle Wrapper: Gradle 8.7

The first Gradle sync/build requires an internet connection to download dependencies.

## Build and run

### 1. Clone the repository

Replace `YOUR_GITHUB_USERNAME` with your GitHub username.

```bash
git clone https://github.com/YOUR_GITHUB_USERNAME/money-control-android.git
cd money-control-android
```

### 2. Open the project

Open the cloned project root (`MoneyControl`) in Android Studio and allow Gradle sync to finish.

### 3. Run the app

Connect an Android device with USB debugging enabled, or start an emulator. Select the device in Android Studio and click **Run**.

### 4. Build from the command line (optional)

On Windows:

```bat
gradlew.bat assembleDebug
```

On macOS or Linux:

```bash
./gradlew assembleDebug
```

### 5. Run unit tests

On Windows:

```bat
gradlew.bat test
```

On macOS or Linux:

```bash
./gradlew test
```

## Permissions and privacy

The app declares Android permissions and special access to support its features:

| Permission or access | Purpose |
|---|---|
| `RECEIVE_SMS` | Receive incoming SMS broadcasts for transaction detection |
| `READ_SMS` | SMS-related access declared by the app |
| `POST_NOTIFICATIONS` | Display transaction and reminder notifications |
| `RECEIVE_BOOT_COMPLETED` | Support scheduled background work across device restarts |
| Notification Access | Read notifications from configured UPI apps |

UPI notification detection requires the user to enable **Notification Access** for Money Control in Android Settings. The exact settings path varies by device.

Transaction records are stored locally using Room/SQLite. The current project does not implement a remote backend or cloud synchronization. For SMS-detected transactions, the original SMS body is also stored in the transaction record for parsing/debugging. Notification-detected transaction text is stored in the transaction record as well.

Only grant SMS and Notification Access permissions if you understand and agree with this data access. Do not use real financial messages when creating public screenshots or test examples.

> **Distribution note:** SMS and notification access are sensitive capabilities. Review Google Play's current permissions and user-data policies before publishing the app through Google Play. Having a permission in the manifest does not guarantee Play Store approval.

## Current limitations

- SMS parsing uses keyword and amount patterns; it cannot guarantee recognition of every bank's message format.
- UPI detection relies on notification text made available by the source app.
- Automatically detected transactions are initially assigned the `Uncategorized` category.
- The current project does not include cloud backup or multi-device synchronization.
- The current project does not include CSV/PDF export.
- No direct bank-account or UPI API integration is implemented.

## Contributing

Suggestions, bug reports, and pull requests are welcome.

1. Fork the repository.
2. Create a branch for your change.
3. Make and test your changes.
4. Submit a pull request describing the improvement.

Please do not include real bank SMS messages, personal financial information, credentials, or other private data in issues, commits, or test fixtures.

## License

No license file is currently included in this project. Unless a license is added, the source code remains under the repository owner's copyright and others do not automatically receive permission to reuse or distribute it.

---

<p align="center">
  Made with Kotlin and Jetpack Compose.
</p>
