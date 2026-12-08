package com.yogi.akshar

/** One letter or number: how it looks, how it sounds, and a word that uses it. */
class Akshar(val ch: String, val roman: String, val word: String, val wordRoman: String, val meaning: String)

object Data {
    val vowels = listOf(
        Akshar("अ", "a", "अनार", "anaar", "pomegranate"),
        Akshar("आ", "aa", "आमा", "aama", "mother"),
        Akshar("इ", "i", "इनार", "inaar", "well"),
        Akshar("ई", "ee", "ईश्वर", "ishwar", "god"),
        Akshar("उ", "u", "उखु", "ukhu", "sugarcane"),
        Akshar("ऊ", "oo", "ऊन", "oon", "wool"),
        Akshar("ऋ", "ri", "ऋषि", "rishi", "sage"),
        Akshar("ए", "e", "एक", "ek", "one"),
        Akshar("ऐ", "ai", "ऐना", "aina", "mirror"),
        Akshar("ओ", "o", "ओखर", "okhar", "walnut"),
        Akshar("औ", "au", "औषधि", "aushadhi", "medicine"),
        Akshar("अं", "am", "अंगुर", "angur", "grapes"),
        Akshar("अः", "aha", "दुःख", "dukha", "sorrow")
    )

    val consonants = listOf(
        Akshar("क", "ka", "कलम", "kalam", "pen"),
        Akshar("ख", "kha", "खरायो", "kharayo", "rabbit"),
        Akshar("ग", "ga", "गाई", "gaai", "cow"),
        Akshar("घ", "gha", "घर", "ghar", "house"),
        Akshar("ङ", "nga", "रङ", "rang", "colour"),
        Akshar("च", "cha", "चरा", "chara", "bird"),
        Akshar("छ", "chha", "छाता", "chhata", "umbrella"),
        Akshar("ज", "ja", "जुत्ता", "jutta", "shoes"),
        Akshar("झ", "jha", "झोला", "jhola", "bag"),
        Akshar("ञ", "nya", "चञ्चल", "chanchal", "playful"),
        Akshar("ट", "ta", "टोपी", "topi", "cap"),
        Akshar("ठ", "tha", "ठेला", "thela", "cart"),
        Akshar("ड", "da", "डमरु", "damaru", "small drum"),
        Akshar("ढ", "dha", "ढोका", "dhoka", "door"),
        Akshar("ण", "na", "बाण", "baan", "arrow"),
        Akshar("त", "ta", "तरकारी", "tarkari", "vegetables"),
        Akshar("थ", "tha", "थाल", "thaal", "plate"),
        Akshar("द", "da", "दाँत", "daant", "tooth"),
        Akshar("ध", "dha", "धान", "dhaan", "rice plant"),
        Akshar("न", "na", "नदी", "nadi", "river"),
        Akshar("प", "pa", "पानी", "paani", "water"),
        Akshar("फ", "pha", "फूल", "phool", "flower"),
        Akshar("ब", "ba", "बाख्रा", "bakhra", "goat"),
        Akshar("भ", "bha", "भालु", "bhalu", "bear"),
        Akshar("म", "ma", "माछा", "machha", "fish"),
        Akshar("य", "ya", "यात्रा", "yatra", "journey"),
        Akshar("र", "ra", "रुख", "rukh", "tree"),
        Akshar("ल", "la", "लौका", "lauka", "bottle gourd"),
        Akshar("व", "wa", "वन", "wan", "forest"),
        Akshar("श", "sha", "शंख", "shankha", "conch"),
        Akshar("ष", "sha", "षट्कोण", "shatkon", "hexagon"),
        Akshar("स", "sa", "सूर्य", "surya", "sun"),
        Akshar("ह", "ha", "हात्ती", "hatti", "elephant"),
        Akshar("क्ष", "kshya", "क्षेत्र", "kshetra", "area"),
        Akshar("त्र", "tra", "त्रिशूल", "trishul", "trident"),
        Akshar("ज्ञ", "gya", "ज्ञान", "gyan", "knowledge")
    )

    val numbers = listOf(
        Akshar("०", "0", "शून्य", "shunya", "zero"),
        Akshar("१", "1", "एक", "ek", "one"),
        Akshar("२", "2", "दुई", "dui", "two"),
        Akshar("३", "3", "तीन", "teen", "three"),
        Akshar("४", "4", "चार", "chaar", "four"),
        Akshar("५", "5", "पाँच", "paanch", "five"),
        Akshar("६", "6", "छ", "chha", "six"),
        Akshar("७", "7", "सात", "saat", "seven"),
        Akshar("८", "8", "आठ", "aath", "eight"),
        Akshar("९", "9", "नौ", "nau", "nine"),
        Akshar("१०", "10", "दश", "dash", "ten")
    )
}
