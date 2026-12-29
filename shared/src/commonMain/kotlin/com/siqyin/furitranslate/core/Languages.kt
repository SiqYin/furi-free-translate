package com.siqyin.furitranslate.core

data class Language(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val chineseName: String,
    val promptName: String,
    val paperCodes: List<String> = emptyList(),
)

/**
 * Full language catalog matching the Index-Translate technical report (arXiv:2609.40181v2,
 * Appendix C: 22 core + 128 additional = 150 languages/varieties), plus Traditional Chinese
 * (`zh-TW`) for a total of 151 selectable languages.
 *
 * All legacy v0.1.0/v0.2.0 codes and all raw Appendix C identifiers resolve via [byCode].
 */
object Languages {

    const val AUTO = "auto"

    val ALL: List<Language> = listOf(
        Language("zh-CN", "中文（简体）", "Chinese", "简体中文", "简体中文", listOf("zh", "zho_Hans")),
        Language("zh-TW", "中文（繁體）", "Traditional Chinese", "繁体中文", "繁体中文", listOf("zh-Hant", "zho_Hant")),
        Language("en", "English", "English", "英语", "英语", listOf("en", "eng_Latn")),
        Language("ja", "日本語", "Japanese", "日语", "日语", listOf("ja")),
        Language("ko", "한국어", "Korean", "韩语", "韩语", listOf("ko")),
        Language("fr", "Français", "French", "法语", "法语", listOf("fr")),
        Language("de", "Deutsch", "German", "德语", "德语", listOf("de")),
        Language("es", "Español", "Spanish", "西班牙语", "西班牙语", listOf("es")),
        Language("ru", "Русский", "Russian", "俄语", "俄语", listOf("ru")),
        Language("pt", "Português", "Portuguese", "葡萄牙语", "葡萄牙语", listOf("pt")),
        Language("it", "Italiano", "Italian", "意大利语", "意大利语", listOf("it")),
        Language("ar", "العربية", "Arabic", "阿拉伯语", "阿拉伯语", listOf("ar")),
        Language("th", "ไทย", "Thai", "泰语", "泰语", listOf("th")),
        Language("vi", "Tiếng Việt", "Vietnamese", "越南语", "越南语", listOf("vi")),
        Language("id", "Bahasa Indonesia", "Indonesian", "印尼语", "印尼语", listOf("id")),
        Language("ms", "Bahasa Melayu", "Malay", "马来语", "马来语", listOf("ms")),
        Language("hi", "हिन्दी", "Hindi", "印地语", "印地语", listOf("hi")),
        Language("tr", "Türkçe", "Turkish", "土耳其语", "土耳其语", listOf("tr")),
        Language("nl", "Nederlands", "Dutch", "荷兰语", "荷兰语", listOf("nl")),
        Language("pl", "Polski", "Polish", "波兰语", "波兰语", listOf("pl")),
        Language("ro", "Română", "Romanian", "罗马尼亚语", "罗马尼亚语", listOf("ro")),
        Language("sv", "Svenska", "Swedish", "瑞典语", "瑞典语", listOf("sv")),
        Language("fil", "Filipino", "Filipino", "菲律宾语", "菲律宾语", listOf("fil", "tl")),
        Language("uk", "Українська", "Ukrainian", "乌克兰语", "乌克兰语", listOf("ukr_Cyrl")),
        Language("fa", "فارسی", "Persian", "波斯语", "波斯语", listOf("fas_Arab", "pes_Arab")),
        Language("cs", "Čeština", "Czech", "捷克语", "捷克语", listOf("ces_Latn")),
        Language("el", "Ελληνικά", "Greek", "希腊语", "希腊语", listOf("ell_Grek")),
        Language("da", "Dansk", "Danish", "丹麦语", "丹麦语", listOf("dan_Latn")),
        Language("hu", "Magyar", "Hungarian", "匈牙利语", "匈牙利语", listOf("hun_Latn")),
        Language("fi", "Suomi", "Finnish", "芬兰语", "芬兰语", listOf("fin_Latn")),
        Language("nb", "Norsk bokmål", "Norwegian Bokmål", "书面挪威语", "书面挪威语", listOf("nob_Latn", "no")),
        Language("sk", "Slovenčina", "Slovak", "斯洛伐克语", "斯洛伐克语", listOf("slk_Latn")),
        Language("bg", "Български", "Bulgarian", "保加利亚语", "保加利亚语", listOf("bul_Cyrl")),
        Language("bs", "Bosanski", "Bosnian", "波斯尼亚语", "波斯尼亚语", listOf("bos_Latn")),
        Language("ca", "Català", "Catalan", "加泰罗尼亚语", "加泰罗尼亚语", listOf("cat_Latn")),
        Language("bn", "বাংলা", "Bengali", "孟加拉语", "孟加拉语", listOf("ben_Beng")),
        Language("he", "עברית", "Hebrew", "希伯来语", "希伯来语", listOf("heb_Hebr")),
        Language("lt", "Lietuvių", "Lithuanian", "立陶宛语", "立陶宛语", listOf("lit_Latn")),
        Language("sl", "Slovenščina", "Slovenian", "斯洛文尼亚语", "斯洛文尼亚语", listOf("slv_Latn")),
        Language("et", "Eesti", "Estonian", "爱沙尼亚语", "爱沙尼亚语", listOf("ekk_Latn")),
        Language("sq", "Shqip", "Albanian", "阿尔巴尼亚语", "阿尔巴尼亚语", listOf("als_Latn")),
        Language("lv", "Latviešu", "Latvian", "拉脱维亚语", "拉脱维亚语", listOf("lvs_Latn")),
        Language("az", "Azərbaycan", "Azerbaijani", "阿塞拜疆语", "阿塞拜疆语", listOf("azj_Latn")),
        Language("hr", "Hrvatski", "Croatian", "克罗地亚语", "克罗地亚语", listOf("hrv_Latn")),
        Language("ta", "தமிழ்", "Tamil", "泰米尔语", "泰米尔语", listOf("tam_Taml")),
        Language("ne", "नेपाली", "Nepali", "尼泊尔语", "尼泊尔语", listOf("npi_Deva")),
        Language("ur", "اردو", "Urdu (Arabic script)", "乌尔都语（阿拉伯字母）", "乌尔都语（阿拉伯字母）", listOf("urd_Arab")),
        Language("mk", "Македонски", "Macedonian", "马其顿语", "马其顿语", listOf("mkd_Cyrl")),
        Language("sr-Cyrl", "Српски (ћирилица)", "Serbian (Cyrillic)", "塞尔维亚语（西里尔字母）", "塞尔维亚语（西里尔字母）", listOf("srp_Cyrl", "sr")),
        Language("mr", "मराठी", "Marathi", "马拉地语", "马拉地语", listOf("mar_Deva")),
        Language("ka", "ქართული", "Georgian", "格鲁吉亚语", "格鲁吉亚语", listOf("kat_Geor")),
        Language("ml", "മലയാളം", "Malayalam", "马拉雅拉姆语", "马拉雅拉姆语", listOf("mal_Mlym")),
        Language("kk", "Қазақша", "Kazakh", "哈萨克语", "哈萨克语", listOf("kaz_Cyrl")),
        Language("is", "Íslenska", "Icelandic", "冰岛语", "冰岛语", listOf("isl_Latn")),
        Language("gl", "Galego", "Galician", "加利西亚语", "加利西亚语", listOf("glg_Latn")),
        Language("kn", "ಕನ್ನಡ", "Kannada", "卡纳达语", "卡纳达语", listOf("kan_Knda")),
        Language("ary", "الدارجة المغربية", "Moroccan Arabic", "摩洛哥阿拉伯语", "摩洛哥阿拉伯语", listOf("ary_Arab")),
        Language("gu", "ગુજરાતી", "Gujarati", "古吉拉特语", "古吉拉特语", listOf("guj_Gujr")),
        Language("be", "Беларуская", "Belarusian", "白俄罗斯语", "白俄罗斯语", listOf("bel_Cyrl")),
        Language("af", "Afrikaans", "Afrikaans", "南非荷兰语", "南非荷兰语", listOf("afr_Latn")),
        Language("hy", "Հայերեն", "Armenian", "亚美尼亚语", "亚美尼亚语", listOf("hye_Armn")),
        Language("mn", "Монгол", "Mongolian", "蒙古语", "蒙古语", listOf("khk_Cyrl")),
        Language("km", "ខ្មែរ", "Khmer", "高棉语", "高棉语", listOf("khm_Khmr")),
        Language("eu", "Euskara", "Basque", "巴斯克语", "巴斯克语", listOf("eus_Latn")),
        Language("my", "မြန်မာ", "Burmese", "缅甸语", "缅甸语", listOf("mya_Mymr")),
        Language("la", "Latina", "Latin", "拉丁语", "拉丁语", listOf("lat_Latn")),
        Language("uz-Cyrl", "Ўзбекча (кирилл)", "Uzbek (Cyrillic)", "乌兹别克语（西里尔字母）", "乌兹别克语（西里尔字母）", listOf("uzn_Cyrl")),
        Language("te", "తెలుగు", "Telugu", "泰卢固语", "泰卢固语", listOf("tel_Telu")),
        Language("or", "ଓଡ଼ିଆ", "Odia", "奥里亚语", "奥里亚语", listOf("ory_Orya")),
        Language("nn", "Norsk nynorsk", "Norwegian Nynorsk", "新挪威语", "新挪威语", listOf("nno_Latn")),
        Language("uz", "Oʻzbekcha (lotin)", "Uzbek (Latin)", "乌兹别克语（拉丁字母）", "乌兹别克语（拉丁字母）", listOf("uzn_Latn")),
        Language("sw", "Kiswahili", "Swahili", "斯瓦希里语", "斯瓦希里语", listOf("swh_Latn")),
        Language("si", "සිංහල", "Sinhala", "僧伽罗语", "僧伽罗语", listOf("sin_Sinh")),
        Language("ky", "Кыргызча", "Kyrgyz", "吉尔吉斯语", "吉尔吉斯语", listOf("kir_Cyrl")),
        Language("so", "Soomaali", "Somali", "索马里语", "索马里语", listOf("som_Latn")),
        Language("pa", "ਪੰਜਾਬੀ", "Punjabi", "旁遮普语", "旁遮普语", listOf("pan_Guru")),
        Language("arz", "مصرى", "Egyptian Arabic", "埃及阿拉伯语", "埃及阿拉伯语", listOf("arz_Arab")),
        Language("cy", "Cymraeg", "Welsh", "威尔士语", "威尔士语", listOf("cym_Latn")),
        Language("nrm", "Normaund", "Norman", "诺曼语", "诺曼语", listOf("nrm_Latn")),
        Language("ps", "پښتو", "Pashto", "普什图语", "普什图语", listOf("pbt_Arab")),
        Language("ga", "Gaeilge", "Irish", "爱尔兰语", "爱尔兰语", listOf("gle_Latn")),
        Language("sr-Latn", "Srpski (latinica)", "Serbian (Latin)", "塞尔维亚语（拉丁字母）", "塞尔维亚语（拉丁字母）", listOf("srp_Latn")),
        Language("ha", "Hausa", "Hausa", "豪萨语", "豪萨语", listOf("hau_Latn")),
        Language("ckb", "کوردیی ناوەندی", "Central Kurdish", "中库尔德语（索拉尼语）", "中库尔德语", listOf("ckb_Arab")),
        Language("mt", "Malti", "Maltese", "马耳他语", "马耳他语", listOf("mlt_Latn")),
        Language("yue", "粵語", "Cantonese", "粤语", "粤语", listOf("yue_Hani", "yue_Hant")),
        Language("tg", "Тоҷикӣ", "Tajik", "塔吉克语", "塔吉克语", listOf("tgk_Cyrl")),
        Language("kmr", "Kurmancî", "Northern Kurdish", "北库尔德语（库尔曼吉语）", "北库尔德语", listOf("kmr_Latn")),
        Language("bew", "Betawi", "Betawi", "巴达维语", "巴达维语", listOf("bew_Latn")),
        Language("am", "አማርኛ", "Amharic", "阿姆哈拉语", "阿姆哈拉语", listOf("amh_Ethi")),
        Language("lo", "ລາວ", "Lao", "老挝语", "老挝语", listOf("lao_Laoo")),
        Language("lb", "Lëtzebuergesch", "Luxembourgish", "卢森堡语", "卢森堡语", listOf("ltz_Latn")),
        Language("fy", "Frysk", "Frisian", "弗里西语", "弗里西语", listOf("fry_Latn")),
        Language("dv", "ދިވެހި", "Dhivehi", "迪维希语", "迪维希语", listOf("div_Thaa")),
        Language("eo", "Esperanto", "Esperanto", "世界语", "世界语", listOf("epo_Latn")),
        Language("rw", "Kinyarwanda", "Kinyarwanda", "卢旺达语", "卢旺达语", listOf("kin_Latn")),
        Language("ars", "العربية النجدية", "Najdi Arabic", "纳季德阿拉伯语", "纳季德阿拉伯语", listOf("ars_Arab")),
        Language("fo", "Føroyskt", "Faroese", "法罗语", "法罗语", listOf("fao_Latn")),
        Language("mg", "Malagasy", "Malagasy", "马达加斯加语", "马达加斯加语", listOf("plt_Latn")),
        Language("as", "অসমীয়া", "Assamese", "阿萨姆语", "阿萨姆语", listOf("asm_Beng")),
        Language("sd", "سنڌي", "Sindhi", "信德语", "信德语", listOf("snd_Arab")),
        Language("xh", "isiXhosa", "Xhosa", "科萨语", "科萨语", listOf("xho_Latn")),
        Language("tk", "Türkmençe", "Turkmen", "土库曼语", "土库曼语", listOf("tuk_Latn")),
        Language("ht", "Kreyòl ayisyen", "Haitian Creole", "海地克里奥尔语", "海地克里奥尔语", listOf("hat_Latn")),
        Language("gd", "Gàidhlig", "Scottish Gaelic", "苏格兰盖尔语", "苏格兰盖尔语", listOf("gla_Latn")),
        Language("ceb", "Cebuano", "Cebuano", "宿务语", "宿务语", listOf("ceb_Latn")),
        Language("yi", "ייִדיש", "Yiddish", "意第绪语", "意第绪语", listOf("ydd_Hebr")),
        Language("jv", "Basa Jawa", "Javanese", "爪哇语", "爪哇语", listOf("jav_Latn")),
        Language("ba", "Башҡортса", "Bashkir", "巴什基尔语", "巴什基尔语", listOf("bak_Cyrl")),
        Language("pap", "Papiamentu", "Papiamento", "帕皮阿门托语", "帕皮阿门托语", listOf("pap_Latn")),
        Language("mi", "Te Reo Māori", "Māori", "毛利语", "毛利语", listOf("mri_Latn")),
        Language("ug", "ئۇيغۇرچە", "Uyghur", "维吾尔语", "维吾尔语", listOf("uig_Arab")),
        Language("tt", "Татарча", "Tatar", "鞑靼语", "鞑靼语", listOf("tat_Cyrl")),
        Language("bo", "བོད་སྐད་", "Tibetan", "藏语", "藏语", listOf("bod_Tibt")),
        Language("mww", "Hmoob Dawb", "White Hmong", "白苗语", "白苗语", listOf("mww_Latn")),
        Language("hyw", "Արեւմտահայերէն", "Western Armenian", "西亚美尼亚语", "西亚美尼亚语", listOf("hyw_Armn")),
        Language("yo", "Yorùbá", "Yoruba", "约鲁巴语", "约鲁巴语", listOf("yor_Latn")),
        Language("zu", "isiZulu", "Zulu", "祖鲁语", "祖鲁语", listOf("zul_Latn")),
        Language("sdh", "کوردی خوارگ", "Southern Kurdish", "南库尔德语", "南库尔德语", listOf("sdh_Arab")),
        Language("sm", "Gagana Samoa", "Samoan", "萨摩亚语", "萨摩亚语", listOf("smo_Latn")),
        Language("co", "Corsu", "Corsican", "科西嘉语", "科西嘉语", listOf("cos_Latn")),
        Language("hif", "Fiji Hindi", "Fiji Hindi", "斐济印地语", "斐济印地语", listOf("hif_Latn")),
        Language("su", "Basa Sunda", "Sundanese", "巽他语", "巽他语", listOf("sun_Latn")),
        Language("ny", "Chichewa", "Chichewa", "齐切瓦语", "齐切瓦语", listOf("nya_Latn")),
        Language("ig", "Igbo", "Igbo", "伊博语", "伊博语", listOf("ibo_Latn")),
        Language("haw", "ʻŌlelo Hawaiʻi", "Hawaiian", "夏威夷语", "夏威夷语", listOf("haw_Latn")),
        Language("st", "Sesotho", "Sesotho", "塞索托语", "塞索托语", listOf("sot_Latn")),
        Language("lus", "Mizo ṭawng", "Mizo", "米佐语", "米佐语", listOf("lus_Latn")),
        Language("sn", "chiShona", "Shona", "绍纳语", "绍纳语", listOf("sna_Latn")),
        Language("cv", "Чӑвашла", "Chuvash", "楚瓦什语", "楚瓦什语", listOf("chv_Cyrl")),
        Language("azb", "تۆرکجه", "South Azerbaijani", "南阿塞拜疆语", "南阿塞拜疆语", listOf("azb_Arab")),
        Language("rm", "Rumantsch", "Romansh", "罗曼什语", "罗曼什语", listOf("roh_Latn")),
        Language("rn", "Ikirundi", "Kirundi", "基隆迪语", "基隆迪语", listOf("run_Latn")),
        Language("hi-Latn", "Hindi (Latin)", "Hindi (Latin)", "印地语（拉丁字母）", "印地语（拉丁字母）", listOf("hin_Latn")),
        Language("sah", "Саха тыла", "Yakut", "雅库特语", "雅库特语", listOf("sah_Cyrl")),
        Language("ti", "ትግርኛ", "Tigrinya", "提格里尼亚语", "提格里尼亚语", listOf("tir_Ethi")),
        Language("ast", "Asturianu", "Asturian", "阿斯图里亚斯语", "阿斯图里亚斯语", listOf("ast_Latn")),
        Language("oc", "Occitan", "Occitan", "奥克语", "奥克语", listOf("oci_Latn")),
        Language("cnh", "Hakha Chin", "Hakha Chin", "哈卡钦语", "哈卡钦语", listOf("cnh_Latn")),
        Language("se", "Davvisámegiella", "Northern Sami", "北萨米语", "北萨米语", listOf("sme_Latn")),
        Language("nds", "Plattdüütsch", "Low German", "低地德语", "低地德语", listOf("nds_Latn")),
        Language("os", "Ирон", "Ossetian", "奥塞梯语", "奥塞梯语", listOf("oss_Cyrl")),
        Language("ur-Latn", "Urdu (Latin)", "Urdu (Latin)", "乌尔都语（拉丁字母）", "乌尔都语（拉丁字母）", listOf("urd_Latn")),
        Language("gsw", "Schwiizertüütsch", "Swiss German", "瑞士德语", "瑞士德语", listOf("gsw_Latn")),
        Language("anp", "अंगिका", "Angika", "安吉卡语", "安吉卡语", listOf("anp_Deva")),
        Language("apc", "شامي", "Levantine Arabic", "黎凡特阿拉伯语", "黎凡特阿拉伯语", listOf("apc_Arab")),
        Language("om", "Afaan Oromoo", "Oromo", "奥罗莫语", "奥罗莫语", listOf("gaz_Latn")),
        Language("nap", "Nnapulitano", "Neapolitan", "那不勒斯语", "那不勒斯语", listOf("nap_Latn")),
        Language("hsb", "Hornjoserbšćina", "Upper Sorbian", "上索布语", "上索布语", listOf("hsb_Latn")),
        Language("hil", "Hiligaynon", "Hiligaynon", "希利盖农语", "希利盖农语", listOf("hil_Latn")),
        Language("kl", "Kalaallisut", "Greenlandic", "格陵兰语", "格陵兰语", listOf("kal_Latn")),
    )

    private val byCodeOrAlias: Map<String, Language> = buildMap {
        for (lang in ALL) {
            put(lang.code.lowercase(), lang)
            for (alias in lang.paperCodes) {
                putIfAbsent(alias.lowercase(), lang)
            }
        }
        // Extra legacy aliases from earlier releases
        get("nb")?.let { putIfAbsent("no", it) }
        get("fil")?.let { putIfAbsent("tl", it) }
        get("sr-cyrl")?.let { putIfAbsent("sr", it) }
        get("zh-cn")?.let {
            putIfAbsent("zh", it)
            putIfAbsent("zh-hans", it)
        }
        get("zh-tw")?.let {
            putIfAbsent("zh-hk", it)
            putIfAbsent("zh-hant", it)
        }
    }

    fun byCode(code: String?): Language? {
        val norm = code?.trim()?.lowercase()?.takeIf { it.isNotEmpty() && it != AUTO } ?: return null
        return byCodeOrAlias[norm]
    }

    /** Case-insensitive match across native name, English name, Chinese name, code, and Appendix C codes. */
    fun matchesQuery(lang: Language, query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        if (lang.nativeName.lowercase().contains(q)) return true
        if (lang.englishName.lowercase().contains(q)) return true
        if (lang.chineseName.lowercase().contains(q)) return true
        if (lang.promptName.lowercase().contains(q)) return true
        if (lang.code.lowercase().contains(q)) return true
        return lang.paperCodes.any { it.lowercase().contains(q) }
    }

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
        "nl" to setOf("de", "het", "een", "en", "van", "is", "dat", "niet", "op", "te", "met", "voor", "zijn", "hallo", "dank", "hoe", "gaat", "maar", "ik", "je"),
        "tr" to setOf("ve", "bir", "bu", "da", "de", "için", "ile", "değil", "ne", "nasıl", "merhaba", "teşekkür", "çok", "ben", "sen", "var", "ama", "gibi", "daha", "mi"),
        "id" to setOf("dan", "yang", "di", "ke", "dari", "ini", "itu", "dengan", "untuk", "tidak", "ada", "halo", "terima", "kasih", "apa", "kabar", "saya", "kamu", "akan", "bisa"),
        "vi" to setOf("và", "là", "của", "có", "không", "được", "một", "những", "các", "người", "trong", "xin", "chào", "cảm", "ơn", "này", "cho", "với", "tôi", "bạn"),
        "pl" to setOf("i", "w", "na", "nie", "się", "jest", "do", "że", "z", "to", "jak", "dzień", "dobry", "dziękuję", "proszę", "czy", "ten", "ta", "ale", "co"),
        "sv" to setOf("och", "att", "det", "som", "en", "ett", "på", "är", "av", "för", "med", "inte", "jag", "du", "hej", "tack", "hur", "mår", "den", "till"),
        "da" to setOf("og", "at", "det", "som", "en", "et", "på", "er", "af", "for", "med", "ikke", "jeg", "du", "hej", "tak", "hvordan", "går", "den", "til"),
        "nb" to setOf("og", "at", "det", "som", "en", "et", "på", "er", "av", "for", "med", "ikke", "jeg", "du", "hei", "takk", "hvordan", "går", "den", "til"),
        "cs" to setOf("a", "je", "se", "na", "to", "že", "v", "z", "do", "jak", "ahoj", "děkuji", "prosím", "není", "jsem", "jsi", "ale", "co", "ten", "tak"),
        "ro" to setOf("și", "este", "în", "de", "la", "cu", "nu", "pe", "o", "un", "ce", "cum", "salut", "mulțumesc", "bună", "ziua", "pentru", "dar", "mai", "sunt"),
        "hu" to setOf("és", "a", "az", "hogy", "nem", "is", "egy", "van", "ez", "szia", "köszönöm", "vagy", "mit", "hogyan", "de", "még", "csak", "igen"),
        "fi" to setOf("ja", "on", "ei", "se", "että", "oli", "hän", "mutta", "kun", "niin", "hei", "kiitos", "mitä", "kuuluu", "olen", "sinä", "tämä", "myös"),
        "fil" to setOf("ang", "ng", "sa", "mga", "at", "ay", "na", "hindi", "kumusta", "salamat", "ako", "ikaw", "po", "ito", "para", "pero", "ba", "ko"),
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
        var georgian = 0
        var armenian = 0
        var ethiopic = 0
        var tibetan = 0
        var sinhala = 0
        var gujarati = 0
        var gurmukhi = 0
        var telugu = 0
        var kannada = 0
        var malayalam = 0
        var oriya = 0
        var thaana = 0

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
                c in 0x0A00..0x0A7F -> gurmukhi++
                c in 0x0A80..0x0AFF -> gujarati++
                c in 0x0B00..0x0B7F -> oriya++
                c in 0x0B80..0x0BFF -> tamil++
                c in 0x0C00..0x0C7F -> telugu++
                c in 0x0C80..0x0CFF -> kannada++
                c in 0x0D00..0x0D7F -> malayalam++
                c in 0x0D80..0x0DFF -> sinhala++
                c in 0x1000..0x109F -> myanmar++
                c in 0x1780..0x17FF -> khmer++
                c in 0x0E80..0x0EFF -> lao++
                c in 0x10A0..0x10FF -> georgian++
                c in 0x0530..0x058F -> armenian++
                c in 0x1200..0x137F -> ethiopic++
                c in 0x0F00..0x0FFF -> tibetan++
                c in 0x0780..0x07BF -> thaana++
                c in 0x0370..0x03FF -> greek++
                (c in 'A'.code..'Z'.code) || (c in 'a'.code..'z'.code) || c in 0x00C0..0x024F -> latin++
            }
        }

        if (kana > 0) return byCode("ja")
        if (hangul > 0) return byCode("ko")
        if (tibetan > 0) return byCode("bo")
        if (georgian > 0) return byCode("ka")
        if (armenian > 0) return byCode("hy")
        if (ethiopic > 0) return byCode("am")
        if (thaana > 0) return byCode("dv")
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
            return when {
                lower.any { it in "іїєґ" } -> byCode("uk")
                lower.any { it in "әғқңөұүһ" } -> byCode("kk")
                else -> byCode("ru")
            }
        }
        if (arabic > 0 && arabic >= latin) {
            val lower = raw.lowercase()
            return when {
                lower.any { it in "ئۇۈۆېڭ" } -> byCode("ug")
                lower.any { it in "ٹڈڑںےھ" } -> byCode("ur")
                lower.any { it in "پچژگ" } -> byCode("fa")
                else -> byCode("ar")
            }
        }
        if (hebrew > 0) return byCode("he")
        if (thai > 0) return byCode("th")
        if (devanagari > 0) return byCode("hi")
        if (bengali > 0) return byCode("bn")
        if (gurmukhi > 0) return byCode("pa")
        if (gujarati > 0) return byCode("gu")
        if (oriya > 0) return byCode("or")
        if (tamil > 0) return byCode("ta")
        if (telugu > 0) return byCode("te")
        if (kannada > 0) return byCode("kn")
        if (malayalam > 0) return byCode("ml")
        if (sinhala > 0) return byCode("si")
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
        bonus("nb", "æøå", 2)
        bonus("fi", "äö", 1)
        bonus("is", "ðþ", 4)

        val best = scores.maxByOrNull { it.value }
        if (best != null && best.value >= 2) return byCode(best.key)
        return byCode("en")
    }
}
