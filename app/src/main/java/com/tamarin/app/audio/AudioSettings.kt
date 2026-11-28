package com.tamarin.app.audio

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * إعدادات الصوت والعدّ.
 * ملاحظة: الحفظ الدائم عبر DataStore سيُضاف في المرحلة السادسة.
 */
object AudioSettings {
    var alertSoundsEnabled by mutableStateOf(true)
    var voiceEnabled by mutableStateOf(true)

    /** عدد الثواني لكل عدة في جولات العدات. القيم المتاحة: 2 أو 3 أو 4. */
    var repTempoSeconds by mutableStateOf(3)
}
