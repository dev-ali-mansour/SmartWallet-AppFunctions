#!/usr/bin/env bash
# ==============================================================================
# ADB Testing Script for SmartWallet AppFunctions
# Demonstrates listing and executing functions locally without cloud prompts
# ==============================================================================

PACKAGE="dev.alimansour.smartwallet"
FUNCTION_CLASS="dev.alimansour.smartwallet.functions.service.WalletAppFunctionService"

echo "=== 1. Listing Registered AppFunctions ==="
adb shell cmd appfunctions list-functions --package "$PACKAGE"
echo ""

echo "=== 2. Querying Wallet Balance ==="
adb shell cmd appfunctions execute-function \
  --package "$PACKAGE" \
  --function-id "$FUNCTION_CLASS#getWalletBalance" \
  --params '{}'
echo ""

echo "=== 3. Executing Transfer Funds (Omar - $30.00) ==="
UUID_KEY="tx_$(date +%s)"
adb shell cmd appfunctions execute-function \
  --package "$PACKAGE" \
  --function-id "$FUNCTION_CLASS#transferFunds" \
  --params "{\"recipient\":\"Omar\",\"amount\":30.0,\"idempotencyKey\":\"$UUID_KEY\"}"
echo ""

echo "=== Done. Observe reactive UI updates in the open Android app! ==="
