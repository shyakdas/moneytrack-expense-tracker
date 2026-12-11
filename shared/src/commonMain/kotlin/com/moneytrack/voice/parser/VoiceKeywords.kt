// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import com.moneytrack.expense.domain.model.PaymentMethod

/**
 * Words that point to a category, a payment method or a day. English, Hindi (in both scripts), Bengali and
 * Kannada are listed here, and the other Indian and world languages are merged in from [IndianLanguageWords]
 * and [WorldLanguageWords]. Category keys are the app's default category names; a renamed or custom category
 * still matches by its own name.
 */
internal object VoiceKeywords {
    val categorySynonyms: Map<String, List<String>> by lazy {
        baseCategorySynonyms.mapValues { (key, words) ->
            words + IndianLanguageWords.categories[key].orEmpty() + WorldLanguageWords.categories[key].orEmpty()
        }
    }

    /** Checked in order, so the named apps win over the plain word UPI. */
    val paymentMethods: List<Pair<PaymentMethod, List<String>>> by lazy {
        basePaymentMethods.map { (method, words) ->
            method to words + IndianLanguageWords.payments[method].orEmpty() +
                WorldLanguageWords.payments[method].orEmpty()
        }
    }

    /** How many days back a word points to. Phrases for two days back come first, so they win. */
    val relativeDays: List<Pair<String, Int>> by lazy {
        val twoDays =
            baseRelativeDays.filter { it.second == 2 } +
                (IndianLanguageWords.twoDaysBack + WorldLanguageWords.twoDaysBack).map { it to 2 }
        val oneDay =
            baseRelativeDays.filter { it.second == 1 } +
                (IndianLanguageWords.oneDayBack + WorldLanguageWords.oneDayBack).map { it to 1 }
        twoDays + oneDay
    }

    val weekdays: List<Pair<Int, List<String>>> by lazy {
        baseWeekdays.map { (day, words) ->
            day to words + IndianLanguageWords.weekdays[day].orEmpty() + WorldLanguageWords.weekdays[day].orEmpty()
        }
    }

    private val baseCategorySynonyms: Map<String, List<String>> =
        mapOf(
            "food" to
                listOf(
                    "food",
                    "lunch",
                    "dinner",
                    "breakfast",
                    "snack",
                    "tea",
                    "chai",
                    "coffee",
                    "swiggy",
                    "zomato",
                    "restaurant",
                    "hotel",
                    "groceries",
                    "grocery",
                    "biryani",
                    "pizza",
                    "burger",
                    "khana",
                    "nashta",
                    "खाना",
                    "खाने",
                    "नाश्ता",
                    "चाय",
                    "कॉफी",
                    "लंच",
                    "डिनर",
                    "किराना",
                    "राशन",
                    "খাবার",
                    "চা",
                    "কফি",
                    "জলখাবার",
                    "লাঞ্চ",
                    "ডিনার",
                    "বাজার",
                    "রেস্টুরেন্ট",
                    "ಊಟ",
                    "ತಿಂಡಿ",
                    "ಚಹಾ",
                    "ಟೀ",
                    "ಕಾಫಿ",
                    "ಲಂಚ್",
                    "ಡಿನ್ನರ್",
                    "ಹೋಟೆಲ್",
                    "ದಿನಸಿ",
                ),
            "transport" to
                listOf(
                    "transport",
                    "uber",
                    "ola",
                    "rapido",
                    "auto",
                    "cab",
                    "taxi",
                    "bus",
                    "metro",
                    "train",
                    "petrol",
                    "diesel",
                    "fuel",
                    "parking",
                    "flight",
                    "toll",
                    "ऑटो",
                    "टैक्सी",
                    "बस",
                    "मेट्रो",
                    "पेट्रोल",
                    "ट्रेन",
                    "उबर",
                    "ओला",
                    "অটো",
                    "ট্যাক্সি",
                    "বাস",
                    "মেট্রো",
                    "পেট্রোল",
                    "ট্রেন",
                    "উবের",
                    "ওলা",
                    "ಆಟೋ",
                    "ಬಸ್",
                    "ಮೆಟ್ರೋ",
                    "ಪೆಟ್ರೋಲ್",
                    "ಟ್ಯಾಕ್ಸಿ",
                    "ರೈಲು",
                    "ಉಬರ್",
                    "ಓಲಾ",
                ),
            "shopping" to
                listOf(
                    "shopping",
                    "amazon",
                    "flipkart",
                    "myntra",
                    "clothes",
                    "shoes",
                    "shirt",
                    "dress",
                    "खरीदारी",
                    "शॉपिंग",
                    "कपड़े",
                    "जूते",
                    "কেনাকাটা",
                    "শপিং",
                    "জামা",
                    "জুতো",
                    "ಶಾಪಿಂಗ್",
                    "ಬಟ್ಟೆ",
                    "ಶೂ",
                ),
            "bills" to
                listOf(
                    "bill",
                    "electricity",
                    "recharge",
                    "wifi",
                    "internet",
                    "broadband",
                    "gas",
                    "बिल",
                    "बिजली",
                    "रिचार्ज",
                    "বিল",
                    "বিদ্যুৎ",
                    "রিচার্জ",
                    "ಬಿಲ್",
                    "ವಿದ್ಯುತ್",
                    "ಕರೆಂಟ್",
                    "ರೀಚಾರ್ಜ್",
                ),
            "rent" to listOf("rent", "kiraya", "किराया", "ভাড়া", "ಬಾಡಿಗೆ"),
            "health" to
                listOf(
                    "health",
                    "medicine",
                    "doctor",
                    "hospital",
                    "pharmacy",
                    "chemist",
                    "medical",
                    "gym",
                    "दवा",
                    "दवाई",
                    "डॉक्टर",
                    "अस्पताल",
                    "ওষুধ",
                    "ডাক্তার",
                    "হাসপাতাল",
                    "ಔಷಧಿ",
                    "ಮಾತ್ರೆ",
                    "ಡಾಕ್ಟರ್",
                    "ಆಸ್ಪತ್ರೆ",
                ),
            "entertainment" to
                listOf(
                    "entertainment",
                    "movie",
                    "cinema",
                    "film",
                    "concert",
                    "फिल्म",
                    "मूवी",
                    "सिनेमा",
                    "সিনেমা",
                    "মুভি",
                    "ಸಿನಿಮಾ",
                    "ಮೂವಿ",
                ),
            "education" to
                listOf(
                    "education",
                    "school",
                    "college",
                    "tuition",
                    "course",
                    "book",
                    "fees",
                    "exam",
                    "स्कूल",
                    "किताब",
                    "ट्यूशन",
                    "फीस",
                    "স্কুল",
                    "বই",
                    "টিউশন",
                    "ಶಾಲೆ",
                    "ಪುಸ್ತಕ",
                    "ಟ್ಯೂಷನ್",
                    "ಫೀಸ್",
                ),
            "subscription" to
                listOf(
                    "subscription",
                    "netflix",
                    "prime",
                    "hotstar",
                    "spotify",
                    "youtube",
                    "सब्सक्रिप्शन",
                    "সাবস্ক্রিপশন",
                    "ಚಂದಾ",
                ),
        )

    private val basePaymentMethods: List<Pair<PaymentMethod, List<String>>> =
        listOf(
            PaymentMethod.GPAY to
                listOf(
                    "gpay",
                    "g pay",
                    "google pay",
                    "googlepay",
                    "जीपे",
                    "गूगल पे",
                    "গুগল পে",
                    "জিপে",
                    "ಗೂಗಲ್ ಪೇ",
                    "ಜಿಪೇ",
                ),
            PaymentMethod.PHONEPE to
                listOf(
                    "phonepe",
                    "phone pe",
                    "phonepay",
                    "phone pay",
                    "फोनपे",
                    "फ़ोनपे",
                    "फोन पे",
                    "ফোনপে",
                    "ফোন পে",
                    "ಫೋನ್ಪೇ",
                    "ಫೋನ್ ಪೇ",
                ),
            PaymentMethod.PAYTM to listOf("paytm", "pay tm", "पेटीएम", "পেটিএম", "ಪೇಟಿಎಂ"),
            PaymentMethod.CARD to
                listOf(
                    "card",
                    "credit card",
                    "debit card",
                    "कार्ड",
                    "কার্ড",
                    "ಕಾರ್ಡ್",
                ),
            PaymentMethod.CASH to
                listOf(
                    "cash",
                    "nakad",
                    "naqad",
                    "नकद",
                    "नक़द",
                    "कैश",
                    "ক্যাশ",
                    "নগদ",
                    "ನಗದು",
                    "ಕ್ಯಾಶ್",
                ),
            PaymentMethod.UPI to listOf("upi", "यूपीआई", "ইউপিআই", "ಯುಪಿಐ"),
        )

    private val baseRelativeDays: List<Pair<String, Int>> =
        listOf(
            "day before yesterday" to 2,
            "parso" to 2,
            "parson" to 2,
            "परसों" to 2,
            "পরশু" to 2,
            "ಮೊನ್ನೆ" to 2,
            "yesterday" to 1,
            "kal" to 1,
            "कल" to 1,
            "গতকাল" to 1,
            "কাল" to 1,
            "ನಿನ್ನೆ" to 1,
        )

    private val baseWeekdays: List<Pair<Int, List<String>>> =
        listOf(
            Weekday.MONDAY to listOf("monday", "somvar", "सोमवार", "সোমবার", "ಸೋಮವಾರ"),
            Weekday.TUESDAY to listOf("tuesday", "mangalvar", "मंगलवार", "মঙ্গলবার", "ಮಂಗಳವಾರ"),
            Weekday.WEDNESDAY to listOf("wednesday", "budhvar", "बुधवार", "বুধবার", "ಬುಧವಾರ"),
            Weekday.THURSDAY to listOf("thursday", "guruvar", "गुरुवार", "বৃহস্পতিবার", "ಗುರುವಾರ"),
            Weekday.FRIDAY to listOf("friday", "shukravar", "शुक्रवार", "শুক্রবার", "ಶುಕ್ರವಾರ"),
            Weekday.SATURDAY to listOf("saturday", "shanivar", "शनिवार", "শনিবার", "ಶನಿವಾರ"),
            Weekday.SUNDAY to listOf("sunday", "ravivar", "रविवार", "রবিবার", "ಭಾನುವಾರ"),
        )
}
