package com.aicleanerstorage.spaceclean.app.integration

import com.mar2sdk.core.common.PolicySourceSnapshot
import com.mar2sdk.core.common.RiskUtil
import com.mar2sdk.core.common.status.UserType

/**
 * 设置页版本号展示：在版本名后追加 Mar2 广告策略来源与策略组。
 *
 * 服务端策略显示 `version_S_group`，Firebase 策略显示 `version_F_group`，
 * 内置原始策略只显示版本名。
 */
object Mar2VersionLabel {
    /**
     * 读取当前策略快照并生成版本号文案。
     *
     * @param appVersionName 应用版本名。
     * @return 带策略来源与策略组后缀的版本号，或纯版本名。
     */
    fun current(appVersionName: String): String =
        format(
            versionName = appVersionName,
            snapshot = RiskUtil.getPolicySourceSnapshot(),
        )

    internal fun format(
        versionName: String,
        snapshot: PolicySourceSnapshot,
    ): String =
        when {
            snapshot.serverAdPolicyUserType != UserType.UNKNOW ->
                "${versionName}_S_${snapshot.serverAdPolicyUserType.toDisplayCode()}"
            snapshot.localAdPolicyUserType != UserType.UNKNOW ->
                "${versionName}_F_${snapshot.localAdPolicyUserType.toDisplayCode()}"
            else -> versionName
        }

    private fun UserType.toDisplayCode(): Char = when (this) {
        UserType.RISK -> 'R'
        UserType.COMMON -> 'C'
        UserType.NATURE -> 'N'
        UserType.HIGH_VALUE -> 'H'
        UserType.UNKNOW -> 'U'
    }
}
