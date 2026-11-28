package com.mkulikov.taskb.ui.layout

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DeviceTypeTest {
    @Test
    fun eachDeviceSelectsItsOwnLayoutWhenAvailable() {
        for (device in DeviceType.entries) {
            val layout = device.selectLayout(
                desktop = DeviceType.Desktop,
                tablet = DeviceType.Tablet,
                phone = DeviceType.Phone,
            )
            assertEquals(expected = device, actual = layout)
        }
    }

    @Test
    fun missingMobileLayoutIsUnavailableEvenWhenTheOtherMobileLayoutExists() {
        assertNull(actual = DeviceType.Tablet.selectLayout(desktop = "desktop", phone = "phone"))
        assertNull(actual = DeviceType.Phone.selectLayout(desktop = "desktop", tablet = "tablet"))
    }

    @Test
    fun desktopOnlyLayoutIsAvailableOnlyOnDesktop() {
        assertEquals(expected = "desktop", actual = DeviceType.Desktop.selectLayout(desktop = "desktop"))
        assertNull(actual = DeviceType.Tablet.selectLayout(desktop = "desktop"))
        assertNull(actual = DeviceType.Phone.selectLayout(desktop = "desktop"))
    }
}
