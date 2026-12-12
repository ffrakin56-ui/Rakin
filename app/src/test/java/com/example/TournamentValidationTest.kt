package com.example

import com.example.data.TournamentRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TournamentValidationTest {
    @Test
    fun validBangladeshPhoneNumbersPass() {
        assertTrue(TournamentRepository.isValidBdPhone("01712345678"))
        assertTrue(TournamentRepository.isValidBdPhone("01844739205"))
        assertTrue(TournamentRepository.isValidBdPhone("01911223344"))
        assertTrue(TournamentRepository.isValidBdPhone("01300112233"))
    }

    @Test
    fun invalidBangladeshPhoneNumbersFail() {
        assertFalse(TournamentRepository.isValidBdPhone("01112345678"))
        assertFalse(TournamentRepository.isValidBdPhone("0171234567"))
        assertFalse(TournamentRepository.isValidBdPhone("8801712345678"))
        assertFalse(TournamentRepository.isValidBdPhone("abc12345678"))
    }

    @Test
    fun transactionIdValidationWorks() {
        assertTrue(TournamentRepository.isValidTrxId("BKA9X48K2P"))
        assertTrue(TournamentRepository.isValidTrxId("NGD72819A"))
        assertFalse(TournamentRepository.isValidTrxId("123"))
        assertFalse(TournamentRepository.isValidTrxId("BKA-9X48"))
    }

    @Test
    fun freeFireUidValidationWorks() {
        assertTrue(TournamentRepository.isValidFfUid("2489175032"))
        assertTrue(TournamentRepository.isValidFfUid("12345"))
        assertFalse(TournamentRepository.isValidFfUid("1234"))
        assertFalse(TournamentRepository.isValidFfUid("2489ABC"))
    }
}
