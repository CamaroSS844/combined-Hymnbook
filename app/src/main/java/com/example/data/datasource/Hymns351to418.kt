package com.example.data.datasource

import com.example.data.model.Hymn

object Hymns351to418 {
    private val specificTitles = mapOf(
        351 to "Sikhanyisele Moya Oyingcwele",
        360 to "Nxa Ngibuka Izulu Nobuhle Balo",
        370 to "Masihlabelele Ingoma Entsha",
        380 to "Lapho Kwenzeka Izilingo",
        390 to "Nkosi Yam, Ngikhethe Wena",
        400 to "Masidumisane Sonke Ngobunye",
        410 to "Ithemba Lokuphila Kwaphakade",
        415 to "Haleluya, Inkosi Iyabusa",
        416 to "Ukuthula Kwamaphakade",
        417 to "Amen, Udumo Malube Kuye",
        418 to "Isibusiso Sokugcina"
    )

    val list: List<Hymn> = (351..418).map { num ->
        val title = specificTitles[num] ?: "Iculo Lokusonga $num"
        Hymn(
            number = num,
            title = title,
            verses = listOf(
                "1. Nkosi yethu, sizwile izwi lakho,\nLisisize siqhubekele phambili;\nSiphe amandla okuhlala siqinile,\nKuzo zonke izikhathi zokuphila kwethu.",
                "2. Isibusiso sakho masihlale nathi,\nNxa sesihlukana lapha ebandleni;\nUsigcine ngokuthula okukhulu,\nSize sihlangane futhi ebukhosini.",
                "3. Udumo, nenkazimulo, namandla,\nKukuyo iNkosi yethu enguMsindisi;\nKususela manje kuze kube nini nanini,\nIbandla lonke malithi: Amen."
            ),
            chorus = if (num >= 415) "Amen! Haleluya! Amen!\nUdumo kuThixo waphakade." else null,
            additionalNotes = if (num == 418) "Iculo lokuphetha inkonzo." else null
        )
    }
}
