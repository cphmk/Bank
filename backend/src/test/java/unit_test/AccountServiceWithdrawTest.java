package unit_test;

import com.skole.bankapp.service.AccountService;

import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.exception.InsufficientFundsException;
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
class AccountServiceWithdrawTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private AccountService accountService;

    // Dataprovider, gyldige haevninger (saldo 1000.00)
    static Stream<Arguments> validWithdrawData() {
        return Stream.of(
                Arguments.of(1L, "1000.00", "0.01", "999.99"),
                Arguments.of(1L, "1000.00", "0.02", "999.98"),
                Arguments.of(1L, "1000.00", "200.00", "800.00"),
                Arguments.of(1L, "1000.00", "999.99", "0.01"),
                Arguments.of(1L, "1000.00", "1000.00", "0.00")
        );
    }

    @ParameterizedTest
    @MethodSource("validWithdrawData")
    @DisplayName("F2: Gyldig haevning returnerer ny saldo")
    void withdraw_gyldigtBeloeb_returnererNySaldo(long accountId, String saldo, String amount, String forventet) {
        // Arrange
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal(saldo));

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(new Transaction());

        // Act
        BigDecimal resultat = accountService.withdraw(accountId, new BigDecimal(amount), "Test");

        // Assert
        assertEquals(0, new BigDecimal(forventet).compareTo(resultat));
        verify(accountRepository).save(account);
    }

    // Dataprovider, ugyldige beloeb (nul eller negative)
    static Stream<Arguments> invalidAmountData() {
        return Stream.of(
                Arguments.of(1L, "-0.02"),
                Arguments.of(1L, "-0.01"),
                Arguments.of(1L, "0.00"),
                Arguments.of(1L, "-50.00")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidAmountData")
    @DisplayName("F2: Ugyldigt beloeb kaster IllegalArgumentException")
    void withdraw_ugyldigtBeloeb_kasterException(long accountId, String amountStr) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> accountService.withdraw(accountId, amount, "Test"));
    }

    // Dataprovider, utilstraekkelig saldo
    static Stream<Arguments> insufficientFundsData() {
        return Stream.of(
                Arguments.of(1L, "1000.00", "1000.01"),
                Arguments.of(1L, "1000.00", "1000.02")
        );
    }

    @ParameterizedTest
    @MethodSource("insufficientFundsData")
    @DisplayName("F2: Utilstraekkelig saldo kaster InsufficientFundsException")
    void withdraw_utilstraekkelingSaldo_kasterException(long accountId, String saldo, String amountStr) {
        // Arrange
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal(saldo));
        BigDecimal amount = new BigDecimal(amountStr);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        // Act & Assert
        assertThrows(InsufficientFundsException.class,
                () -> accountService.withdraw(accountId, amount, "Test"));
    }

    @Test
    @DisplayName("F2: Konto ikke fundet kaster AccountNotFoundException")
    void withdraw_kontoIkkeFundet_kasterException() {
        // Arrange
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.withdraw(99L, new BigDecimal("200.00"), "Test"));
    }
}
