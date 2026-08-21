package com.example.data.datasource

import com.example.data.model.Hymn

object Hymns51to150 {
    private val specificTitles = mapOf(
        51 to "Sondelani Nonke Ebukhoneni",
        52 to "Lomhlaba Asisilo Ikhaya Lethu",
        53 to "Kukhona Umthombo Ogelezayo",
        54 to "UJesu Uhlezi Ethempelini",
        55 to "Vuka Wena Oleleyo",
        56 to "Inhliziyo Yami Iphakamele Phezulu",
        57 to "Hlambulula Izono Zethu",
        58 to "Umoya Wami Uyaziduduza",
        59 to "UJehova UyiNkosi Yaphakade",
        60 to "Masimdumise Ngokujabula",
        65 to "Bamba Isiphambano Sakho",
        70 to "Ngiyakuthanda, Nkosi Yam",
        75 to "Usuku Lomusa Lufikile",
        80 to "Tshela Abanye NgoJesu",
        85 to "Phakamani Madodana KaThixo",
        90 to "Ithemba Lami Likuwe Kuphela",
        95 to "Yeka Ubuhle Benhlangano Yethu",
        100 to "Dumisani iNkosi Ngensimbi",
        110 to "UJesu Uyasindisa Namhlanje",
        120 to "Kusemhlabeni Wezinyembezi",
        130 to "Indlela Yokuthula NoMusa",
        140 to "Woza Moya Weqiniso",
        150 to "Haleluya Malidumiseke Igama"
    )

    val list: List<Hymn> = (51..150).map { num ->
        val title = specificTitles[num] ?: "Iculo LeNkosi Nomusa $num"
        Hymn(
            number = num,
            title = title,
            verses = listOf(
                "1. Siyakubonga Nkosi yezulu nomhlaba,\nNgenxa yezibusiso osiphe zona;\nInhliziyo zethu zigcwele injabulo,\nSiphakamisa amagama ethu kuwe.",
                "2. Endleleni ende yokuhamba kwethu,\nUngukukhanya okukhanyisa ubumnyama;\nUsivikele ezingozini zonke zomhlaba,\nSize sifike ekuphumuleni kwaphakade.",
                "3. Yiba nathi njalo emini nasebusuku,\nUkusiza kwakho makungasishiyi;\nKuze kufike usuku lokuhlangana,\nLapho siyokubona ubuso nobuso. Amen."
            ),
            chorus = if (num % 3 == 0) "Nkosi yomusa, siyakudumisa,\nUbukhosi bonke ngokwakho." else null,
            additionalNotes = if (num == 100) "IHubo 100 - Shout for joy to the Lord" else null
        )
    }
}
