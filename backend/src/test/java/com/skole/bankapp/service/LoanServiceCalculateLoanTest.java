package com.skole.bankapp.service;

import com.skole.bankapp.dto.LoanResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceCalculateLoanTest {

    @InjectMocks
    private LoanService loanService;

    // ==================== VALIDE TEST CASES (13 stk) ====================

    // Dataprovider, gyldige laaneberegninger
    static Stream<Arguments> validLoanData() {
        return Stream.of(
                Arguments.of("100000", 5.0, 20),
                Arguments.of("0.01", 5.0, 20),
                Arguments.of("0.02", 5.0, 20),
                Arguments.of("9999999.99", 5.0, 20),
                Arguments.of("10000000", 5.0, 20),
                Arguments.of("100000", 0.01, 20),
                Arguments.of("100000", 0.02, 20),
                Arguments.of("100000", 99.99, 20),
                Arguments.of("100000", 100.0, 20),
                Arguments.of("100000", 5.0, 1),
                Arguments.of("100000", 5.0, 2),
                Arguments.of("100000", 5.0, 29),
                Arguments.of("100000", 5.0, 30)
        );
    }

    @ParameterizedTest
    @MethodSource("validLoanData")
    @DisplayName("F Loan: Gyldige parametre returnerer LoanResponse")
    void calculateLoan_gyldigeParametre_returnererLoanResponse(String amountStr, double rate, int term) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);

        // Act
        LoanResponse resultat = loanService.calculateLoan(amount, rate, term);

        // Assert
        assertNotNull(resultat);
        assertNotNull(resultat.getMonthlyPayment());
        // >= 0 pga. afrunding til 2 decimaler kan give 0.00 for små boundary values (f.eks. 0.01 kr)
        assertTrue(resultat.getMonthlyPayment().compareTo(BigDecimal.ZERO) >= 0);
        assertNotNull(resultat.getTotalPayment());
        assertTrue(resultat.getTotalPayment().compareTo(BigDecimal.ZERO) > 0);
        assertNotNull(resultat.getTotalInterest());
        assertTrue(resultat.getTotalInterest().compareTo(BigDecimal.ZERO) >= 0);
        assertNotNull(resultat.getSchedule());
        assertEquals(term * 12, resultat.getSchedule().size());
    }

    @Test
    @DisplayName("F Loan: Hovedcase (100000, 5.0, 20) beregner korrekt maanedlig ydelse")
    void calculateLoan_hovedcase_korrektMaanedligYdelse() {
        // Arrange
        BigDecimal amount = new BigDecimal("100000");

        // Act
        LoanResponse resultat = loanService.calculateLoan(amount, 5.0, 20);

        // Assert, forventet ca. 659.96 med afrundingsmargin
        double maanedligYdelse = resultat.getMonthlyPayment().doubleValue();
        assertEquals(659.96, maanedligYdelse, 0.10);
    }

    // ==================== INVALIDE TEST CASES (19 stk) ====================

    @Test
    @DisplayName("F Loan: Null amount kaster IllegalArgumentException")
    void calculateLoan_nullAmount_kasterException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(null, 5.0, 20));
    }

    // Dataprovider, ugyldigt beloeb (nul eller negativt)
    static Stream<Arguments> invalidAmountNonPositiveData() {
        return Stream.of(
                Arguments.of("-0.01"),
                Arguments.of("0"),
                Arguments.of("-100")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidAmountNonPositiveData")
    @DisplayName("F Loan: Beloeb <= 0 kaster IllegalArgumentException")
    void calculateLoan_beloebIkkePositivt_kasterException(String amountStr) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(amount, 5.0, 20));
    }

    // Dataprovider, beloeb over 10 millioner
    static Stream<Arguments> invalidAmountTooHighData() {
        return Stream.of(
                Arguments.of("10000000.01"),
                Arguments.of("10000000.02"),
                Arguments.of("50000000")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidAmountTooHighData")
    @DisplayName("F Loan: Beloeb over 10 millioner kaster IllegalArgumentException")
    void calculateLoan_beloebForHoejt_kasterException(String amountStr) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(amount, 5.0, 20));
    }

    @Test
    @DisplayName("F Loan: NaN rente kaster IllegalArgumentException")
    void calculateLoan_nanRente_kasterException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(new BigDecimal("100000"), Double.NaN, 20));
    }

    // Dataprovider, ugyldig rente (nul eller negativ)
    static Stream<Arguments> invalidRateLowData() {
        return Stream.of(
                Arguments.of(-0.01),
                Arguments.of(0.0),
                Arguments.of(-5.0)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRateLowData")
    @DisplayName("F Loan: Rente <= 0 kaster IllegalArgumentException")
    void calculateLoan_renteLavEllerNul_kasterException(double rate) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(new BigDecimal("100000"), rate, 20));
    }

    // Dataprovider, rente over 100
    static Stream<Arguments> invalidRateHighData() {
        return Stream.of(
                Arguments.of(100.01),
                Arguments.of(100.02),
                Arguments.of(150.0)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRateHighData")
    @DisplayName("F Loan: Rente over 100 kaster IllegalArgumentException")
    void calculateLoan_renteOverHundrede_kasterException(double rate) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(new BigDecimal("100000"), rate, 20));
    }

    // Dataprovider, loebetid under 1
    static Stream<Arguments> invalidTermLowData() {
        return Stream.of(
                Arguments.of(-1),
                Arguments.of(0),
                Arguments.of(-5)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidTermLowData")
    @DisplayName("F Loan: Loebetid under 1 kaster IllegalArgumentException")
    void calculateLoan_loebetidForLav_kasterException(int term) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(new BigDecimal("100000"), 5.0, term));
    }

    // Dataprovider, loebetid over 30
    static Stream<Arguments> invalidTermHighData() {
        return Stream.of(
                Arguments.of(31),
                Arguments.of(32),
                Arguments.of(50)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidTermHighData")
    @DisplayName("F Loan: Loebetid over 30 kaster IllegalArgumentException")
    void calculateLoan_loebetidForHoej_kasterException(int term) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> loanService.calculateLoan(new BigDecimal("100000"), 5.0, term));
    }
}
