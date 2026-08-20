# SmartWallet: Android AppFunctions Reference Architecture

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Android Gradle Plugin](https://img.shields.io/badge/AGP-9.3.1-green.svg?logo=android)](https://developer.android.com/studio/releases/gradle-plugin)
[![AppFunctions](https://img.shields.io/badge/androidx.appfunctions-1.0.0--alpha10-purple.svg)](https://developer.android.com/jetpack/androidx/releases/appfunctions)
[![Compose BOM](https://img.shields.io/badge/Compose_BOM-2026.08.00-4285F4.svg?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Target SDK](https://img.shields.io/badge/Target_SDK-37_(Android_16)-orange.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

> **Google I/O Extended New Cairo — Reference Implementation**  
> **Speaker / Author:** [Ali Mansour](https://github.com/AliMansour)

**SmartWallet** is a production-grade Android reference application demonstrating how to transform an Android app into an **On-Device AI Tool Provider** using [`androidx.appfunctions`](https://developer.android.com/jetpack/androidx/releases/appfunctions), **KSP Schema Extraction**, Jetpack Compose, Room Database, and **Clean Architecture**.

---

## 📑 Table of Contents

- [Overview & Key Highlights](#-overview--key-highlights)
- [Repository Structure](#-repository-structure)
- [System Architecture (Dual-Channel Ingress)](#-system-architecture-dual-channel-ingress)
- [How AppFunctions Work in SmartWallet](#-how-appfunctions-work-in-smartwallet)
  - [1. Data Models & KSP Annotations](#1-data-models--ksp-annotations)
  - [2. Service Entry Point](#2-service-entry-point)
  - [3. Manifest & Permissions Registration](#3-manifest--permissions-registration)
- [Domain Safety & Idempotency](#-domain-safety--idempotency)
- [Getting Started & Prerequisites](#-getting-started--prerequisites)
- [Testing Guide](#-testing-guide)
  - [1. Testing via ADB Command Line](#1-testing-via-adb-command-line)
  - [2. Testing with the AppFunctions Testing Agent](#2-testing-with-the-appfunctions-testing-agent)
  - [3. Running Unit Tests](#3-running-unit-tests)
- [Tech Stack](#-tech-stack)
- [License](#-license)

---

## 🌟 Overview & Key Highlights

Modern generative AI agents (such as Google Gemini) require safe, structured interfaces to inspect state and take actions within native apps. The `androidx.appfunctions` framework standardizes how Android apps declare, secure, and expose callable tools to on-device orchestrators and system assistants.

SmartWallet demonstrates:
- **Dual-Channel Ingress**: Both human UI interactions (taps in Jetpack Compose) and headless AI invocations (`@AppFunction`) delegate to the exact same pure Kotlin **Domain Use Cases**.
- **Build-Time Schema Generation**: KSP automatically extracts parameter schemas, data types, and documentation from KDoc comments (`isDescribedByKDoc = true`), eliminating manually maintained JSON/OpenAPI specs.
- **Reactive UI Synchronization**: When an AI Agent transfers funds headlessly in the background, Room database changes stream down Kotlin `Flow` / `StateFlow` collectors, instantly updating the open Compose UI in real time.
- **Idempotency Protection**: Deterministic UUID idempotency keys guard against double-spending caused by agent retries or network replays.
- **Zero-Trust Validation**: Robust domain boundary validation for balance verification, positive transfer amounts, and valid recipients.
- **End-to-End Testability**: Testable locally on JVM via JUnit/Coroutines Test, directly via `adb shell cmd appfunctions`, or with the included Google **AppFunctions Testing Agent**.

---

## 📂 Repository Structure

The repository is organized into two primary subprojects:

```
SmartWallet-AppFunctions/
├── SmartWallet/                 # Primary Android Application (AppFunction Provider)
│   ├── app/
│   │   ├── src/main/java/dev/alimansour/smartwallet/
│   │   │   ├── data/           # Room DB, DAOs, Entities, WalletRepositoryImpl
│   │   │   ├── domain/         # UseCases, Models (TransferCommand, TransactionReceipt)
│   │   │   ├── functions/      # AppFunction Service & Serializable Models
│   │   │   └── ui/             # Jetpack Compose UI (WalletScreen, ViewModel, Theme)
│   │   └── src/test/           # Unit tests (UseCases, Idempotency, Validation)
│   └── scripts/
│       └── test_appfunctions_adb.sh  # Automated ADB execution script
│
└── agent/                       # AppFunctions Testing Agent (Caller / Debugger App)
    ├── app/                    # UI for browsing functions, manual invocation & Gemini LLM agent
    ├── run_privileged.sh       # Script to install & run agent with elevated system privileges
    └── bundle.sh               # Distributable test suite bundler
```

---

## 🏗 System Architecture (Dual-Channel Ingress)

SmartWallet implements **Clean Architecture** where all business rules reside in the pure Kotlin domain layer. The UI layer and the AppFunctions service act as two distinct ingress channels into the same domain use cases:

```mermaid
graph TD
    subgraph Ingress["Ingress Channels"]
        UI["📱 Human User (Jetpack Compose UI)"]
        AGENT["🤖 AI Agent (Gemini / Assistant Caller)"]
    end

    subgraph AppFunctionsLayer["AppFunctions Ingress Layer"]
        AF_SVC["WalletAppFunctionService<br/>(@AppFunctionServiceEntryPoint)"]
        AF_MODELS["TransferFundsInput / Result<br/>(@AppFunctionSerializable)"]
        AF_SVC --- AF_MODELS
    end

    subgraph UILayer["Presentation Layer"]
        VM["WalletViewModel (StateFlow)"]
        SCREEN["WalletScreen (Material 3 Dark Theme)"]
        VM --- SCREEN
    end

    subgraph DomainLayer["Pure Kotlin Domain Layer"]
        UC_BAL["GetBalanceUseCase"]
        UC_OBS["ObserveBalanceUseCase"]
        UC_TX["TransferFundsUseCase<br/>(Validation & Idempotency)"]
        REPO_IF["WalletRepository (Interface)"]
    end

    subgraph DataLayer["Data Layer (Single Source of Truth)"]
        REPO_IMPL["WalletRepositoryImpl"]
        ROOM_DB["WalletDatabase (Room)"]
        ROOM_FLOW["Reactive Flow Stream"]
        ROOM_DB --> ROOM_FLOW
    end

    UI --> VM
    VM --> UC_TX
    VM --> UC_OBS
    
    AGENT -->|"IPC (BIND_APP_FUNCTION_SERVICE)"| AF_SVC
    AF_SVC --> UC_BAL
    AF_SVC --> UC_TX

    UC_BAL --> REPO_IF
    UC_OBS --> REPO_IF
    UC_TX --> REPO_IF

    REPO_IF --> REPO_IMPL
    REPO_IMPL --> ROOM_DB
    ROOM_FLOW -.->|"Real-Time UI Update"| VM
```

---

## ⚙️ How AppFunctions Work in SmartWallet

### 1. Data Models & KSP Annotations

All parameters and return values exposed to AppFunctions are annotated with `@AppFunctionSerializable`. KDoc comments are automatically converted to parameter descriptions that AI models read:

```kotlin
/**
 * Input parameters for transferring money from user wallet.
 */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class TransferFundsInput(
    /** The recipient contact name or account handle. */
    val recipient: String,
    /** The monetary amount in USD to transfer. */
    val amount: Double,
    /** Optional transfer note or description. */
    val note: String? = null,
    /** Unique client UUID key for idempotency deduplication. */
    val idempotencyKey: String
)
```

### 2. Service Entry Point

The service defines callable methods with `@AppFunction`. KSP generates the concrete implementation `WalletAppFunctionService` at compile time:

```kotlin
@AppFunctionServiceEntryPoint(
    serviceName = "WalletAppFunctionService",
    appFunctionXmlFileName = "wallet_app_function_service",
)
abstract class AbstractWalletAppFunctionService : AppFunctionService() {

    private val repository by lazy {
        val db = WalletDatabase.getInstance(applicationContext)
        WalletRepositoryImpl(db.walletDao(), db.transactionDao())
    }
    private val getBalanceUseCase by lazy { GetBalanceUseCase(repository) }
    private val transferFundsUseCase by lazy { TransferFundsUseCase(repository) }

    /**
     * Retrieves the current available wallet balance.
     *
     * @return Current available balance in USD.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun getWalletBalance(): WalletBalanceResult {
        val balance = getBalanceUseCase()
        return WalletBalanceResult(availableBalance = balance)
    }

    /**
     * Transfers money from the user's primary wallet to a recipient.
     *
     * @param params Recipient, amount, and idempotency key.
     * @return Execution receipt with transaction status.
     */
    @AppFunction(isDescribedByKDoc = true)
    suspend fun transferFunds(params: TransferFundsInput): TransferFundsResult {
        val command = TransferCommand(
            recipient = params.recipient,
            amount = params.amount,
            note = params.note,
            idempotencyKey = params.idempotencyKey
        )

        return when (val result = transferFundsUseCase(command, source = "AGENT_CALLER")) {
            is DomainResult.Success -> TransferFundsResult(
                status = "CONFIRMED",
                transactionId = result.value.transactionId,
                remainingBalance = result.value.remainingBalance,
                message = "Successfully transferred to ${params.recipient}."
            )
            is DomainResult.Error -> TransferFundsResult(
                status = "FAILED",
                message = result.message
            )
        }
    }
}
```

### 3. Manifest & Permissions Registration

The generated service is registered in `AndroidManifest.xml` protected by the system-level `android.permission.BIND_APP_FUNCTION_SERVICE` permission:

```xml
<service
    android:name=".functions.service.WalletAppFunctionService"
    android:permission="android.permission.BIND_APP_FUNCTION_SERVICE"
    android:exported="true">
    <property
        android:name="android.app.appfunctions.v2"
        android:value="wallet_app_function_service.xml" />
    <intent-filter>
        <action android:name="android.app.appfunctions.AppFunctionService" />
        <action android:name="androidx.appfunctions.action.EXECUTE_APP_FUNCTION" />
    </intent-filter>
</service>

<property
    android:name="android.app.appfunctions.app_metadata"
    android:resource="@xml/app_metadata" />
```

---

## 🛡 Domain Safety & Idempotency

Autonomous AI agents may encounter transient failures, re-tries, or re-generation loops. SmartWallet guarantees transaction safety using:

1. **Idempotency Keys**: Each transfer command requires a client-provided UUID key. If a duplicate key is submitted, `TransferFundsUseCase` returns the existing transaction receipt without double-debiting:
   ```kotlin
   val existing = walletRepository.findTransactionByIdempotencyKey(command.idempotencyKey)
   if (existing != null) {
       return DomainResult.Success(existing)
   }
   ```
2. **Defensive Validation**: Verifies that transfer amounts are strictly positive ($> 0.0$), recipients are non-empty, and available balance covers the transaction amount before writing to the database.

---

## 🚀 Getting Started & Prerequisites

### Prerequisites
- **Android Studio**: Ladybug / Meerkat (or newer)
- **JDK**: Java 17+
- **Android Device / Emulator**: Running Android 15+ (API 35/36/37) with Developer Options enabled
- **ADB**: Configured in your system `PATH`

### Building SmartWallet

```bash
cd SmartWallet
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 🧪 Testing Guide

### 1. Testing via ADB Command Line

You can test AppFunctions directly on an Android 15+ device/emulator using the `cmd appfunctions` shell utility:

#### Step 1: List Registered Capabilities
```bash
adb shell cmd appfunctions list-functions --package dev.alimansour.smartwallet
```

#### Step 2: Query Available Balance
```bash
adb shell cmd appfunctions execute-function \
  --package dev.alimansour.smartwallet \
  --function-id dev.alimansour.smartwallet.functions.service.WalletAppFunctionService#getWalletBalance \
  --params '{}'
```

#### Step 3: Execute Money Transfer
```bash
adb shell cmd appfunctions execute-function \
  --package dev.alimansour.smartwallet \
  --function-id dev.alimansour.smartwallet.functions.service.WalletAppFunctionService#transferFunds \
  --params '{"recipient":"Omar","amount":30.0,"idempotencyKey":"tx_manual_001"}'
```

#### Automated Script:
Run the included test script to execute the complete sequence:
```bash
cd SmartWallet
./scripts/test_appfunctions_adb.sh
```

---

### 2. Testing with the AppFunctions Testing Agent

The repository includes Google's **AppFunctions Testing Agent** under the `agent/` folder. It provides a visual UI to inspect functions, test deterministic inputs, and connect a Gemini LLM agent.

#### Quick Launch with Elevated Privileges:
```bash
cd agent
./run_privileged.sh --build
```

#### Running with Gemini LLM Integration:
```bash
cd agent
./run_privileged.sh --build --flavor retail --api-key YOUR_GEMINI_API_KEY
```

1. Open the **AppFunctions Testing Agent** on your device.
2. Select **`dev.alimansour.smartwallet`** from the installed apps list.
3. Inspect and execute `getWalletBalance` and `transferFunds` interactively!

---

### 3. Running Unit Tests

SmartWallet contains comprehensive JVM unit tests verifying use case business logic, error handling, and idempotency guarantees without needing an emulator:

```bash
cd SmartWallet
./gradlew testDebugUnitTest
```

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| **Kotlin** | `2.4.10` | Primary language |
| **Android Gradle Plugin (AGP)** | `9.3.1` | Build tooling |
| **KSP (Kotlin Symbol Processing)** | `2.3.11` | Build-time AppFunction schema generation & Room compilation |
| **AndroidX AppFunctions** | `1.0.0-alpha10` | AppFunction annotations, runtime & compiler |
| **Jetpack Compose BOM** | `2026.08.00` | Declarative UI framework |
| **Jetpack Room** | `2.8.4` | SQLite database & reactive data streams |
| **Kotlinx Coroutines** | `1.11.0` | Asynchronous programming & Flow streams |
| **Material 3** | Latest | Modern dark-themed design system |
| **JUnit 4 / Coroutines Test** | `4.13.2` / `1.11.0` | Unit testing & coroutines verification |

---

## 📄 License

```
Copyright 2026 Ali Mansour

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
