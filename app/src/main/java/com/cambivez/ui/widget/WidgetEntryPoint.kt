package com.cambivez.ui.widget

import com.cambivez.data.local.CambiAppDatabase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt entry point for non-Hilt-injected components like GlanceAppWidget.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun database(): CambiAppDatabase
}
