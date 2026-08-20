# SmartWallet: AppFunctions in Action

A complete, production-grade Android reference application demonstrating how to turn an Android app into an **On-Device AI Tool Provider** using `androidx.appfunctions`, **KSP Schema Extraction**, and **Clean Architecture**.

> **Google I/O Extended New Cairo Reference Code**  
> Speaker: Ali Mansour

---

## Key Highlights

- **Dual-Channel Architecture**: Connects both human user taps (Jetpack Compose) and headless AI agents (`@AppFunction`) to the exact same pure Kotlin **Domain Use Cases**.
- **KSP Schema Extraction**: Automatic build-time JSON schema generation from Kotlin data classes and KDoc descriptions.
- **Zero-Trust Security**: Enforces runtime user confirmation (`isUserConfirmed`) and caller UID package verification.
- **Idempotency Protection**: Accepts client-generated UUID keys to prevent double-charging on agent retries.
- **Reactive UI Bridge**: Room database changes emit down `StateFlow` streams, updating the Jetpack Compose UI headlessly in real time when an AppFunction is executed.
- **CLI Testing via ADB**: Complete recipes to test capabilities with `adb shell cmd appfunctions` without requiring an active LLM session.

---

## Project Structure

```
dev.alimansour.smartwallet/
├── domain/
│   ├── model/          <- TransferCommand, TransactionReceipt, DomainResult
│   ├── repository/     <- WalletRepository interface
│   └── usecase/        <- GetBalanceUseCase, TransferFundsUseCase, ObserveBalanceUseCase
├── data/
│   ├── local/          <- Room entities, DAOs, WalletDatabase
│   └── repository/     <- WalletRepositoryImpl
├── functions/
│   ├── model/          <- TransferFundsInput, TransferFundsResult (Sealed)
│   ├── security/       <- SecurityGatekeeper (UID verification)
│   ├── service/        <- WalletAppFunctionService (BIND_APP_FUNCTION_SERVICE)
│   └── WalletAppFunctions.kt <- @AppFunction annotated methods
└── ui/
    ├── theme/          <- Material 3 Dark theme
    ├── wallet/         <- WalletScreen, WalletViewModel, WalletUiState
    └── MainActivity.kt
```

---

## Testing AppFunctions via ADB

You can test AppFunction capabilities on an Android 15+ emulator or device directly from your terminal:

```bash
# 1. List registered capabilities
adb shell cmd appfunctions list-functions --package dev.alimansour.smartwallet

# 2. Query balance
adb shell cmd appfunctions execute-function \
  --package dev.alimansour.smartwallet \
  --function-id dev.alimansour.smartwallet.functions.WalletAppFunctions#getWalletBalance \
  --params '{}'

# 3. Transfer funds
adb shell cmd appfunctions execute-function \
  --package dev.alimansour.smartwallet \
  --function-id dev.alimansour.smartwallet.functions.WalletAppFunctions#transferFunds \
  --params '{"recipient":"Omar","amount":30.0,"idempotencyKey":"tx_12345"}'
```

---

## Running Unit Tests

Run the test suite on the JVM without an emulator:

```bash
./gradlew testDebugUnitTest
```

---

## License
Apache 2.0


---

## Using Google's Official Testing Agent App

Google provides a dedicated open-source caller agent app in the official [`android/appfunctions`](https://github.com/android/appfunctions) repository.

### Quick Setup:
Run our automated script to clone and launch Google's testing agent:

```bash
./scripts/setup_google_testing_agent.sh
```

### Manual Setup:
1. Clone Google's repository:
   ```bash
   git clone https://github.com/android/appfunctions.git
   cd appfunctions/agent
   ```
2. Build and launch with privileged permissions:
   ```bash
   ./run_privileged.sh
   ```
3. Open the Testing Agent on your Android 16 emulator and select **`dev.alimansour.smartwallet`** to test `getWalletBalance` and `transferFunds`!
