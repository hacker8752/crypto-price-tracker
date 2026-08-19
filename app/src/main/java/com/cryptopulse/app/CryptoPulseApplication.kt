package com.cryptopulse.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * CryptoPulse Application class.
 * Annotated with @HiltAndroidApp to trigger Hilt's code generation
 * and serve as the application-level dependency container.
 */
@HiltAndroidApp
class CryptoPulseApplication : Application()
