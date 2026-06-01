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
class AccountServiceDepositTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private AccountService accountService;

    // Dataprovider, gyldige indbetalinger
    static Stream<Arguments> validDepositData() {
        return Stream.of(
                Arguments.of(1L, "0.01"),
                Arguments.of(1L, "0.02"),
                Arguments.of(1L, "500.00")
        );
    }

    @ParameterizedTest
    @MethodSource("validDepositData")
    @DisplayName("F1: Gyldig indbetaling returnerer ny saldo")
    void deposit_gyldigtBeloeb_returnererNySaldo(long accountId, String amountStr) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        BigDecimal forventetSaldo = account.getBalance().add(amount);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        BigDecimal resultat = accountService.deposit(accountId, amount, "Test");

        // Assert
        assertEquals(0, forventetSaldo.compareTo(resultat));
        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    // Dataprovider, ugyldige beloeb
    static Stream<Arguments> invalidAmountData() {
        return Stream.of(
                Arguments.of(1L, "-0.02"),
                Arguments.of(1L, "-0.01"),
                Arguments.of(1L, "0.00"),
                Arguments.of(1L, "-100.00")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidAmountData")
    @DisplayName("F1: Ugyldigt beloeb kaster IllegalArgumentException")
    void deposit_ugyldigt_beloeb_kasterException(long accountId, String amountStr) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(accountId, amount, "Test"));
    }

    @Test
    @DisplayName("F1: Konto ikke fundet kaster AccountNotFoundException")
    void deposit_kontoIkkeFundet_kasterException() {
        // Arrange
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.deposit(99L, new BigDecimal("200.00"), "Test"));
    }
}
