package com.example.data.datasource

import com.example.data.model.Hymn

object Hymns251to350 {
    private val specificTitles = mapOf(
        251 to "Siyacela Isibusiso Sakho",
        260 to "Nxa Ngibona Isiphambano",
        270 to "Uthando Olungaka Luvela Kuphi",
        280 to "Masihambe Ngokukholwa",
        290 to "Ibandla LikaKristu Emhlabeni",
        300 to "Ukhona Umngane Ongasishiyi",
        310 to "Ezulwini Kumnandi Kakhulu",
        320 to "Sondela Kuye Ungesabi",
        330 to "Umlilo KaMoya Mawuvuthe",
        340 to "Inhliziyo Enhle Ehlanzekileyo",
        350 to "Likhona Ithemba Lokusindiswa"
    )

    val list: List<Hymn> = (251..350).map { num ->
        val title = specificTitles[num] ?: "Iculo Lokudumisa $num"
        Hymn(
            number = num,
            title = title,
            verses = listOf(
                "1. Nkulunkulu Somandla waphakade,\nUbukhulu bakho abunakulinganiswa;\nIzulu nomhlaba kukhuluma ngawe,\nNathi siyakuhalalisela.",
                "2. Wathumela uNyana wakho oyedwa,\nUkuze asisindise ekoneni;\nNgothando lwakhe siphephile sonke,\nSinelungelo lokuba ngabantwana bakho.",
                "3. Siyakubonga, siyakutusa njalo,\nNgomusa wakho ongakhethi muntu;\nMasiphile impilo ehlanzekileyo,\nEhlonipha igama lakho elingcwele. Amen."
            ),
            chorus = if (num % 4 == 0) "Dumisani, dumisani iNkosi,\nNgokuba ilungile njalo." else null,
            additionalNotes = null
        )
    }
}
