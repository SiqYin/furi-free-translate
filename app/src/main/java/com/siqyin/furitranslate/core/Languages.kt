package com.siqyin.furitranslate.core

data class Language(
    val code: String,
    val nativeName: String,
    val promptName: String,
)

/**
 * Language catalog, language-pair transitions and a lightweight offline script detector.
 * Everything in this file is pure Kotlin so it can be unit-tested on the JVM.
 */
object Languages {

    const val AUTO = "auto"

    val ALL: List<Language> = listOf(
        Language("zh-CN", "中文（简体）", "简体中文"),
        Language("zh-TW", "中文（繁體）", "繁体中文"),
        Language("en", "English", "英语"),
        Language("ja", "日本語", "日语"),
        Language("ko", "한국어", "韩语"),
        Language("fr", "Français", "法语"),
        Language("de", "Deutsch", "德语"),
        Language("es", "Español", "西班牙语"),
        Language("ru", "Русский", "俄语"),
        Language("pt", "Português", "葡萄牙语"),
        Language("it", "Italiano", "意大利语"),
        Language("ar", "العربية", "阿拉伯语"),
        Language("th", "ไทย", "泰语"),
        Language("vi", "Tiếng Việt", "越南语"),
        Language("id", "Bahasa Indonesia", "印尼语"),
        Language("ms", "Bahasa Melayu", "马来语"),
        Language("hi", "हिन्दी", "印地语"),
        Language("tr", "Türkçe", "土耳其语"),
        Language("nl", "Nederlands", "荷兰语"),
        Language("pl", "Polski", "波兰语"),
        Language("uk", "Українська", "乌克兰语"),
        Language("sv", "Svenska", "瑞典语"),
        Language("he", "עברית", "希伯来语"),
        Language("fa", "فارسی", "波斯语"),
        Language("el", "Ελληνικά", "希腊语"),
        Language("cs", "Čeština", "捷克语"),
        Language("ro", "Română", "罗马尼亚语"),
        Language("hu", "Magyar", "匈牙利语"),
        Language("fi", "Suomi", "芬兰语"),
        Language("da", "Dansk", "丹麦语"),
        Language("no", "Norsk", "挪威语"),
        Language("bg", "Български", "保加利亚语"),
        Language("sk", "Slovenčina", "斯洛伐克语"),
        Language("hr", "Hrvatski", "克罗地亚语"),
        Language("sr", "Српски", "塞尔维亚语"),
        Language("tl", "Filipino", "菲律宾语"),
        Language("sw", "Kiswahili", "斯瓦希里语"),
        Language("bn", "বাংলা", "孟加拉语"),
        Language("ta", "தமிழ்", "泰米尔语"),
        Language("ur", "اردو", "乌尔都语"),
        Language("my", "မြန်မာ", "缅甸语"),
        Language("km", "ខ្មែរ", "高棉语"),
        Language("lo", "ລາວ", "老挝语"),
        Language("mn", "Монгол", "蒙古语"),
        Language("bo", "བོད་སྐད་", "藏语"),
        Language("ug", "ئۇيغۇرچە", "维吾尔语"),
        Language("yue", "粵語", "粤语"),
    )

    private val byCode: Map<String, Language> = ALL.associateBy { it.code }

    fun byCode(code: String?): Language? = code?.let { byCode[it] }

    /** Google Translate-like default: Chinese devices translate to English, everyone else to Simplified Chinese. */
    fun defaultTargetFor(systemLanguage: String): String {
        val lang = systemLanguage.trim().lowercase()
        return if (lang.startsWith("zh")) "en" else "zh-CN"
    }

    /** Swaps the two language selectors. When the input side is "auto", the output becomes the new input. */
    fun swap(input: String, output: String): Pair<String, String> {
        if (input == AUTO) {
            val newOutput = if (output == "zh-CN" || output == "zh-TW" || output == "yue") "en" else "zh-CN"
            return output to newOutput
        }
        return output to input
    }

    /** Picks a new output language; if it collides with an explicit input language, the pair swaps. */
    fun selectOutput(input: String, output: String, selected: String): Pair<String, String> {
        if (selected == output || selected == AUTO) return input to output
        if (input == selected) return output to selected
        return input to selected
    }

    /** Picks a new input language; if it collides with the output language, the pair swaps. */
    fun selectInput(input: String, output: String, selected: String): Pair<String, String> {
        if (selected == input) return input to output
        if (selected == AUTO) return AUTO to output
        if (selected == output) {
            val newOutput = if (input == AUTO) {
                if (selected == "zh-CN" || selected == "zh-TW" || selected == "yue") "en" else "zh-CN"
            } else {
                input
            }
            return selected to newOutput
        }
        return selected to output
    }

    // ---- Offline script / language detection (display only, never sent to the engine) ----

    private val SIMPLIFIED_HINTS = "们这来说时国会对发后里过还进开关动员现产业务为与从个门问题应该经济电话语学识见观钱车东马长乐书买写听读认识爱华汉学语".toSet()
    private val TRADITIONAL_HINTS = "們這來說時國會對發後裡過還進開關動員現產業務為與從個門問題應該經濟電話語學識見觀錢車東馬長樂書買寫聽讀認識愛華漢".toSet()

    private val LATIN_STOPWORDS: Map<String, Set<String>> = mapOf(
        "en" to setOf("the", "and", "is", "are", "was", "were", "of", "to", "in", "that", "it", "for", "with", "this", "you", "have", "not", "be", "on", "but", "what", "hello"),
        "fr" to setOf("le", "la", "les", "des", "est", "et", "un", "une", "du", "de", "que", "qui", "dans", "pour", "pas", "vous", "nous", "avec", "sur", "bonjour", "merci", "je", "ce"),
        "de" to setOf("der", "die", "das", "und", "ist", "ich", "nicht", "ein", "eine", "mit", "von", "zu", "den", "dem", "sich", "auf", "für", "auch", "hallo", "danke", "wie", "wir"),
        "es" to setOf("el", "la", "los", "las", "de", "que", "y", "en", "un", "una", "es", "por", "con", "para", "no", "hola", "gracias", "cómo", "está", "muy", "pero", "este"),
        "pt" to setOf("o", "a", "os", "as", "de", "que", "e", "em", "um", "uma", "é", "para", "com", "não", "olá", "obrigado", "como", "está", "muito", "mas", "você", "por"),
        "it" to setOf("il", "lo", "la", "gli", "le", "di", "che", "e", "un", "una", "è", "per", "con", "non", "ciao", "grazie", "come", "stai", "molto", "ma", "sono", "questo"),
        "nl" to setOf("de", "het", "een", "en", "van", "is", "dat", "niet", "op", "te", "met", "voor", "zijn", "hallo", "dank", "hoe", "gaat", "het", "maar", "ik", "je"),
        "tr" to setOf("ve", "bir", "bu", "da", "de", "için", "ile", "değil", "ne", "nasıl", "merhaba", "teşekkür", "çok", "ben", "sen", "var", "ama", "gibi", "daha", "mi"),
        "id" to setOf("dan", "yang", "di", "ke", "dari", "ini", "itu", "dengan", "untuk", "tidak", "ada", "halo", "terima", "kasih", "apa", "kabar", "saya", "kamu", "akan", "bisa"),
        "vi" to setOf("và", "là", "của", "có", "không", "được", "một", "những", "các", "người", "trong", "xin", "chào", "cảm", "ơn", "này", "cho", "với", "tôi", "bạn"),
        "pl" to setOf("i", "w", "na", "nie", "się", "jest", "do", "że", "z", "to", "jak", "dzień", "dobry", "dziękuję", "proszę", "czy", "ten", "ta", "ale", "co"),
        "sv" to setOf("och", "att", "det", "som", "en", "ett", "på", "är", "av", "för", "med", "inte", "jag", "du", "hej", "tack", "hur", "mår", "den", "till"),
        "da" to setOf("og", "at", "det", "som", "en", "et", "på", "er", "af", "for", "med", "ikke", "jeg", "du", "hej", "tak", "hvordan", "går", "den", "til"),
        "no" to setOf("og", "at", "det", "som", "en", "et", "på", "er", "av", "for", "med", "ikke", "jeg", "du", "hei", "takk", "hvordan", "går", "den", "til"),
        "cs" to setOf("a", "je", "se", "na", "to", "že", "v", "z", "do", "jak", "ahoj", "děkuji", "prosím", "není", "jsem", "jsi", "ale", "co", "ten", "tak"),
        "ro" to setOf("și", "este", "în", "de", "la", "cu", "nu", "pe", "o", "un", "ce", "cum", "salut", "mulțumesc", "bună", "ziua", "pentru", "dar", "mai", "sunt"),
        "hu" to setOf("és", "a", "az", "hogy", "nem", "is", "egy", "van", "ez", "az", "szia", "köszönöm", "hogy", "vagy", "mit", "hogyan", "de", "még", "csak", "igen"),
        "fi" to setOf("ja", "on", "ei", "se", "että", "oli", "hän", "mutta", "kun", "niin", "hei", "kiitos", "mitä", "kuuluu", "olen", "sinä", "tämä", "se", "ja", "myös"),
        "tl" to setOf("ang", "ng", "sa", "mga", "at", "ay", "na", "hindi", "kumusta", "salamat", "ako", "ikaw", "po", "ito", "para", "pero", "mga", "ba", "ko"),
        "sw" to setOf("na", "ya", "wa", "kwa", "ni", "katika", "za", "habari", "asante", "sana", "mimi", "wewe", "hii", "hiyo", "lakini", "kama", "tu", "nini"),
    )

    fun detect(text: String): Language? {
        val raw = text.trim()
        if (raw.isEmpty()) return null

        var kana = 0
        var hangul = 0
        var cjk = 0
        var cyrillic = 0
        var arabic = 0
        var hebrew = 0
        var thai = 0
        var devanagari = 0
        var latin = 0
        var greek = 0
        var bengali = 0
        var tamil = 0
        var myanmar = 0
        var khmer = 0
        var lao = 0

        for (ch in raw) {
            val c = ch.code
            when {
                c in 0x3040..0x30FF -> kana++
                c in 0xAC00..0xD7AF || c in 0x1100..0x11FF -> hangul++
                c in 0x4E00..0x9FFF -> cjk++
                c in 0x0400..0x04FF -> cyrillic++
                c in 0x0600..0x06FF || c in 0x0750..0x077F -> arabic++
                c in 0x0590..0x05FF -> hebrew++
                c in 0x0E00..0x0E7F -> thai++
                c in 0x0900..0x097F -> devanagari++
                c in 0x0980..0x09FF -> bengali++
                c in 0x0B80..0x0BFF -> tamil++
                c in 0x1000..0x109F -> myanmar++
                c in 0x1780..0x17FF -> khmer++
                c in 0x0E80..0x0EFF -> lao++
                c in 0x0370..0x03FF -> greek++
                (c in 'A'.code..'Z'.code) || (c in 'a'.code..'z'.code) || c in 0x00C0..0x024F -> latin++
            }
        }

        if (kana > 0) return byCode("ja")
        if (hangul > 0) return byCode("ko")
        if (cjk > 0) {
            var simp = 0
            var trad = 0
            for (ch in raw) {
                if (ch in SIMPLIFIED_HINTS && ch !in TRADITIONAL_HINTS) simp++
                if (ch in TRADITIONAL_HINTS && ch !in SIMPLIFIED_HINTS) trad++
            }
            return byCode(if (trad > simp) "zh-TW" else "zh-CN")
        }
        if (cyrillic > latin && cyrillic > 0) {
            val lower = raw.lowercase()
            return byCode(if (lower.any { it in "іїєґ" }) "uk" else "ru")
        }
        if (arabic > 0 && arabic >= latin) {
            val lower = raw.lowercase()
            return when {
                lower.any { it in "ٹڈڑںےھ" } -> byCode("ur")
                lower.any { it in "پچژگ" } -> byCode("fa")
                else -> byCode("ar")
            }
        }
        if (hebrew > 0) return byCode("he")
        if (thai > 0) return byCode("th")
        if (devanagari > 0) return byCode("hi")
        if (bengali > 0) return byCode("bn")
        if (tamil > 0) return byCode("ta")
        if (myanmar > 0) return byCode("my")
        if (khmer > 0) return byCode("km")
        if (lao > 0) return byCode("lo")
        if (greek > 0) return byCode("el")
        if (latin > 0) return detectLatin(raw)
        return null
    }

    private fun detectLatin(text: String): Language? {
        val lower = text.lowercase()
        val tokens = Regex("[\\p{L}']+").findAll(lower).map { it.value }.toList()
        if (tokens.isEmpty()) return null

        val scores = HashMap<String, Int>()
        for ((code, words) in LATIN_STOPWORDS) {
            var s = 0
            for (t in tokens) if (t in words) s += 2
            if (s > 0) scores[code] = s
        }

        fun bonus(code: String, chars: String, points: Int) {
            if (lower.any { it in chars }) scores[code] = (scores[code] ?: 0) + points
        }
        bonus("vi", "ơưđạảấầẩẫậắằẳẵặẹẻẽịọỏốồổỗộớờởỡợụủứừửữựỳỵỷỹ", 4)
        bonus("tr", "ıışğİ", 4)
        bonus("de", "ßäöü", 3)
        bonus("es", "ñ¿¡", 4)
        bonus("pt", "ãõ", 4)
        bonus("fr", "œçèêëîïôûù", 3)
        bonus("pl", "łąęłżźćńś", 4)
        bonus("cs", "řěůčšž", 3)
        bonus("ro", "ăâîșțşţ", 4)
        bonus("hu", "őű", 4)
        bonus("sv", "åäö", 2)
        bonus("da", "æøå", 2)
        bonus("no", "æøå", 2)
        bonus("fi", "äö", 1)

        val best = scores.maxByOrNull { it.value }
        if (best != null && best.value >= 2) return byCode(best.key)
        // Pure ASCII Latin text with no stopword signal is most likely English.
        return byCode("en")
    }
}
