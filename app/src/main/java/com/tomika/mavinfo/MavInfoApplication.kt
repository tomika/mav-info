package com.tomika.mavinfo

import android.app.Application
import com.tomika.mavinfo.data.api.NetworkModule

class MavInfoApplication : Application() {
    val networkModule: NetworkModule by lazy { NetworkModule() }
}
