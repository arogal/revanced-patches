#!/bin/bash
# Generate patch bundle JSON for ReVanced Manager

VERSION="${1:-1.0.0}"
GITHUB_USER="arogal"
REPO_NAME="revanced-patches"

# Find the .rvp file
RVP_FILE=$(find patches/build/libs -name "*.rvp" 2>/dev/null | head -1)

if [ -z "$RVP_FILE" ]; then
    echo "Warning: No .rvp file found, using placeholder URL"
    PATCHES_URL="https://github.com/${GITHUB_USER}/${REPO_NAME}/releases/download/v${VERSION}/patches-${VERSION}.rvp"
else
    PATCHES_URL="https://github.com/${GITHUB_USER}/${REPO_NAME}/releases/download/v${VERSION}/$(basename $RVP_FILE)"
fi

# Generate the JSON file for ReVanced Manager
cat > scripts/patch-bundle.json << ENDJSON
{
  "patches": {
    "version": "${VERSION}",
    "url": "${PATCHES_URL}"
  }
}
ENDJSON

echo "Generated patch-bundle.json:"
cat scripts/patch-bundle.json

# Also generate a more detailed version for API compatibility
cat > scripts/patch-bundle-detailed.json << ENDJSON
{
  "name": "One Hand Operation+ Patches",
  "version": "${VERSION}",
  "description": "Custom patches for One Hand Operation+",
  "source": "https://github.com/${GITHUB_USER}/${REPO_NAME}",
  "patches": {
    "version": "${VERSION}",
    "url": "${PATCHES_URL}"
  },
  "apiVersion": 4
}
ENDJSON

echo ""
echo "Generated patch-bundle-detailed.json:"
cat scripts/patch-bundle-detailed.json
