package com.masterrlabs.virasatnamma

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Virasat-Namma Guide Application class.
 * Annotated with @HiltAndroidApp to trigger Hilt's code generation
 * and inject the application-level dependency graph.
 */
@HiltAndroidApp
class VirasatApplication : Application()