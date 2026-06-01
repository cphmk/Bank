package unit_test;

import com.skole.bankapp.service.AccountService;

import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.Transaction;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceCalculateInterestTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private AccountService accountService;

    // Dataprovider, gyldige renter med saldo 1000.00
    static Stream<Arguments> validInterestData() {
        return Stream.of(
                Arguments.of(2L, "1000.00", 0.01, "0.10"),
                Arguments.of(2L, "1000.00", 0.02, "0.20"),
                Arguments.of(2L, "1000.00", 5.0, "50.00"),
                Arguments.of(2L, "1000.00", 99.99, "999.90"),
                Arguments.of(2L, "1000.00", 100.0, "1000.00")
        );
    }

    @ParameterizedTest
    @MethodSource("validInterestData")
    @DisplayName("F9: Gyldig rente beregner korrekt rentebeloeb")
    void calculateInterest_gyldigRente_beregnerKorrekt(long accountId, String saldo, double rate, String forventetRente) {
        // Arrange
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal(saldo));

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        lenient().when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        BigDecimal resultat = accountService.calculateInterest(accountId, rate);

        // Assert
        assertEquals(0, new BigDecimal(forventetRente).compareTo(resultat));
        verify(accountRepository).save(account);
    }

    // Dataprovider, ugyldige renter (nul eller negative)
    static Stream<Arguments> invalidRateLowData() {
        return Stream.of(
                Arguments.of(2L, -0.01),
                Arguments.of(2L, 0.0),
                Arguments.of(2L, -10.0)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRateLowData")
    @DisplayName("F9: Rente <= 0 kaster IllegalArgumentException")
    void calculateInterest_renteLavEllerNul_kasterException(long accountId, double rate) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> accountService.calculateInterest(accountId, rate));
    }

    // Dataprovider, rente over 100
    static Stream<Arguments> invalidRateHighData() {
        return Stream.of(
                Arguments.of(2L, 100.01),
                Arguments.of(2L, 100.02),
                Arguments.of(2L, 150.0)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidRateHighData")
    @DisplayName("F9: Rente > 100 kaster IllegalArgumentException")
    void calculateInterest_renteOverHundrede_kasterException(long accountId, double rate) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> accountService.calculateInterest(accountId, rate));
    }

    @Test
    @DisplayName("F9: Konto ikke fundet kaster AccountNotFoundException")
    void calculateInterest_kontoIkkeFundet_kasterException() {
        // Arrange
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.calculateInterest(99L, 5.0));
    }

    @Test
    @DisplayName("F9: Saldo 0 giver rente 0")
    void calculateInterest_saldoNul_giverNulRente() {
        // Arrange
        Account account = new Account();
        account.setId(4L);
        account.setBalance(BigDecimal.ZERO);

        when(accountRepository.findById(4L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        // Act
        BigDecimal resultat = accountService.calculateInterest(4L, 5.0);

        // Assert
        assertEquals(0, BigDecimal.ZERO.compareTo(resultat));
    }

    @Test
    @DisplayName("F9: Null accountId kaster exception")
    void calculateInterest_nullAccountId_kasterException() {
        // Arrange
        when(accountRepository.findById(null)).thenThrow(new IllegalArgumentException("Id must not be null"));

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> accountService.calculateInterest(null, 5.0));
    }
}
