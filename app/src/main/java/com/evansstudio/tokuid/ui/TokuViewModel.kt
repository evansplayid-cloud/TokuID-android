package com.evansstudio.tokuid.ui

import androidx.lifecycle.ViewModel
import com.evansstudio.tokuid.data.SampleSeries
import com.evansstudio.tokuid.data.TokuSeries

class TokuViewModel : ViewModel() {
    val series: List<TokuSeries> = SampleSeries.all

    val categories = listOf(
        "Semua",
        "Ultraman",
        "Kamen Rider",
        "Super Sentai",
        "Power Ranger",
        "Toku Lain"
    )
}
