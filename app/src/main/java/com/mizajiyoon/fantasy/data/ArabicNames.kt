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
    "sanchez" to "سانشيز",
    "groß" to "غروس",
    "gross" to "غروس"
)

fun playerNameAr(webName: String): String {
    val key = webName.trim().lowercase()
    PLAYER_NAMES_AR[key]?.let { return it }
    return transliterateToArabic(webName.trim())
}

private fun transliterateToArabic(input: String): String {
    if (input.isEmpty()) return input
    val result = StringBuilder()
    val s = input.lowercase()
    var i = 0
    while (i < s.length) {
        val rem = s.substring(i)
        when {
            rem.startsWith("sh") -> { result.append('ش'); i += 2 }
            rem.startsWith("ch") -> { result.append("تش"); i += 2 }
            rem.startsWith("th") -> { result.append('ث'); i += 2 }
            rem.startsWith("ph") -> { result.append('ف'); i += 2 }
            rem.startsWith("kh") -> { result.append('خ'); i += 2 }
            rem.startsWith("gh") -> { result.append('غ'); i += 2 }
            rem.startsWith("qu") -> { result.append("كو"); i += 2 }
            rem.startsWith("ck") -> { result.append('ك'); i += 2 }
            rem.startsWith("oo") -> { result.append('و'); i += 2 }
            rem.startsWith("ee") -> { result.append('ي'); i += 2 }
            rem.startsWith("ea") -> { result.append('ي'); i += 2 }
            rem.startsWith("ai") -> { result.append('ي'); i += 2 }
            rem.startsWith("au") -> { result.append('و'); i += 2 }
            rem.startsWith("ou") -> { result.append('و'); i += 2 }
            else -> {
                val c = s[i]
                when (c) {
                    'a', 'á', 'à', 'â', 'ã', 'ä', 'å' -> result.append('ا')
                    'b' -> result.append('ب')
                    'c', 'ç' -> result.append(if (i + 1 < s.length && s[i + 1] in "eiy") 'س' else 'ك')
                    'ć', 'č' -> result.append("تش")
                    'd' -> result.append('د')
                    'e', 'é', 'è', 'ê', 'ë' -> if (i > 0 && i == s.length - 1) Unit else result.append('ي')
                    'f' -> result.append('ف')
                    'g' -> result.append('غ')
                    'h' -> result.append('ه')
                    'i', 'í', 'ì', 'î', 'ï' -> result.append('ي')
                    'j' -> result.append('ج')
                    'k' -> result.append('ك')
                    'l' -> result.append('ل')
                    'm' -> result.append('م')
                    'n', 'ñ' -> result.append('ن')
                    'o', 'ó', 'ò', 'ô', 'õ', 'ö', 'ø' -> result.append('و')
                    'p' -> result.append('ب')
                    'q' -> result.append('ك')
                    'r' -> result.append('ر')
                    's', 'ş', 'š' -> result.append('س')
                    't' -> result.append('ت')
                    'u', 'ú', 'ù', 'û', 'ü' -> result.append('و')
                    'v' -> result.append('ف')
                    'w' -> result.append('و')
                    'x' -> result.append("كس")
                    'y' -> result.append('ي')
                    'z', 'ž' -> result.append('ز')
                    ' ', '-', '.' -> result.append(c)
                    else -> result.append(c)
                }
                i++
            }
        }
    }
    return result.toString()
}

fun stadiumNameAr(homeShort: String): String? = when (homeShort.uppercase()) {
    "ARS" -> "ملعب الإمارات"
    "AVL" -> "فيلا بارك"
    "BOU" -> "فيتاليتي ستاديوم"
    "BRE" -> "جيتيك كوميونيتي"
    "BHA" -> "أميكس ستاديوم"
    "BUR" -> "تيرف مور"
    "CHE" -> "ستامفورد بريدج"
    "CRY" -> "سيلهورست بارك"
    "EVE" -> "غوديسون بارك"
    "FUL" -> "كرافن كوتيج"
    "IPS" -> "بورتمان رود"
    "LEE" -> "إيلاند رود"
    "LEI" -> "كينغ باور"
    "LIV" -> "أنفيلد"
    "MCI" -> "ملعب الاتحاد"
    "MUN" -> "أولد ترافورد"
    "NEW" -> "سانت جيمس بارك"
    "NFO" -> "سيتي غراوند"
    "SOU" -> "سانت ماري"
    "TOT" -> "توتنهام هوتسبير"
    "WHU" -> "ملعب لندن"
    "WOL" -> "مولينيو"
    else -> null
}
