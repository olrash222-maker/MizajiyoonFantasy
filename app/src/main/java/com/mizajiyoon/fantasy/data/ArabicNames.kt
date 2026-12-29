package com.mizajiyoon.fantasy.data

fun teamNameAr(short: String): String = when (short.uppercase()) {
    "ARS" -> "أرسنال"
    "AVL" -> "أستون فيلا"
    "BOU" -> "بورنموث"
    "BRE" -> "برينتفورد"
    "BHA" -> "برايتون"
    "BUR" -> "بيرنلي"
    "CHE" -> "تشيلسي"
    "COV" -> "كوفنتري"
    "CRY" -> "كريستال بالاس"
    "EVE" -> "إيفرتون"
    "FUL" -> "فولهام"
    "HUL" -> "هال سيتي"
    "IPS" -> "إيبسويتش"
    "LEE" -> "ليدز"
    "LEI" -> "ليستر سيتي"
    "LIV" -> "ليفربول"
    "MCI" -> "مانشستر سيتي"
    "MUN" -> "مانشستر يونايتد"
    "NEW" -> "نيوكاسل"
    "NFO" -> "نوتنغهام"
    "SOU" -> "ساوثهامبتون"
    "SUN" -> "سندرلاند"
    "TOT" -> "توتنهام"
    "WHU" -> "وست هام"
    "WOL" -> "ولفرهامبتون"
    else -> short
}

private val PLAYER_NAMES_AR = mapOf(
    "m.salah" to "صلاح",
    "salah" to "صلاح",
    "haaland" to "هالاند",
    "saka" to "ساكا",
    "palmer" to "بالمر",
    "son" to "سون",
    "isak" to "إيزاك",
    "b.fernandes" to "برونو",
    "foden" to "فودين",
    "watkins" to "واتكينز",
    "odegaard" to "أوديغارد",
    "ødegaard" to "أوديغارد",
    "rice" to "رايس",
    "saliba" to "صليبا",
    "gabriel" to "غابرييل",
    "raya" to "رايا",
    "alisson" to "أليسون",
    "ederson" to "إيدرسون",
    "alexander-arnold" to "أرنولد",
    "van dijk" to "فان دايك",
    "robertson" to "روبرتسون",
    "luis díaz" to "لويس دياز",
    "luis diaz" to "لويس دياز",
    "gordon" to "غوردون",
    "bruno g." to "غيماريش",
    "mbeumo" to "مبيومو",
    "wissa" to "ويسا",
    "cunha" to "كونيا",
    "wood" to "وود",
    "j.pedro" to "جواو بيدرو",
    "n.jackson" to "جاكسون",
    "jackson" to "جاكسون",
    "havertz" to "هافيرتز",
    "trossard" to "تروسارد",
    "martinelli" to "مارتينيلي",
    "rashford" to "راشفورد",
    "garnacho" to "غارناتشو",
    "amad" to "أماد",
    "solanke" to "سولانكي",
    "maddison" to "ماديسون",
    "johnson" to "جونسون",
    "porro" to "بورو",
    "bowen" to "بوين",
    "kudus" to "قدوس",
    "eze" to "إيزي",
    "mateta" to "ماتيتا",
    "mitoma" to "ميتوما",
    "pickford" to "بيكفورد",
    "onana" to "أونانا",
    "martinez" to "مارتينيز",
    "martínez" to "مارتينيز",
    "rogers" to "روجرز",
    "semenyo" to "سيمينيو",
    "kluivert" to "كلويفرت",
    "evanilson" to "إيفانيلسون",
    "trippier" to "تريبيير",
    "gvardiol" to "غفارديول",
    "de bruyne" to "دي بروين",
    "bernardo" to "برناردو",
    "savinho" to "سافينيو",
    "doku" to "دوكو",
    "mac allister" to "ماك أليستر",
    "szoboszlai" to "سوبوسلاي",
    "gakpo" to "غاكبو",
    "jota" to "جوتا",
    "darwizzy" to "نونيز",
    "nunez" to "نونيز",
    "núñez" to "نونيز",
    "henderson" to "هندرسون",
    "sels" to "سيلس",
    "verbruggen" to "فيربروخن",
    "flekken" to "فليكين",
    "pope" to "بوب",
    "leno" to "لينو",
    "vicario" to "فيكاريو",
    "areola" to "أريولا",
    "sánchez" to "سانشيز",
    "sanchez" to "سانشيز"
)

fun playerNameAr(webName: String): String {
    return PLAYER_NAMES_AR[webName.trim().lowercase()] ?: webName
}
