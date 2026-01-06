package app.revanced.extension.onehandop

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.os.UserHandle
import android.os.UserManager
import android.util.Log

/**
 * Helper class to load widgets and shortcuts from all user profiles,
 * including the work profile (managed profile).
 */
@Suppress("unused")
object WorkProfileWidgetHelper {
    private const val TAG = "WorkProfileWidgetHelper"

    /**
     * Get all installed widget providers from all user profiles.
     * This includes widgets from the personal profile and work profile.
     *
     * @param context Application context
     * @return Combined list of AppWidgetProviderInfo from all profiles
     */
    @JvmStatic
    fun getAllProfileWidgets(context: Context): List<AppWidgetProviderInfo> {
        val result = mutableListOf<AppWidgetProviderInfo>()

        try {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            val appWidgetManager = AppWidgetManager.getInstance(context)

            if (userManager == null) {
                Log.w(TAG, "UserManager not available, falling back to single profile")
                return appWidgetManager.installedProviders
            }

            // Get all user profiles (includes work profile)
            val profiles = userManager.userProfiles

            Log.d(TAG, "Found ${profiles.size} user profiles")

            for (profile in profiles) {
                try {
                    // Use reflection to call getInstalledProvidersForProfile (API 26+)
                    val widgets = getWidgetsForProfile(appWidgetManager, profile)
                    Log.d(TAG, "Profile ${profile}: found ${widgets.size} widgets")
                    result.addAll(widgets)
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting widgets for profile $profile", e)
                }
            }

            // If we got no results, fall back to default
            if (result.isEmpty()) {
                Log.w(TAG, "No widgets from profiles, using default getInstalledProviders()")
                return appWidgetManager.installedProviders
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error in getAllProfileWidgets", e)
            // Fallback to single-profile behavior
            return AppWidgetManager.getInstance(context).installedProviders
        }

        return result
    }

    /**
     * Get widgets for a specific user profile using reflection.
     */
    private fun getWidgetsForProfile(
        appWidgetManager: AppWidgetManager,
        userHandle: UserHandle
    ): List<AppWidgetProviderInfo> {
        return try {
            // Try getInstalledProvidersForProfile(int, UserHandle) - API 26+
            val method = AppWidgetManager::class.java.getMethod(
                "getInstalledProvidersForProfile",
                Int::class.javaPrimitiveType,
                UserHandle::class.java
            )

            // WIDGET_CATEGORY_HOME_SCREEN = 1
            @Suppress("UNCHECKED_CAST")
            method.invoke(appWidgetManager, 1, userHandle) as List<AppWidgetProviderInfo>
        } catch (e: NoSuchMethodException) {
            // Fallback for older APIs - try without category parameter
            try {
                val method = AppWidgetManager::class.java.getMethod(
                    "getInstalledProvidersForProfile",
                    UserHandle::class.java
                )
                @Suppress("UNCHECKED_CAST")
                method.invoke(appWidgetManager, userHandle) as List<AppWidgetProviderInfo>
            } catch (e2: Exception) {
                Log.w(TAG, "getInstalledProvidersForProfile not available", e2)
                emptyList()
            }
        }
    }

    /**
     * Get shortcut config activities from all user profiles.
     *
     * @param context Application context
     * @return Combined list of LauncherActivityInfo from all profiles
     */
    @JvmStatic
    fun getAllProfileShortcuts(context: Context): List<LauncherActivityInfo> {
        val result = mutableListOf<LauncherActivityInfo>()

        try {
            val userManager = context.getSystemService(Context.USER_SERVICE) as? UserManager
            val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps

            if (userManager == null || launcherApps == null) {
                Log.w(TAG, "Services not available for shortcuts")
                return emptyList()
            }

            // Get all user profiles
            val profiles = userManager.userProfiles

            Log.d(TAG, "Getting shortcuts from ${profiles.size} profiles")

            for (profile in profiles) {
                try {
                    val shortcuts = launcherApps.getShortcutConfigActivityList(null, profile)
                    Log.d(TAG, "Profile ${profile}: found ${shortcuts.size} shortcuts")
                    result.addAll(shortcuts)
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting shortcuts for profile $profile", e)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Error in getAllProfileShortcuts", e)
        }

        return result
    }
}
