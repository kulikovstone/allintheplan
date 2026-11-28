package com.mkulikov.taskb

import com.mkulikov.taskb.ui.layout.DeviceType
import kotlin.test.Test
import kotlin.test.assertEquals

class AndroidDeviceTypeTest {
    @Test
    fun phoneAndTabletUseTheShorterSideOfTheDisplayInEitherOrientation() {
        assertEquals(expected = DeviceType.Phone, actual = androidDeviceType(widthDp = 599.9f, heightDp = 960f))
        assertEquals(expected = DeviceType.Phone, actual = androidDeviceType(widthDp = 960f, heightDp = 599.9f))
        assertEquals(expected = DeviceType.Tablet, actual = androidDeviceType(widthDp = 600f, heightDp = 960f))
        assertEquals(expected = DeviceType.Tablet, actual = androidDeviceType(widthDp = 960f, heightDp = 600f))
    }
}
