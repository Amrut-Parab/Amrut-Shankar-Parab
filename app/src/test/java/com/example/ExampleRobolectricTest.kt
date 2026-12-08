package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.security.SecurityValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    assertEquals("Goa Services", appName)
  }

  @Test
  fun `security validator verifies mobile, urls, and salted passwords`() {
    assertTrue(SecurityValidator.isValidIndianMobile("+91 98220 12345"))
    assertFalse(SecurityValidator.isValidIndianMobile("12345"))
    assertTrue(SecurityValidator.isValidGoaPinCode("403512"))
    assertTrue(SecurityValidator.isValidHttpUrl("https://maps.google.com/?q=Pernem"))
    assertFalse(SecurityValidator.isValidHttpUrl("javascript:alert(1)"))

    val salt = SecurityValidator.generateSalt()
    val hash = SecurityValidator.hashPassword("GoaPass123", salt)
    assertTrue(SecurityValidator.verifyPassword("GoaPass123", salt, hash))
    assertFalse(SecurityValidator.verifyPassword("WrongPass123", salt, hash))
  }
}
