package com.aicleanerstorage.spaceclean.app.view.networkusage.interaction

import com.aicleanerstorage.spaceclean.base.mvi.UiText
import com.aicleanerstorage.spaceclean.domain.model.network.NetworkUsageAppModel
import com.aicleanerstorage.spaceclean.domain.model.network.NetworkUsageResultModel
import com.aicleanerstorage.spaceclean.domain.model.network.TrafficSource

enum class NetworkUsageTab {
    Cellular,
    Wifi,
}

data class NetworkUsageDisplayItem(
    val appName: String,
    val packageName: String,
    val rxBytes: Long,
    val txBytes: Long,
    val totalBytes: Long,
    val isAggregate: Boolean = false,
) {
    companion object {
        fun fromApp(app: NetworkUsageAppModel): NetworkUsageDisplayItem {
            val source = app.source as? TrafficSource.App ?: return systemTraffic(app.totalBytes)
            return NetworkUsageDisplayItem(
                appName = source.appName,
                packageName = source.packageName,
                rxBytes = app.rxBytes,
                txBytes = app.txBytes,
                totalBytes = app.totalBytes,
            )
        }

        fun systemTraffic(totalBytes: Long): NetworkUsageDisplayItem =
            NetworkUsageDisplayItem(
                appName = "",
                packageName = "",
                rxBytes = totalBytes,
                txBytes = 0L,
                totalBytes = totalBytes,
                isAggregate = true,
            )
    }
}

data class NetworkUsageUiState(
    val selectedTab: NetworkUsageTab = NetworkUsageTab.Wifi,
    val hasAccess: Boolean = false,
    val usage: NetworkUsageResultModel? = null,
    val displayItemsByTab: Map<NetworkUsageTab, List<NetworkUsageDisplayItem>> = emptyMap(),
    val isLoading: Boolean = true,
    val error: UiText? = null,
    val isScanning: Boolean = false,
    val showStopDialog: Boolean = false,
    val permissionRequestPending: Boolean = false,
) {
    val selectedIndex: Int get() = selectedTab.ordinal

    val cellularTotalBytes: Long get() = usage?.usage?.cellularTotalBytes ?: 0L

    val wifiTotalBytes: Long get() = usage?.usage?.wifiTotalBytes ?: 0L

    fun rxBytes(tab: NetworkUsageTab): Long =
        usage?.let {
            when (tab) {
                NetworkUsageTab.Cellular -> it.usage.cellularRxBytes
                NetworkUsageTab.Wifi -> it.usage.wifiRxBytes
            }
        } ?: 0L

    fun txBytes(tab: NetworkUsageTab): Long =
        usage?.let {
            when (tab) {
                NetworkUsageTab.Cellular -> it.usage.cellularTxBytes
                NetworkUsageTab.Wifi -> it.usage.wifiTxBytes
            }
        } ?: 0L

    fun totalBytes(tab: NetworkUsageTab): Long = usage?.totalBytesFor(tab) ?: 0L

    fun apps(tab: NetworkUsageTab): List<NetworkUsageAppModel> = usage?.appsFor(tab).orEmpty()

    fun displayItems(tab: NetworkUsageTab): List<NetworkUsageDisplayItem> = displayItemsByTab[tab].orEmpty()

    val selectedTotalBytes: Long get() = totalBytes(selectedTab)

    val displayItems: List<NetworkUsageDisplayItem>
        get() = displayItems(selectedTab)
}

internal fun NetworkUsageResultModel.appsFor(tab: NetworkUsageTab): List<NetworkUsageAppModel> =
    when {
        tab == NetworkUsageTab.Cellular && usage.cellularApps.isNotEmpty() -> usage.cellularApps
        tab == NetworkUsageTab.Wifi && usage.wifiApps.isNotEmpty() -> usage.wifiApps
        fallbackApps.isNotEmpty() -> fallbackApps
        else -> emptyList()
    }

internal fun NetworkUsageResultModel.totalBytesFor(tab: NetworkUsageTab): Long =
    when (tab) {
        NetworkUsageTab.Cellular -> usage.cellularRxBytes + usage.cellularTxBytes
        NetworkUsageTab.Wifi -> usage.wifiRxBytes + usage.wifiTxBytes
    }

enum class NetworkUsageExitReason {
    Return,
    PermissionRejected,
}

sealed interface NetworkUsageEvent {
    data class Exit(
        val reason: NetworkUsageExitReason,
    ) : NetworkUsageEvent
}

sealed interface NetworkUsageAction {
    data object Resumed : NetworkUsageAction

    data object PermissionRequestConsumed : NetworkUsageAction

    data object PermissionGranted : NetworkUsageAction

    data object PermissionRejected : NetworkUsageAction

    data object BackClicked : NetworkUsageAction

    data object QuitScanConfirmed : NetworkUsageAction

    data object ResumeScanClicked : NetworkUsageAction

    data class TabSelected(
        val index: Int,
    ) : NetworkUsageAction
}
