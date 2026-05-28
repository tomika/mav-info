package com.tomika.mavinfo.data.local

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.appDataStore by preferencesDataStore(name = "mav_settings")
