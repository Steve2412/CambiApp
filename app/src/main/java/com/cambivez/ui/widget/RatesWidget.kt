package com.cambivez.ui.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.*
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.cambivez.MainActivity
import com.cambivez.data.local.CambiAppDatabase
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.format.DateTimeFormatter

class RatesWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Access Room DB via Hilt EntryPoint
        val db = EntryPointAccessors.fromApplication(
            context.applicationContext,
            WidgetEntryPoint::class.java
        ).database()

        val entity = withContext(Dispatchers.IO) { db.exchangeRateDao().getRates() }

        provideContent {
            WidgetContent(context, entity)
        }
    }

    @Composable
    private fun WidgetContent(context: Context, entity: com.cambivez.data.local.entity.ExchangeRateEntity?) {
        val formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm")

        GlanceTheme {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(GlanceTheme.colors.background)
                    .cornerRadius(16.dp)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(16.dp)
            ) {
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    // Title
                    Text(
                        text = "🇻🇪 CambiApp",
                        style = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = GlanceTheme.colors.onBackground
                        )
                    )

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    if (entity != null) {
                        RateRow(label = "USD BCV", value = "Bs. ${"%.2f".format(entity.usdBcv)}")
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        RateRow(label = "EUR BCV", value = "Bs. ${"%.2f".format(entity.eurBcv)}")
                        Spacer(modifier = GlanceModifier.height(4.dp))
                        RateRow(label = "USDT P2P", value = "Bs. ${"%.2f".format(entity.usdtP2p)}")

                        Spacer(modifier = GlanceModifier.height(8.dp))

                        val updatedAt = java.time.LocalDateTime.ofInstant(
                            java.time.Instant.ofEpochMilli(entity.updatedAtEpoch),
                            java.time.ZoneId.systemDefault()
                        )
                        Text(
                            text = "Act. ${updatedAt.format(formatter)}",
                            style = TextStyle(
                                fontSize = 10.sp,
                                color = GlanceTheme.colors.onBackground
                            )
                        )
                    } else {
                        Text(
                            text = "Abre la app para cargar tasas",
                            style = TextStyle(
                                fontSize = 12.sp,
                                color = GlanceTheme.colors.onBackground
                            )
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun RateRow(label: String, value: String) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Horizontal.Start
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 12.sp,
                    color = GlanceTheme.colors.onBackground
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = value,
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = GlanceTheme.colors.onBackground
                )
            )
        }
    }
}

class RatesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = RatesWidget()
}
