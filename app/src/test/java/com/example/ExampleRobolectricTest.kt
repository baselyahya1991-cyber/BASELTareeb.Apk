package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app and developer strings from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("BASEL Arabic", context.getString(R.string.app_name))
        assertEquals("باسل الشرعاوي", context.getString(R.string.developer_name_ar))
        assertEquals("BASEL AL-SHARAWI", context.getString(R.string.developer_name_en))
        assertEquals("BASEL", context.getString(R.string.brand_name))
    }
}
