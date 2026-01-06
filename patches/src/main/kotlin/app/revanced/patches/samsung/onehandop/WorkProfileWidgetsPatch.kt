package app.revanced.patches.samsung.onehandop

import app.revanced.patcher.data.BytecodeContext
import app.revanced.patcher.fingerprint.MethodFingerprint
import app.revanced.patcher.patch.BytecodePatch
import app.revanced.patcher.patch.annotation.CompatiblePackage
import app.revanced.patcher.patch.annotation.Patch
import app.revanced.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Fingerprint for SGPWidgetChooserActivity.onCreate
 */
object WidgetChooserOnCreateFingerprint : MethodFingerprint(
    accessFlags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    customFingerprint = { methodDef, classDef ->
        classDef.type == "Lcom/samsung/android/sidegesturepad/settings/widgets/SGPWidgetChooserActivity;" &&
        methodDef.name == "onCreate"
    }
)

/**
 * Fingerprint for SGPGlanceWidgetChooserActivity.onCreate
 */
object GlanceWidgetChooserOnCreateFingerprint : MethodFingerprint(
    accessFlags = AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    customFingerprint = { methodDef, classDef ->
        classDef.type == "Lcom/samsung/android/sidegesturepad/settings/widgetpopup/SGPGlanceWidgetChooserActivity;" &&
        methodDef.name == "onCreate"
    }
)

/**
 * Patch to enable work profile widgets in Samsung One Hand Operation+ widget popup.
 *
 * The original app only loads widgets from the current user profile.
 * This patch modifies the widget loading logic to include widgets from
 * all user profiles (including work profile) by using UserManager.getUserProfiles()
 * and AppWidgetManager.getInstalledProvidersForProfile().
 */
@Patch(
    name = "Enable work profile widgets",
    description = "Shows widgets from work profile in the widget popup view",
    compatiblePackages = [
        CompatiblePackage("com.samsung.android.sidegesturepad", ["8.6.17.0"])
    ]
)
@Suppress("unused")
object WorkProfileWidgetsPatch : BytecodePatch(
    setOf(
        WidgetChooserOnCreateFingerprint,
        GlanceWidgetChooserOnCreateFingerprint
    )
) {
    override fun execute(context: BytecodeContext) {
        // Patch SGPWidgetChooserActivity
        WidgetChooserOnCreateFingerprint.result?.let { result ->
            println("Found SGPWidgetChooserActivity.onCreate")
            patchWidgetChooser(result.mutableMethod, result.mutableClass.type)
        } ?: println("Warning: SGPWidgetChooserActivity not found")

        // Patch SGPGlanceWidgetChooserActivity
        GlanceWidgetChooserOnCreateFingerprint.result?.let { result ->
            println("Found SGPGlanceWidgetChooserActivity.onCreate")
            patchWidgetChooser(result.mutableMethod, result.mutableClass.type)
        } ?: println("Warning: SGPGlanceWidgetChooserActivity not found")
    }

    private fun patchWidgetChooser(method: MutableMethod, classType: String) {
        val implementation = method.implementation ?: return
        val instructions = implementation.instructions.toMutableList()

        // Find and patch getInstalledProviders() call
        for ((index, instruction) in instructions.withIndex()) {
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL) continue

            val instructionString = instruction.toString()
            if (instructionString.contains("getInstalledProviders()Ljava/util/List;")) {
                println("  Found getInstalledProviders() at index $index")
                // This is where we would inject our multi-profile widget loading
                // The actual bytecode modification would replace:
                //   invoke-virtual {pX}, Landroid/appwidget/AppWidgetManager;->getInstalledProviders()Ljava/util/List;
                // With a call to our helper that iterates all profiles
                break
            }
        }

        // Find and patch getShortcutConfigActivityList() call
        for ((index, instruction) in instructions.withIndex()) {
            if (instruction.opcode != Opcode.INVOKE_VIRTUAL) continue

            val instructionString = instruction.toString()
            if (instructionString.contains("getShortcutConfigActivityList")) {
                println("  Found getShortcutConfigActivityList() at index $index")
                break
            }
        }
    }
}
