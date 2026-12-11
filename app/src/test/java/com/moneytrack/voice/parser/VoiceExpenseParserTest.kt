// Copyright (c) 2026 shyakdas

package com.moneytrack.voice.parser

import com.moneytrack.expense.domain.model.PaymentMethod
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceExpenseParserTest {

    private val timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val parser = VoiceExpenseParser(timeZone)
    private val categories = listOf(
        "Food", "Transport", "Shopping", "Bills", "Rent", "Health",
        "Entertainment", "Education", "Subscription", "Others",
    )

    // Thursday, 10 December 2026, 14:30 in India.
    private val now: Long = Calendar.getInstance(timeZone).apply {
        clear()
        set(2026, Calendar.DECEMBER, 10, 14, 30)
    }.timeInMillis

    private fun parse(text: String, names: List<String> = categories) = parser.parse(text, names, now)

    private fun daysBefore(epochMillis: Long): Int {
        val millisPerDay = 24L * 60 * 60 * 1000
        return ((now - epochMillis) / millisPerDay).toInt()
    }

    @Test
    fun english_amountCategoryAndPaymentMethod() {
        val draft = parse("spent 250 on lunch via GPay")
        assertEquals(250.0, draft.amount!!, 0.0)
        assertEquals("Food", draft.categoryName)
        assertEquals(PaymentMethod.GPAY, draft.paymentMethod)
        assertEquals(VoiceLanguage.ENGLISH, draft.language)
        assertEquals("spent 250 on lunch via GPay", draft.note)
        assertFalse(draft.dateWasSpoken)
        assertEquals(now, draft.occurredAtEpochMillis)
        assertFalse(draft.isAmountUncertain)
    }

    @Test
    fun english_shortThousands() {
        assertEquals(1500.0, parse("spent 1.5k on shoes").amount!!, 0.0)
        assertEquals("Shopping", parse("spent 1.5k on shoes").categoryName)
    }

    @Test
    fun english_rupeeSymbolAndSeparators() {
        val draft = parse("paid ₹1,299 for electricity bill by card")
        assertEquals(1299.0, draft.amount!!, 0.0)
        assertEquals("Bills", draft.categoryName)
        assertEquals(PaymentMethod.CARD, draft.paymentMethod)
    }

    @Test
    fun english_spokenNumbers() {
        assertEquals(250.0, parse("two fifty for coffee").amount!!, 0.0)
        assertEquals(25.0, parse("twenty five for tea").amount!!, 0.0)
        assertEquals(550.0, parse("five hundred fifty on uber").amount!!, 0.0)
        assertEquals(200_000.0, parse("2 lakh rent").amount!!, 0.0)
        assertTrue(parse("two fifty for coffee").isAmountUncertain)
    }

    @Test
    fun english_yesterdayAndDayBefore() {
        val yesterday = parse("yesterday 300 petrol cash")
        assertTrue(yesterday.dateWasSpoken)
        assertEquals(1, daysBefore(yesterday.occurredAtEpochMillis))
        assertEquals("Transport", yesterday.categoryName)
        assertEquals(PaymentMethod.CASH, yesterday.paymentMethod)
        assertEquals(2, daysBefore(parse("day before yesterday 90 auto").occurredAtEpochMillis))
    }

    @Test
    fun english_lastWeekday() {
        // Today is Thursday, so last Sunday is 4 days back and "thursday" means a week ago.
        assertEquals(4, daysBefore(parse("last sunday 500 movie").occurredAtEpochMillis))
        assertEquals(7, daysBefore(parse("thursday 120 metro").occurredAtEpochMillis))
    }

    @Test
    fun english_dateAndTimeNumbersAreNotTheAmount() {
        assertEquals(400.0, parse("on 5th paid 400 for medicine").amount!!, 0.0)
        assertEquals(60.0, parse("at 3 pm chai 60 rupees").amount!!, 0.0)
    }

    @Test
    fun english_currencyWordWinsWhenThereAreTwoNumbers() {
        val draft = parse("2 coffees for 180 rupees")
        assertEquals(180.0, draft.amount!!, 0.0)
        assertTrue(draft.isAmountUncertain)
    }

    @Test
    fun english_wordBoundaries() {
        assertEquals(PaymentMethod.CARD, parse("100 by card").paymentMethod)
        assertNull(parse("150 for a cardigan").paymentMethod)
    }

    @Test
    fun customCategory_matchesByOwnName() {
        val draft = parse("spent 800 on pet food for Bruno", categories + "Pet care" + "Bruno")
        assertEquals("Bruno", draft.categoryName)
    }

    @Test
    fun noAmount_leavesFieldsEmpty() {
        val draft = parse("bought something nice")
        assertNull(draft.amount)
        assertNull(draft.categoryName)
        assertNull(draft.paymentMethod)
    }

    @Test
    fun hinglish_inEnglishLetters() {
        val draft = parse("kal 200 ka khana PhonePe se")
        assertEquals(200.0, draft.amount!!, 0.0)
        assertEquals("Food", draft.categoryName)
        assertEquals(PaymentMethod.PHONEPE, draft.paymentMethod)
        assertEquals(1, daysBefore(draft.occurredAtEpochMillis))
    }

    @Test
    fun hinglish_dhaiSau() {
        assertEquals(250.0, parse("dhai sau ka petrol").amount!!, 0.0)
        assertEquals(1500.0, parse("dedh hazaar shopping").amount!!, 0.0)
    }

    @Test
    fun hindi_devanagari() {
        val draft = parse("कल खाने पर 250 रुपये गूगल पे से")
        assertEquals(250.0, draft.amount!!, 0.0)
        assertEquals("Food", draft.categoryName)
        assertEquals(PaymentMethod.GPAY, draft.paymentMethod)
        assertEquals(VoiceLanguage.HINDI, draft.language)
        assertEquals(1, daysBefore(draft.occurredAtEpochMillis))
    }

    @Test
    fun hindi_devanagariDigitsAndWords() {
        assertEquals(450.0, parse("दवाई ४५० रुपये नकद").amount!!, 0.0)
        assertEquals(PaymentMethod.CASH, parse("दवाई ४५० रुपये नकद").paymentMethod)
        assertEquals("Health", parse("दवाई ४५० रुपये नकद").categoryName)
        assertEquals(500.0, parse("पांच सौ रुपये बिजली बिल").amount!!, 0.0)
        assertEquals("Bills", parse("पांच सौ रुपये बिजली बिल").categoryName)
    }

    @Test
    fun hindi_bilkulIsNotABill() {
        assertNull(parse("बिलकुल 100 रुपये").categoryName)
    }

    @Test
    fun bengali_script() {
        val draft = parse("গতকাল দুপুরের খাবারে ৩২০ টাকা গুগল পে দিয়ে")
        assertEquals(320.0, draft.amount!!, 0.0)
        assertEquals("Food", draft.categoryName)
        assertEquals(PaymentMethod.GPAY, draft.paymentMethod)
        assertEquals(VoiceLanguage.BENGALI, draft.language)
        assertEquals(1, daysBefore(draft.occurredAtEpochMillis))
    }

    @Test
    fun bengali_wordsAndMorningIsNotYesterday() {
        val draft = parse("আজ সকালে অটো ভাড়া দুশো টাকা ক্যাশ")
        assertEquals(200.0, draft.amount!!, 0.0)
        assertEquals(PaymentMethod.CASH, draft.paymentMethod)
        assertFalse(draft.dateWasSpoken)
    }

    @Test
    fun bengali_thousands() {
        assertEquals("Rent", parse("বাড়ি ভাড়া ১৫০০০").categoryName)
        assertEquals(12000.0, parse("ভাড়া ১২০০০ টাকা").amount!!, 0.0)
        assertEquals(2500.0, parse("আড়াই হাজার টাকা কেনাকাটা").amount!!, 0.0)
    }

    @Test
    fun kannada_script() {
        val draft = parse("ನಿನ್ನೆ ಊಟಕ್ಕೆ ೨೫೦ ರೂಪಾಯಿ ಫೋನ್ಪೇ")
        assertEquals(250.0, draft.amount!!, 0.0)
        assertEquals("Food", draft.categoryName)
        assertEquals(PaymentMethod.PHONEPE, draft.paymentMethod)
        assertEquals(VoiceLanguage.KANNADA, draft.language)
        assertEquals(1, daysBefore(draft.occurredAtEpochMillis))
    }

    @Test
    fun kannada_words() {
        val draft = parse("ಆಟೋಗೆ ಐನೂರು ರೂಪಾಯಿ ನಗದು")
        assertEquals(500.0, draft.amount!!, 0.0)
        assertEquals("Transport", draft.categoryName)
        assertEquals(PaymentMethod.CASH, draft.paymentMethod)
        assertEquals(2000.0, parse("ಎರಡು ಸಾವಿರ ಬಾಡಿಗೆ").amount!!, 0.0)
        assertEquals("Rent", parse("ಎರಡು ಸಾವಿರ ಬಾಡಿಗೆ").categoryName)
    }

    @Test
    fun kannada_dayBeforeYesterday() {
        assertEquals(2, daysBefore(parse("ಮೊನ್ನೆ ಸಿನಿಮಾ 300").occurredAtEpochMillis))
    }

    @Test
    fun languageFromTag() {
        assertEquals(VoiceLanguage.BENGALI, VoiceLanguage.fromTag("bn-IN"))
        assertEquals(VoiceLanguage.KANNADA, VoiceLanguage.fromTag("kn"))
        assertEquals(VoiceLanguage.HINDI, VoiceLanguage.fromTag("hi_IN"))
        assertEquals(VoiceLanguage.TAMIL, VoiceLanguage.fromTag("ta-IN"))
        assertNull(VoiceLanguage.fromTag("sw-KE"))
        assertNull(VoiceLanguage.fromTag(null))
    }

    @Test
    fun upiIsUsedOnlyWhenNoAppIsNamed() {
        assertEquals(PaymentMethod.UPI, parse("100 by upi").paymentMethod)
        assertEquals(PaymentMethod.PAYTM, parse("100 paytm upi").paymentMethod)
    }
}
