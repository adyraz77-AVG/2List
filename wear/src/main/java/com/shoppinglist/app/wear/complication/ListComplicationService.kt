package com.shoppinglist.app.wear.complication

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.shoppinglist.app.wear.R
import com.shoppinglist.app.wear.WearMainActivity
import com.shoppinglist.app.wear.data.ShoppingCategory
import com.shoppinglist.app.wear.data.WearRepository

class ListComplicationService : SuspendingComplicationDataSourceService() {

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return buildComplicationData(type = type, text = "5 / 10", tapAction = null)
    }

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData? {
        val state = WearRepository.getInstance(applicationContext).state.value
        val list1Active = state.items.count {
            it.category == ShoppingCategory.GROCERIES && !it.isChecked
        }
        val list2Active = state.items.count {
            it.category == ShoppingCategory.MISC && !it.isChecked
        }
        val text = "$list1Active / $list2Active"

        val tapIntent = Intent(this, WearMainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPendingIntent = PendingIntent.getActivity(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return buildComplicationData(
            type = request.complicationType,
            text = text,
            tapAction = tapPendingIntent
        )
    }

    private fun buildComplicationData(
        type: ComplicationType,
        text: String,
        tapAction: PendingIntent?
    ): ComplicationData? {
        val complicationText = PlainComplicationText.Builder(text).build()
        val contentDescription = PlainComplicationText.Builder("2List: $text").build()
        val monochromaticImage = MonochromaticImage.Builder(
            Icon.createWithResource(this, R.drawable.ic_complication)
        ).build()

        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = complicationText,
                contentDescription = contentDescription
            )
                .setMonochromaticImage(monochromaticImage)
                .setTapAction(tapAction)
                .build()

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = complicationText,
                contentDescription = contentDescription
            )
                .setMonochromaticImage(monochromaticImage)
                .setTapAction(tapAction)
                .build()

            else -> null
        }
    }
}
