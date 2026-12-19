package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.ArrangementMode
import com.example.model.IraqiDocumentCatalog
import com.example.model.PageSizeSpec
import com.example.model.SheetEntry
import com.example.util.SheetLayoutEngine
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
        assertEquals("مرتب المستمسكات", appName)
    }

    @Test
    fun `layout engine places Iraqi National ID front and back at exact 85x55mm on A4`() {
        val nationalIdSpec = IraqiDocumentCatalog.builtInSpecs.first { it.id == "national_id" }
        assertEquals(85f, nationalIdSpec.widthMm, 0.01f)
        assertEquals(55f, nationalIdSpec.heightMm, 0.01f)

        val entry = SheetEntry(
            id = 1L,
            spec = nationalIdSpec,
            twoSided = true,
            mode = ArrangementMode.SIDE_BY_SIDE
        )

        val pages = SheetLayoutEngine.computePages(PageSizeSpec.A4, listOf(entry))
        assertEquals(1, pages.size)
        val slots = pages.first()
        assertEquals(2, slots.size)
        // Side 0 (الوجه) and Side 1 (الظهر) must preserve 85x55mm physical dimensions on A4
        assertEquals(85f, slots[0].widthMm, 0.01f)
        assertEquals(55f, slots[0].heightMm, 0.01f)
        assertTrue("Front side should be placed to the right of back side in RTL side-by-side mode", slots[0].xMm > slots[1].xMm)
    }
}
