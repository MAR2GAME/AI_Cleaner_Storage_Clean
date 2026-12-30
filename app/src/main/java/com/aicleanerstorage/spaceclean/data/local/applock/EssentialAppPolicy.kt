package com.aicleanerstorage.spaceclean.data.local.applock

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.telecom.TelecomManager
import com.aicleanerstorage.spaceclean.domain.model.applock.AppLockRestriction

/** 识别不能被应用锁保护的系统基础应用。 */
internal class EssentialAppPolicy(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val packageManager = context.packageManager
    private val settingsPackage by lazy { resolvePackage(Intent(Settings.ACTION_SETTINGS)) }
    private val dialerPackage by lazy { resolveDialerPackage() }
    private val restrictedPackages by lazy {
        buildSet {
            settingsPackage?.let(::add)
            dialerPackage?.let(::add)
            addAll(KNOWN_SETTINGS_PACKAGES)
            addAll(KNOWN_PHONE_PACKAGES)
        }
    }

    fun restrictionFor(packageName: String): AppLockRestriction =
        when {
            packageName in KNOWN_SETTINGS_PACKAGES ||
                packageName == settingsPackage -> AppLockRestriction.Settings
            packageName in KNOWN_PHONE_PACKAGES || packageName == dialerPackage -> AppLockRestriction.Phone
            else -> AppLockRestriction.None
        }

    fun isRestricted(packageName: String): Boolean = packageName in restrictedPackages

    private fun resolvePackage(intent: Intent): String? =
        runCatching {
            packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
        }.getOrNull()

    private fun resolveDialerPackage(): String? =
        runCatching {
            appContext.getSystemService(TelecomManager::class.java)?.defaultDialerPackage
                ?: resolvePackage(Intent(Intent.ACTION_DIAL))
        }.getOrNull()

    private companion object {
        val KNOWN_SETTINGS_PACKAGES =
            setOf(
                "com.android.settings",
                "com.samsung.android.settings",
            )
        val KNOWN_PHONE_PACKAGES =
            setOf(
                "com.android.dialer",
                "com.google.android.dialer",
                "com.android.phone",
                "com.samsung.android.dialer",
            )
    }
}
