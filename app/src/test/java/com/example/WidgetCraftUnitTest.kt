package com.example

import com.example.data.serialization.WidgetJsonCodec
import com.example.data.templates.TemplateCatalog
import com.example.data.weather.WeatherService
import com.example.domain.model.CachedWeather
import com.example.domain.model.WidgetBlock
import com.example.domain.model.WidgetBlockType
import com.example.domain.model.WidgetStyleConfig
import com.example.domain.model.parseColorSafe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetCraftUnitTest {

    @Test
    fun widgetJsonCodec_roundTripsStyleAndBlocks() {
        val codec = WidgetJsonCodec()
        val originalStyle = WidgetStyleConfig(
            backgroundColorHex = "#EFF6FF",
            cornerRadiusDp = 26,
            opacity = 0.85f,
            paddingDp = 16
        )
        val encodedStyle = codec.encodeStyle(originalStyle)
        val decodedStyle = codec.decodeStyle(encodedStyle)
        assertEquals(originalStyle, decodedStyle)

        val blocks = listOf(
            WidgetBlock(id = "b1", type = WidgetBlockType.CLOCK, title = "Now"),
            WidgetBlock(id = "b2", type = WidgetBlockType.PROGRESS, title = "Goal", progressPercent = 75)
        )
        val decodedBlocks = codec.decodeBlocks(codec.encodeBlocks(blocks))
        assertEquals(blocks.size, decodedBlocks.size)
        assertEquals(75, decodedBlocks[1].progressPercent)
    }

    @Test
    fun templateCatalog_hasUniqueIdsAndValidBlocks() {
        val ids = TemplateCatalog.templates.map { it.id }.toSet()
        assertEquals(TemplateCatalog.templates.size, ids.size)
        assertTrue(TemplateCatalog.templates.all { it.blocks.isNotEmpty() && it.isTemplate })
    }

    @Test
    fun weatherCache_respectsStalenessAndFahrenheitConversion() {
        val now = System.currentTimeMillis()
        val fresh = CachedWeather(
            cityName = "Berlin",
            latitude = 52.52,
            longitude = 13.405,
            temperatureC = 20.0,
            apparentTempC = 19.0,
            humidityPercent = 50,
            windKmh = 10.0,
            conditionLabel = "Clear",
            weatherCode = 0,
            highC = 23.0,
            lowC = 15.0,
            fetchedAtMillis = now,
            isUsingFahrenheit = true
        )
        assertFalse(fresh.isStale(ttlMinutes = 30))
        assertEquals("68°F", fresh.displayTemp())
        assertEquals("Clear", WeatherService.mapWmoCodeToLabel(0))

        val stale = fresh.copy(fetchedAtMillis = now - 45 * 60_000L)
        assertTrue(stale.isStale(ttlMinutes = 30))
    }

    @Test
    fun parseColorSafe_handlesInvalidHexGracefully() {
        val fallback = parseColorSafe("#2563EB")
        assertEquals(fallback, parseColorSafe("not-a-color", fallback))
    }
}
