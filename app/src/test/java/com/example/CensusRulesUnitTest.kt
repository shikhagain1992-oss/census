package com.example

import com.example.data.reference.CodeDirectories
import com.example.data.security.AuthCrypto
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.trLang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CensusRulesUnitTest {

    @Test
    fun ageCalculation_usesMarch1_2027ReferenceDate() {
        assertEquals(30, CodeDirectories.computeAgeFromDob("01", "03", "1997"))
        assertEquals(29, CodeDirectories.computeAgeFromDob("02", "03", "1997"))
        assertEquals(0, CodeDirectories.computeAgeFromDob("01", "03", "2027"))
        assertEquals(20, CodeDirectories.computeAgeFromDob("১৫", "০২", "২০০৭"))
    }

    @Test
    fun readyReckoners_matchManualTables() {
        assertEquals("2026", CodeDirectories.approxBirthYearFromAge("0"))
        assertEquals("1991", CodeDirectories.approxBirthYearFromAge("35"))
        assertEquals(1993, CodeDirectories.localCalendarToGregorianYear("বাংলা", "1400"))
        assertEquals(1993, CodeDirectories.localCalendarToGregorianYear("শাকা", "1915"))
    }

    @Test
    fun authCrypto_validationsAndBengaliDigits() {
        assertEquals("0123456789", AuthCrypto.normalizeDigits("০১২৩৪৫৬৭৮৯"))
        assertTrue(AuthCrypto.isValidTrainingOtp("১২৩৪৫৬"))
        assertTrue(AuthCrypto.isValidTrainingOtp("654321"))
        assertFalse(AuthCrypto.isValidTrainingOtp("12345"))
        assertTrue(AuthCrypto.isValidPin("১২৩৪"))
        assertFalse(AuthCrypto.isValidPin("123"))
        assertTrue(AuthCrypto.isValidSeId("P2027TR0001"))
        assertFalse(AuthCrypto.isValidSeId("X2027TR0001"))
        assertFalse(AuthCrypto.isValidSeId("P123"))
    }

    @Test
    fun codeDirectories_coreManualCountsMatch() {
        assertEquals(32, CodeDirectories.relationships.size)
        assertEquals(36, CodeDirectories.allStateCodes.size)
        assertEquals(23, CodeDirectories.districtsForState("20").size) // West Bengal
        assertEquals(9, CodeDirectories.disabilities.size)
        assertEquals(6, CodeDirectories.q23NonEconomic.size)
    }

    @Test
    fun appLang_resolvesAllThreeLanguages() {
        assertEquals(AppLang.BN, AppLang.fromLabel("বাংলা"))
        assertEquals(AppLang.EN, AppLang.fromLabel("English"))
        assertEquals(AppLang.HI, AppLang.fromLabel("हिन्दी"))
        assertEquals(AppLang.BN, AppLang.fromLabel(null))
        assertEquals("Next", trLang(AppLang.EN, "এগিয়ে যান", "Next", "आगे बढ़ें"))
        assertEquals("आगे बढ़ें", trLang(AppLang.HI, "এগিয়ে যান", "Next", "आगे बढ़ें"))
    }
}
