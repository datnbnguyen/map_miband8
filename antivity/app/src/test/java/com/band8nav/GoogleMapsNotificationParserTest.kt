package com.band8nav

import com.band8nav.model.ManeuverType
import com.band8nav.parser.GoogleMapsNotificationParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GoogleMapsNotificationParserTest {

    @Test
    fun parsesVietnameseTurnNotification() {
        val state = GoogleMapsNotificationParser.parse(
            title = "200 m · Rẽ phải",
            text = "vào Phố Huế",
            subText = "12 phút · 4,2 km"
        )

        assertNotNull(state)
        assertEquals(ManeuverType.TURN_RIGHT, state!!.maneuver)
        assertEquals(200, state.distanceMeters)
        assertEquals("200 m", state.distanceText)
        assertEquals("Phố Huế", state.streetName)
        assertEquals("12 phút · 4,2 km", state.etaText)
    }

    @Test
    fun parsesVietnameseCommaKilometers() {
        val state = GoogleMapsNotificationParser.parse(
            title = "Đi thẳng 1,5 km",
            text = "theo Đường Láng"
        )

        assertNotNull(state)
        assertEquals(ManeuverType.STRAIGHT, state!!.maneuver)
        assertEquals(1500, state.distanceMeters)
        assertEquals("1.5 km", state.distanceText)
        assertEquals("Đường Láng", state.streetName)
    }

    @Test
    fun parsesEnglishLiveUpdateFormatWithFeetAndMiles() {
        val feetState = GoogleMapsNotificationParser.parse(
            title = "Turn left onto Main St",
            text = "500 ft",
            subText = "8 min (2.1 mi)"
        )
        assertNotNull(feetState)
        assertEquals(ManeuverType.TURN_LEFT, feetState!!.maneuver)
        assertEquals(152, feetState.distanceMeters)
        assertEquals("Main St", feetState.streetName)

        val milesState = GoogleMapsNotificationParser.parse(
            title = "0.5 mi · Slight right",
            text = "toward Airport Rd"
        )
        assertNotNull(milesState)
        assertEquals(ManeuverType.SLIGHT_RIGHT, milesState!!.maneuver)
        assertEquals(805, milesState.distanceMeters)
        assertEquals("Airport Rd", milesState.streetName)
    }

    @Test
    fun parsesRoundaboutUturnAndArrival() {
        val roundabout = GoogleMapsNotificationParser.parse(
            title = "100 m · Vào vòng xuyến",
            text = "ra lối thứ 2 vào Nguyễn Trãi"
        )
        assertEquals(ManeuverType.ROUNDABOUT, roundabout!!.maneuver)

        val uturn = GoogleMapsNotificationParser.parse(
            title = "50 m · Quay đầu",
            text = "tại Trần Duy Hưng"
        )
        assertEquals(ManeuverType.UTURN, uturn!!.maneuver)

        val arrive = GoogleMapsNotificationParser.parse(
            title = "Đã đến đích đến",
            text = "Hồ Hoàn Kiếm"
        )
        assertEquals(ManeuverType.ARRIVE, arrive!!.maneuver)
    }

    @Test
    fun rejectsNonNavigationNotifications() {
        val state = GoogleMapsNotificationParser.parse(
            title = "Đang tải bản đồ ngoại tuyến",
            text = "Hà Nội · 45%"
        )
        assertNull(state)
    }
}
