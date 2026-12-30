package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.GuidedExperiencesCatalog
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
  fun `app name matches Humanapp`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Humanapp", appName)
  }

  @Test
  fun `guided experiences catalog contains full 23 canonical tracks plus reconciliation`() {
    val tracks = GuidedExperiencesCatalog.getAllGuidedTracks()
    assertEquals(24, tracks.size)
    assertEquals(9, tracks.count { it.album == "Juegos de Imágenes" })
    assertEquals(15, tracks.count { it.album == "Narraciones" })
    assertTrue(tracks.all { !it.lyrics.isNullOrBlank() })
  }
}
