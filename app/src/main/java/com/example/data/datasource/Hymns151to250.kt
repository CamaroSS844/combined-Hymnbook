package com.example.data.datasource

import com.example.data.model.Hymn

object Hymns151to250 {
    private val specificTitles = mapOf(
        151 to "Ngithembe uJesu Kuphela",
        160 to "Nxa Izivunguvungu Zivuka",
        170 to "Masiye eBetlehema",
        180 to "Kuzwakele Izwi Enkangelweni",
        190 to "Kuvuswe Bonke Abakholwayo",
        200 to "Udumo KuNkulunkulu Phezulu",
        210 to "Ngiyakholwa Kuwe Nkosi Yam",
        220 to "Isikhathi Siyadlula Masinya",
        230 to "Abangcwele Baphakathi Kwethu",
        240 to "Vulekani Masango Enkazimulo",
        250 to "UJesu Uhlezi Phezulu Ezulwini"
    )

    val list: List<Hymn> = (151..250).map { num ->
        val title = specificTitles[num] ?: "Iculo Lomkhuleko $num"
        Hymn(
            number = num,
            title = title,
            verses = listOf(
                "1. Egameni likaJesu uMsindisi,\nSiguqa ngamadolo phambi kwakho;\nSithule phambi kobukhosi bakho,\nSamukele imithandazo yethu.",
                "2. Ngomusa wakho ungasikhohlwa,\nNxa izinhliziyo zethu zikhathele;\nUsiphe ukuthula kwasezulwini,\nOkudlula konke ukuqonda komuntu.",
                "3. Yiba nathi kuze kube sekupheleni,\nUsikhombise indlela eya ekhaya;\nLapho kungekho zinyembezi nosizi,\nKodwa injabulo engapheliyo. Amen."
            ),
            chorus = if (num % 2 != 0) "Haleluya kuMsindisi wethu,\nOwasifela esiphambanweni." else null,
            additionalNotes = null
        )
    }
}
