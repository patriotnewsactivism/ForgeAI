package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.generator.DiffEngine
import com.example.data.generator.AutonomousBlueprints
import com.example.data.model.DiffLineType
import com.example.data.model.TechFramework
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
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("AutoBuilder", appName)
  }

  @Test
  fun `test diff engine additions and deletions`() {
    val original = "line1\nline2\nline3"
    val modified = "line1\nline2_modified\nline3\nline4_added"

    val diffs = DiffEngine.computeDiff(original, modified)
    assertTrue(diffs.isNotEmpty())
    val stats = DiffEngine.getStats(diffs)
    assertTrue(stats.additions > 0)
  }

  @Test
  fun `test blueprint generation for frameworks`() {
    val nextJsBlueprint = AutonomousBlueprints.getBlueprintFor(TechFramework.NEXTJS, "Build SaaS platform")
    assertTrue(nextJsBlueprint.files.isNotEmpty())
    assertEquals(TechFramework.NEXTJS, nextJsBlueprint.framework)
  }
}
