package com.moneycontrol.app.sms

import com.moneycontrol.app.data.TransactionType
import org.junit.Assert.*
import org.junit.Test

class SmsParserTest {

    @Test
    fun testIsLikelyBankSms() {
        // True cases
        assertTrue(SmsParser.isLikelyBankSms("BOB", "Rs.1.00 Dr. from A/C XXXXXX2027 and Cr. to abhinavchandra663@okhdfcbank. Ref:620072621447. AvlBal:Rs1398.90(2026:07:19 09:41:36). Not you? Call 18005700/5000-BOB"))
        assertTrue(SmsParser.isLikelyBankSms("HDFCBK", "Your A/C XXXXX12345 debited for Rs 500.00 on 2026-07-20."))
        assertTrue(SmsParser.isLikelyBankSms("SBI", "Rs 1,000.00 credited to A/C XXXXX12345"))

        // False cases
        assertFalse(SmsParser.isLikelyBankSms("Promo", "OTP for transaction on A/C XXXXX12345 is 123456."))
        assertFalse(SmsParser.isLikelyBankSms("Promo", "Get personal loan offer up to Rs 5 Lakhs!"))
    }

    @Test
    fun testParseBobSms() {
        val body = "Rs.1.00 Dr. from A/C XXXXXX2027 and Cr. to abhinavchandra663@okhdfcbank. Ref:620072621447. AvlBal:Rs1398.90(2026:07:19 09:41:36). Not you? Call 18005700/5000-BOB"
        val parsed = SmsParser.parse(body)
        assertNotNull(parsed)
        assertEquals(1.0, parsed!!.amount, 0.001)
        assertEquals(TransactionType.EXPENSE, parsed.type)
        assertEquals("abhinavchandra663@okhdfcbank", parsed.merchantOrPerson)
    }

    @Test
    fun testParseStandardSms() {
        val debitSms = "Your A/C XXXXX12345 debited for Rs 500.00 on 2026-07-20. Info: UPI-Transfer."
        val parsedDebit = SmsParser.parse(debitSms)
        assertNotNull(parsedDebit)
        assertEquals(500.0, parsedDebit!!.amount, 0.001)
        assertEquals(TransactionType.EXPENSE, parsedDebit.type)

        val creditSms = "Rs 1,000.00 credited to A/C XXXXX12345 on 2026-07-20."
        val parsedCredit = SmsParser.parse(creditSms)
        assertNotNull(parsedCredit)
        assertEquals(1000.0, parsedCredit!!.amount, 0.001)
        assertEquals(TransactionType.INCOME, parsedCredit.type)
    }
}
