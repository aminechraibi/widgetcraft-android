package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupCodec
import com.example.data.backup.WidgetCraftBackup
import com.example.data.preferences.AppSettings
import com.example.data.preferences.AppThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches WidgetCraft`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("WidgetCraft", appName)
    }

    @Test
    fun `default settings use Light theme`() {
        val defaults = AppSettings()
        assertEquals(AppThemeMode.LIGHT, defaults.themeMode)
        assertEquals(30, defaults.defaultRefreshMinutes)
    }

    @Test
    fun `backup codec validates schema version and round-trips`() {
        val codec = BackupCodec()
        val encoded = codec.encode(WidgetCraftBackup(schemaVersion = 1))
        val decoded = codec.decode(encoded)
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().schemaVersion)

        val badSchema = codec.decode("""{"schemaVersion":99}""")
        assertTrue(badSchema.isFailure)
    }
}
