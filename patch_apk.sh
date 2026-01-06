#!/bin/bash
set -e

# ============================================
# One Hand Operation+ ReVanced Patcher Script
# ============================================

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
APK_DIR="$PROJECT_DIR/apk"
BUILD_DIR="$PROJECT_DIR/build"
PATCHES_JAR="$SCRIPT_DIR/patches/build/libs/patches-1.0.0.jar"
REVANCED_CLI="$SCRIPT_DIR/revanced-cli-all.jar"
REVANCED_CLI_URL="https://github.com/ReVanced/revanced-cli/releases/latest/download/revanced-cli-all.jar"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "============================================"
echo "One Hand Operation+ Work Profile Widget Patch"
echo "============================================"
echo ""

# Find the APK
APK_FILE=$(find "$APK_DIR" -name "*.apk" -type f 2>/dev/null | head -1)

if [ -z "$APK_FILE" ]; then
    echo -e "${RED}Error: No APK found in $APK_DIR${NC}"
    echo "Please place the One Hand Operation+ APK in the apk/ directory"
    exit 1
fi

echo -e "${GREEN}Found APK:${NC} $(basename "$APK_FILE")"
echo ""

# Step 1: Build patches if needed
echo "[1/4] Checking patches..."
if [ ! -f "$PATCHES_JAR" ]; then
    echo "      Building patches..."
    cd "$SCRIPT_DIR"
    ./gradlew :patches:build --quiet
    if [ ! -f "$PATCHES_JAR" ]; then
        echo -e "${RED}Error: Failed to build patches${NC}"
        exit 1
    fi
    echo -e "      ${GREEN}Patches built successfully${NC}"
else
    echo -e "      ${GREEN}Patches JAR exists${NC}"
fi

# Step 2: Download ReVanced CLI if needed
echo ""
echo "[2/4] Checking ReVanced CLI..."
if [ ! -f "$REVANCED_CLI" ]; then
    echo "      Downloading ReVanced CLI..."
    curl -L -o "$REVANCED_CLI" "$REVANCED_CLI_URL" 2>/dev/null
    if [ ! -f "$REVANCED_CLI" ]; then
        echo -e "${RED}Error: Failed to download ReVanced CLI${NC}"
        exit 1
    fi
    echo -e "      ${GREEN}Downloaded successfully${NC}"
else
    echo -e "      ${GREEN}ReVanced CLI exists${NC}"
fi

# Step 3: Patch the APK
echo ""
echo "[3/4] Patching APK..."
mkdir -p "$BUILD_DIR"

OUTPUT_APK="$BUILD_DIR/one_hand_operation_patched.apk"

cd "$SCRIPT_DIR"
java -jar "$REVANCED_CLI" patch \
    --patch-bundle "$PATCHES_JAR" \
    --out "$OUTPUT_APK" \
    "$APK_FILE"

if [ ! -f "$OUTPUT_APK" ]; then
    echo -e "${RED}Error: Patching failed${NC}"
    exit 1
fi

echo -e "      ${GREEN}Patching complete${NC}"

# Step 4: Check for connected device and offer to install
echo ""
echo "[4/4] Installation..."

if command -v adb &> /dev/null; then
    DEVICE=$(adb devices | grep -v "List" | grep "device" | head -1)
    if [ -n "$DEVICE" ]; then
        echo -e "      ${GREEN}Device detected${NC}"
        echo ""
        read -p "      Install patched APK to device? (y/N) " -n 1 -r
        echo ""
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            echo "      Installing..."
            adb install -r "$OUTPUT_APK"
            echo -e "      ${GREEN}Installation complete!${NC}"
        else
            echo "      Skipped installation"
        fi
    else
        echo -e "      ${YELLOW}No device connected${NC}"
    fi
else
    echo -e "      ${YELLOW}ADB not found${NC}"
fi

echo ""
echo "============================================"
echo -e "${GREEN}Done!${NC}"
echo "============================================"
echo ""
echo "Patched APK: $OUTPUT_APK"
echo ""
echo "To install manually:"
echo "  adb install -r \"$OUTPUT_APK\""
echo ""
echo "Note: You may need to uninstall the original app first"
echo "if signatures don't match:"
echo "  adb uninstall com.samsung.android.sidegesturepad"
