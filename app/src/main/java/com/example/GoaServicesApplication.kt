package com.example

import android.app.Application
import com.example.data.local.SessionPreferences

class GoaServicesApplication : Application() {
  val sessionPreferences: SessionPreferences by lazy { SessionPreferences(this) }
}
