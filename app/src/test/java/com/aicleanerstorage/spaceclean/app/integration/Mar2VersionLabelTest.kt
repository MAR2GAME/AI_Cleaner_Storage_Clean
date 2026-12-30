package com.aicleanerstorage.spaceclean.app.integration

import com.mar2sdk.core.common.PolicySourceSnapshot
import com.mar2sdk.core.common.status.UserType
import org.junit.Assert.assertEquals
import org.junit.Test

class Mar2VersionLabelTest {
    @Test
    fun `server policy takes precedence over local policy`() {
        val label =
            Mar2VersionLabel.format(
                versionName = "1.0.18",
                snapshot =
                    PolicySourceSnapshot(
                        localAdPolicyUserType = UserType.COMMON,
                        serverAdPolicyUserType = UserType.RISK,
                    ),
            )

        assertEquals("1.0.18_S_R", label)
    }

    @Test
    fun `firebase policy shows firebase source`() {
        val label =
            Mar2VersionLabel.format(
                versionName = "1.0.18",
                snapshot =
                    PolicySourceSnapshot(
                        localAdPolicyUserType = UserType.COMMON,
                    ),
            )

        assertEquals("1.0.18_F_C", label)
    }

    @Test
    fun `raw policy omits suffix when no remote policy applied`() {
        val label =
            Mar2VersionLabel.format(
                versionName = "1.0.18",
                snapshot = PolicySourceSnapshot(),
            )

        assertEquals("1.0.18", label)
    }

    @Test
    fun `non ad policy user types do not affect ad policy label`() {
        val label =
            Mar2VersionLabel.format(
                versionName = "1.0.18",
                snapshot =
                    PolicySourceSnapshot(
                        localUserType = UserType.NATURE,
                        serverUserType = UserType.HIGH_VALUE,
                    ),
            )

        assertEquals("1.0.18", label)
    }
}
