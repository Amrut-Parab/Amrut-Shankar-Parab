package com.example.data.security

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.util.Patterns
import java.security.MessageDigest
import java.security.SecureRandom

object SecurityValidator {

  private const val HASH_ITERATIONS = 10_000
  private const val MAX_IMAGE_BYTES = 5L * 1024L * 1024L // 5 MB
  private val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")

  fun generateSalt(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
  }

  fun hashPassword(password: String, saltBase64: String): String {
    val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
    val digest = MessageDigest.getInstance("SHA-256")
    var hash = salt + password.toByteArray(Charsets.UTF_8)
    repeat(HASH_ITERATIONS) {
      digest.reset()
      hash = digest.digest(hash)
    }
    return Base64.encodeToString(hash, Base64.NO_WRAP)
  }

  fun verifyPassword(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
    val computed = Base64.decode(hashPassword(password, saltBase64), Base64.NO_WRAP)
    val expected = Base64.decode(expectedHashBase64, Base64.NO_WRAP)
    return MessageDigest.isEqual(computed, expected)
  }

  fun normalizeIndianPhone(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
      digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
      digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
      else -> digits
    }
  }

  fun isValidIndianMobile(raw: String): Boolean {
    val normalized = normalizeIndianPhone(raw)
    return normalized.length == 10 && normalized.first() in '6'..'9'
  }

  fun isValidEmail(email: String): Boolean {
    val trimmed = email.trim()
    return trimmed.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
  }

  fun isValidGoaPinCode(pin: String): Boolean {
    val trimmed = pin.trim()
    return trimmed.length == 6 && trimmed.all { it.isDigit() } && trimmed.startsWith("403")
  }

  fun isValidPinCode(pin: String): Boolean {
    val trimmed = pin.trim()
    return trimmed.length == 6 && trimmed.all { it.isDigit() }
  }

  fun isValidHttpUrl(url: String): Boolean {
    val trimmed = url.trim()
    if (trimmed.isEmpty()) return true
    return trimmed.startsWith("https://", ignoreCase = true) ||
      trimmed.startsWith("http://", ignoreCase = true)
  }

  fun validateStrongPassword(password: String): String? {
    if (password.length < 8) return "Password must be at least 8 characters."
    if (!password.any { it.isDigit() }) return "Password must contain at least one number."
    if (!password.any { it.isLetter() }) return "Password must contain at least one letter."
    return null
  }

  fun validatePickedImage(context: Context, uri: Uri): Result<Unit> {
    val mimeType = context.contentResolver.getType(uri)?.lowercase()
    if (mimeType != null && mimeType !in ALLOWED_MIME_TYPES) {
      return Result.failure(IllegalArgumentException("Only JPG, PNG, and WebP images are allowed."))
    }
    var fileSize = -1L
    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
      val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
      if (idx >= 0 && cursor.moveToFirst()) {
        fileSize = cursor.getLong(idx)
      }
    }
    if (fileSize > MAX_IMAGE_BYTES) {
      return Result.failure(IllegalArgumentException("Image size must be 5 MB or less."))
    }
    return Result.success(Unit)
  }
}
