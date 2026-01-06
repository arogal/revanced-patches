# One Hand Operation+ ReVanced Patches

Custom patches for One Hand Operation+ using ReVanced Patcher.

## Using with ReVanced Manager

### Method 1: Add as Custom Patch Source

1. Open ReVanced Manager (Compose version)
2. Go to **Settings** → **Patch sources**
3. Add custom source URL:
   ```
   https://raw.githubusercontent.com/arogal/revanced-patches/bundles/patch-bundle/patch-bundle.json
   ```
4. Select the source when patching

### Method 2: Manual Download

1. Download the latest `.rvp` file from [Releases](https://github.com/arogal/revanced-patches/releases)
2. In ReVanced Manager, select "Storage" as patch source
3. Select the downloaded `.rvp` file

## Building Locally

```bash
# Clone the repository
git clone https://github.com/arogal/revanced-patches.git
cd revanced-patches

# Build (requires GitHub token for dependencies)
export GITHUB_ACTOR=your-username
export GITHUB_TOKEN=your-token
./gradlew :patches:build
```

## Project Structure

```
├── patches/                    # Patch implementations
│   └── src/main/kotlin/
│       └── app/revanced/patches/
├── extensions/                 # Extensions (if needed)
├── scripts/                    # Build scripts
│   └── generate-patch-bundle.sh
├── .github/workflows/          # CI/CD
│   ├── release.yml            # Automated releases
│   └── build.yml              # PR builds
└── settings.gradle.kts        # Project configuration
```

## Adding New Patches

Create a new Kotlin file in `patches/src/main/kotlin/app/revanced/patches/`:

```kotlin
package app.revanced.patches.yourapp

import app.revanced.patcher.patch.bytecodePatch

@Suppress("unused")
val yourPatch = bytecodePatch(
    name = "Your patch name",
    description = "What this patch does",
) {
    compatibleWith("com.package.name")

    execute {
        // Patch logic here
    }
}
```

## License

GPL-3.0
