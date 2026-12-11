// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import com.moneytrack.expense.domain.model.PaymentMethod
import java.util.Calendar

/**
 * Voice words in Spanish, French, German, Portuguese, Russian, Arabic, Chinese, Japanese, Korean and Turkish.
 * A word that ends in "*" is a stem that takes any short ending ("yemek*" also matches "yemeğe").
 */
internal object WorldLanguageWords {

    val categories: Map<String, List<String>> = mapOf(
        "food" to listOf(
            "comida", "almuerzo", "cena", "desayuno", "café", "restaurante", "supermercado", "mercado",
            "nourriture", "repas", "déjeuner", "dîner", "courses", "épicerie",
            "essen", "mittagessen", "abendessen", "frühstück", "kaffee", "lebensmittel",
            "almoço", "jantar", "café da manhã", "lanche",
            "еда", "еду", "еды", "обед*", "ужин*", "завтрак*", "кофе", "чай", "продукт*", "ресторан*", "кафе",
            "طعام", "أكل", "اكل", "غداء", "عشاء", "فطور", "قهوة", "شاي", "مطعم", "بقالة",
            "吃饭", "午饭", "晚饭", "早饭", "早餐", "午餐", "晚餐", "饭", "咖啡", "茶", "外卖", "餐厅", "超市", "买菜",
            "ご飯", "ごはん", "ランチ", "夕食", "朝食", "昼食", "食事", "食費", "コーヒー", "お茶", "カフェ", "レストラン",
            "スーパー",
            "식비", "점심", "저녁", "아침", "밥", "커피", "식당", "음식", "배달", "마트",
            "yemek*", "yemeğ*", "kahvaltı*", "kahve*", "çay*", "restoran*", "market*",
        ),
        "transport" to listOf(
            "autobús", "gasolina", "tren", "transporte",
            "essence", "autobus", "métro", "transports",
            "benzin", "tanken", "bahn", "zug", "u bahn", "fahrkarte",
            "ônibus", "metrô", "trem", "táxi", "combustível",
            "такси", "автобус*", "метро", "бензин*", "поезд*", "транспорт*",
            "تاكسي", "أوبر", "حافلة", "باص", "مترو", "بنزين", "قطار", "مواصلات",
            "打车", "出租车", "地铁", "公交", "汽油", "加油", "火车", "高铁", "滴滴", "交通",
            "タクシー", "電車", "バス", "地下鉄", "ガソリン", "交通費", "新幹線",
            "택시", "버스", "지하철", "주유", "기름값", "기차", "교통",
            "taksi*", "otobüs*", "benzin*", "ulaşım*", "yakıt*",
        ),
        "shopping" to listOf(
            "compras", "ropa", "zapatos", "tienda",
            "vêtements", "chaussures", "achats",
            "kleidung", "schuhe", "einkaufen",
            "roupa", "roupas", "sapatos",
            "покупк*", "одежд*", "обув*", "шопинг*",
            "تسوق", "ملابس", "أحذية", "حذاء",
            "购物", "衣服", "鞋", "淘宝", "京东",
            "買い物", "服", "靴", "ショッピング",
            "쇼핑", "옷", "신발",
            "alışveriş*", "kıyafet*", "ayakkabı*",
        ),
        "bills" to listOf(
            "factura", "luz", "electricidad", "recarga",
            "facture", "électricité",
            "rechnung", "strom", "aufladen",
            "conta de luz", "energia",
            "счет*", "счёт*", "электричеств*", "интернет*",
            "فاتورة", "كهرباء", "شحن",
            "电费", "水费", "话费", "账单", "充值", "网费",
            "電気代", "水道代", "ガス代", "携帯代", "請求書",
            "전기요금", "요금", "공과금", "통신비", "충전",
            "fatura*", "elektrik*",
        ),
        "rent" to listOf(
            "alquiler", "renta", "arriendo", "loyer", "miete", "aluguel", "aluguer", "аренд*", "квартплат*", "إيجار",
            "ايجار", "房租", "租金", "家賃", "월세", "집세", "kira*",
        ),
        "health" to listOf(
            "medicina", "medicamento", "medicamentos", "médico", "farmacia",
            "médicament", "médicaments", "médecin", "pharmacie", "hôpital",
            "medikamente", "medizin", "arzt", "apotheke", "krankenhaus",
            "remédio", "remédios", "farmácia",
            "лекарств*", "врач*", "аптек*", "больниц*",
            "دواء", "أدوية", "طبيب", "دكتور", "صيدلية", "مستشفى",
            "药", "医生", "医院", "看病",
            "薬", "病院", "医者", "薬局",
            "약국", "약값", "병원", "의사",
            "ilaç*", "doktor*", "eczane*", "hastane*",
        ),
        "entertainment" to listOf(
            "cine", "película", "concierto", "cinéma", "kino", "konzert", "filme", "show",
            "кино", "фильм*", "концерт*", "سينما", "فيلم", "حفلة", "电影", "演唱会", "映画", "コンサート",
            "영화", "콘서트", "sinema*", "konser*",
        ),
        "education" to listOf(
            "escuela", "colegio", "libro", "libros", "matrícula", "curso",
            "école", "livre", "livres", "cours",
            "schule", "buch", "bücher", "kurs", "nachhilfe",
            "escola", "livro", "mensalidade",
            "школ*", "книг*", "курс*", "учеб*",
            "مدرسة", "كتاب", "كتب", "دورة", "رسوم",
            "学费", "书", "课", "培训", "学校",
            "学費", "本代", "授業", "塾", "学校",
            "학원", "학비", "책", "수업", "학교",
            "okul*", "kitap*", "harç*",
        ),
        "subscription" to listOf(
            "suscripción", "abonnement", "abo", "assinatura", "подписк*", "اشتراك", "订阅", "会员", "サブスク",
            "定期購読", "구독", "abonelik*", "üyelik*",
        ),
    )

    val payments: Map<PaymentMethod, List<String>> = mapOf(
        PaymentMethod.CARD to listOf(
            "tarjeta", "carte", "karte", "kreditkarte", "cartão", "cartao", "карта", "картой", "карту",
            "بطاقة", "كارت", "刷卡", "信用卡", "银行卡", "カード", "카드", "kart*",
        ),
        PaymentMethod.CASH to listOf(
            "efectivo", "espèces", "liquide", "bargeld", "bar bezahlt", "dinheiro", "наличн*", "نقدا", "نقدي", "كاش",
            "现金", "現金", "현금", "nakit*",
        ),
    )

    val twoDaysBack: List<String> = listOf(
        "anteayer", "antier", "avant hier", "vorgestern", "anteontem", "позавчера", "أول أمس", "اول امس", "前天",
        "一昨日", "おととい", "그저께", "그제", "evvelsi gün", "önceki gün",
    )

    val oneDayBack: List<String> = listOf(
        "ayer", "hier", "gestern", "ontem", "вчера", "أمس", "امس", "البارحة", "昨天", "昨日", "きのう", "어제",
        "dün",
    )

    val weekdays: Map<Int, List<String>> = mapOf(
        Calendar.MONDAY to listOf(
            "lunes", "lundi", "montag", "segunda feira", "понедельник*", "الاثنين", "星期一", "周一", "月曜", "월요일",
            "pazartesi*",
        ),
        Calendar.TUESDAY to listOf(
            "martes", "mardi", "dienstag", "terça", "вторник*", "الثلاثاء", "星期二", "周二", "火曜", "화요일", "salı*",
        ),
        Calendar.WEDNESDAY to listOf(
            "miércoles", "mercredi", "mittwoch", "quarta", "среда", "среду", "الأربعاء", "星期三", "周三", "水曜",
            "수요일", "çarşamba*",
        ),
        Calendar.THURSDAY to listOf(
            "jueves", "jeudi", "donnerstag", "quinta", "четверг*", "الخميس", "星期四", "周四", "木曜", "목요일",
            "perşembe*",
        ),
        Calendar.FRIDAY to listOf(
            "viernes", "vendredi", "freitag", "sexta", "пятниц*", "الجمعة", "星期五", "周五", "金曜", "금요일", "cuma",
        ),
        Calendar.SATURDAY to listOf(
            "sábado", "samedi", "samstag", "sonnabend", "суббот*", "السبت", "星期六", "周六", "土曜", "토요일",
            "cumartesi*",
        ),
        Calendar.SUNDAY to listOf(
            "domingo", "dimanche", "sonntag", "воскресень*", "الأحد", "星期日", "星期天", "周日", "日曜", "일요일",
            "pazar",
        ),
    )
}
