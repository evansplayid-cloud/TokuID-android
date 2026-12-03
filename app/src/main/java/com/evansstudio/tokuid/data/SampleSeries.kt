package com.evansstudio.tokuid.data

data class TokuSeries(
    val id: String,
    val title: String,
    val category: String,
    val year: Int,
    val rating: String,
    val episode: String,
    val synopsis: String,
    val accent: Long
)

object SampleSeries {
    val all = listOf(
        TokuSeries(
            id = "geats",
            title = "Kamen Rider Geats",
            category = "Kamen Rider",
            year = 2022,
            rating = "8.4",
            episode = "Episode 49",
            synopsis = "Para peserta mengubah kehidupannya melalui permainan Desire Grand Prix.",
            accent = 0xFFE50914
        ),
        TokuSeries(
            id = "blazar",
            title = "Ultraman Blazar",
            category = "Ultraman",
            year = 2023,
            rating = "8.1",
            episode = "Episode 25",
            synopsis = "Gento dan tim pertahanan melawan ancaman dari luar angkasa.",
            accent = 0xFF2784A3
        ),
        TokuSeries(
            id = "kingohger",
            title = "King-Ohger",
            category = "Super Sentai",
            year = 2023,
            rating = "8.3",
            episode = "Episode 50",
            synopsis = "Lima raja bersatu melawan kekuatan jahat.",
            accent = 0xFFCB8A28
        ),
        TokuSeries(
            id = "trigger",
            title = "Ultraman Trigger",
            category = "Ultraman",
            year = 2021,
            rating = "7.6",
            episode = "Episode 25",
            synopsis = "Kengo menerima takdirnya sebagai Ultraman Trigger.",
            accent = 0xFF57A477
        ),
        TokuSeries(
            id = "donbrothers",
            title = "Donbrothers",
            category = "Super Sentai",
            year = 2022,
            rating = "8.0",
            episode = "Episode 50",
            synopsis = "Tim pahlawan tak biasa melawan Hitotsuki.",
            accent = 0xFFB63F85
        )
    )
}
