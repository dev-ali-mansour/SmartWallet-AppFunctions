# SmartWallet: Android AppFunctions in Action

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Android Gradle Plugin](https://img.shields.io/badge/AGP-9.3.1-green.svg?logo=android)](https://developer.android.com/studio/releases/gradle-plugin)
[![AppFunctions](https://img.shields.io/badge/androidx.appfunctions-1.0.0--alpha10-purple.svg)](https://developer.android.com/jetpack/androidx/releases/appfunctions)
[![Target SDK](https://img.shields.io/badge/Target_SDK-37_(Android_16)-orange.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

A complete, production-grade Android reference application demonstrating how to turn an Android app into an **On-Device AI Tool Provider** using `androidx.appfunctions`, **KSP Schema Extraction**, Jetpack Compose, Room Database, and **Clean Architecture**.

> **Google I/O Extended New Cairo Reference Implementation**  
> Speaker / Author: [Ali Mansour](https://github.com/AliMansour)

---

## 🌟 Key Highlights

- **Dual-Channel Architecture**: Connects both human user taps (Jetpack Compose) and headless AI agents (`@AppFunction`) to the exact same pure Kotlin **Domain Use Cases**.
- **KSP Schema Extraction**: Automatic build-time JSON schema generation from Kotlin data classes and KDoc descriptions (`isDescribedByKDoc = true`).
- **Idempotency Protection**: Accepts client-generated UUID keys to prevent double-charging on agent retries or connection drops.
- **Reactive UI Bridge**: Room database changes emit down `StateFlow` streams, updating the Jetpack Compose UI headlessly in real time when an AppFunction is executed.
- **CLI Testing via ADB**: Ready recipes to test capabilities with `adb shell cmd appfunctions` without requiring an active LLM session.

---

## 📂 Project Structure

```
dev.alimansour.smartwallet/
├── domain/
│   ├── model/          <- TransferCommand, TransactionReceipt, DomainResult
│   ├── repository/     <- WalletRepository interface
│   └── usecase/        <- GetBalanceUseCase, TransferFundsUseCase, ObserveBalanceUseCase
├── data/
│   ├── local/
│   │   ├── dao/        <- WalletDao, TransactionDao
│   │   ├── db/         <- WalletDatabase (Room)
│   │   └── entity/     <- WalletEntity, TransactionEntity
│   └── repository/     <- WalletRepositoryImpl
├── functions/
│   ├── model/          <- TransferFundsInput, TransferFundsResult, WalletBalanceResult
│   └── service/        <- AbstractWalletAppFunctionService (@AppFunctionServiceEntryPoint)
└── ui/
    ├── theme/          <- Material 3 Dark theme (Color, Theme, Type)
    ├── wallet/         <- WalletScreen, WalletViewModel, WalletUiState
    └── MainActivity.kt
```

---

## 🧪 Testing AppFunctions via ADB

You can test AppFunction capabilities on an Android 15+ emulator or device directly from your terminal:

```bash
# 1. List registered capabilities
adb shell cmd appfunctions list-functions --package dev.alimansour.smartwallet

# 2. Query balance
adb shell cmd appfunctions execute-function \
  --package dev.alimansour.smartwallet \
  --function-id dev.alimansour.smartwallet.functions.service.WalletAppFunctionService#getWalletBalance \
  --params '{}'

# 3. Transfer funds
adb shell cmd appfunctions execute-function \
  --package dev.alimansour.smartwallet \
  --function-id dev.alimansour.smartwallet.functions.service.WalletAppFunctionService#transferFunds \
  --params '{"recipient":"Omar","amount":30.0,"idempotencyKey":"tx_12345"}'
```

### Automated Script:
```bash
./scripts/test_appfunctions_adb.sh
```

---

## 🤖 Using the AppFunctions Testing Agent

The repository includes Google's official **AppFunctions Testing Agent** located at `../agent`.

### Quick Setup:
1. Navigate to the agent module:
   ```bash
   cd ../agent
   ```
2. Build and launch with privileged permissions:
   ```bash
   ./run_privileged.sh --build
   ```
3. Open the Testing Agent on your Android 15/16 emulator and select **`dev.alimansour.smartwallet`** to test `getWalletBalance` and `transferFunds` interactively!

---

## 🔬 Running Unit Tests

Run the test suite on the JVM without an emulator:

```bash
./gradlew testDebugUnitTest
```

---

## 📄 License

Apache License 2.0
