package com.example

import com.example.data.BusData
import com.example.data.CalendarDate
import com.example.i18n.AppLanguage
import com.example.i18n.formatBusTime
import com.example.i18n.formatFare
import com.example.i18n.localizeDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun banglaDigitLocalization_convertsNumbersAndFares() {
        assertEquals("০১৭০০০০০০০১", localizeDigits("01700000001", AppLanguage.BN))
        assertEquals("৳৭৫০", formatFare(750, AppLanguage.BN))
        assertEquals("৳1,500", formatFare(1500, AppLanguage.EN))
        assertEquals("সকাল ০৭:০০", formatBusTime("07:00 AM", AppLanguage.BN))
    }

    @Test
    fun busData_coversAllRequiredRoutesAndSeatBounds() {
        val pairs = BusData.BUSES.map { it.fromId to it.toId }.toSet()
        assertTrue(pairs.contains("dhaka" to "tarakandi"))
        assertTrue(pairs.contains("tarakandi" to "dhaka"))
        assertTrue(pairs.contains("dhaka" to "jamalpur"))
        assertTrue(pairs.contains("jamalpur" to "dhaka"))
        assertTrue(pairs.contains("dhaka" to "sarishabari"))
        assertTrue(pairs.contains("sarishabari" to "dhaka"))

        BusData.BUSES.forEach { bus ->
            assertEquals(40, bus.totalSeats)
            assertEquals(40 - bus.bookedSeats.size, bus.availableSeatsCount)
            assertTrue(bus.availableSeatsCount > 0)
        }
    }

    @Test
    fun calendarDate_todayIsBeforeTomorrow() {
        val today = CalendarDate.today()
        val tomorrow = CalendarDate.tomorrow()
        assertTrue(today < tomorrow)
        assertEquals(tomorrow, CalendarDate.parseIso(tomorrow.toIsoString()))
    }
}
