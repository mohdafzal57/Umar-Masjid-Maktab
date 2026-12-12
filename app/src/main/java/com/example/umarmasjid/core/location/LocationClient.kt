package com.example.umarmasjid.core.location

import android.location.Location

interface LocationClient {
    suspend fun getCurrentLocation(): Location?
}