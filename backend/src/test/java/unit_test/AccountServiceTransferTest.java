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
class AccountServiceTransferTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private AccountService accountService;

    // Dataprovider, gyldige overfoersler
    static Stream<Arguments> validTransferData() {
        return Stream.of(
                Arguments.of(1L, 2L, "1000.00", "0.01"),
                Arguments.of(1L, 2L, "1000.00", "0.02"),
                Arguments.of(1L, 2L, "1000.00", "300.00"),
                Arguments.of(1L, 2L, "200.00", "200.00")
        );
    }

    @ParameterizedTest
    @MethodSource("validTransferData")
    @DisplayName("F3: Gyldig overfoersel opdaterer begge konti")
    void transfer_gyldig_opdatererBeggeKonti(long fromId, long toId, String saldoFrom, String amountStr) {
        // Arrange
        Account fromAccount = new Account();
        fromAccount.setId(fromId);
        fromAccount.setBalance(new BigDecimal(saldoFrom));

        Account toAccount = new Account();
        toAccount.setId(toId);
        toAccount.setBalance(new BigDecimal("500.00"));

        BigDecimal amount = new BigDecimal(amountStr);
        BigDecimal forventetFrom = fromAccount.getBalance().subtract(amount);
        BigDecimal forventetTo = toAccount.getBalance().add(amount);

        when(accountRepository.findById(fromId)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(toId)).thenReturn(Optional.of(toAccount));

        // Act
        accountService.transfer(fromId, toId, amount, "Test");

        // Assert
        assertEquals(0, forventetFrom.compareTo(fromAccount.getBalance()));
        assertEquals(0, forventetTo.compareTo(toAccount.getBalance()));
        verify(accountRepository, times(2)).save(any(Account.class));
        verify(transactionRepository, times(2)).save(any(Transaction.class));
    }

    // Dataprovider, ugyldige beloeb (nul eller negative)
    static Stream<Arguments> invalidAmountTransferData() {
        return Stream.of(
                Arguments.of(1L, 2L, "-0.02"),
                Arguments.of(1L, 2L, "-0.01"),
                Arguments.of(1L, 2L, "0.00"),
                Arguments.of(1L, 2L, "-100.00")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidAmountTransferData")
    @DisplayName("F3: Ugyldigt beloeb kaster IllegalArgumentException")
    void transfer_ugyldigtBeloeb_kasterException(long fromId, long toId, String amountStr) {
        // Arrange
        BigDecimal amount = new BigDecimal(amountStr);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(fromId, toId, amount, "Test"));
    }

    @Test
    @DisplayName("F3: Samme konto kaster IllegalArgumentException")
    void transfer_sammeKonto_kasterException() {
        // Arrange
        Long sammeId = 1L;
        BigDecimal amount = new BigDecimal("100.00");

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> accountService.transfer(sammeId, sammeId, amount, "Test"));
    }

    // Dataprovider, utilstraekkelig saldo
    static Stream<Arguments> insufficientFundsTransferData() {
        return Stream.of(
                Arguments.of(1L, 2L, "200.00", "200.01"),
                Arguments.of(1L, 2L, "200.00", "200.02"),
                Arguments.of(1L, 2L, "200.00", "500.00")
        );
    }

    @ParameterizedTest
    @MethodSource("insufficientFundsTransferData")
    @DisplayName("F3: Utilstraekkelig saldo kaster InsufficientFundsException")
    void transfer_utilstraekkelingSaldo_kasterException(long fromId, long toId, String saldoFrom, String amountStr) {
        // Arrange
        Account fromAccount = new Account();
        fromAccount.setId(fromId);
        fromAccount.setBalance(new BigDecimal(saldoFrom));

        Account toAccount = new Account();
        toAccount.setId(toId);
        toAccount.setBalance(new BigDecimal("500.00"));

        when(accountRepository.findById(fromId)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(toId)).thenReturn(Optional.of(toAccount));

        // Act & Assert
        assertThrows(InsufficientFundsException.class,
                () -> accountService.transfer(fromId, toId, new BigDecimal(amountStr), "Test"));
    }

    @Test
    @DisplayName("F3: Afsenderkonto ikke fundet kaster AccountNotFoundException")
    void transfer_afsenderIkkeFundet_kasterException() {
        // Arrange
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(99L, 2L, new BigDecimal("200.00"), "Test"));
    }

    @Test
    @DisplayName("F3: Modtagerkonto ikke fundet kaster AccountNotFoundException")
    void transfer_modtagerIkkeFundet_kasterException() {
        // Arrange
        Account fromAccount = new Account();
        fromAccount.setId(1L);
        fromAccount.setBalance(new BigDecimal("1000.00"));

        when(accountRepository.findById(1L)).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.transfer(1L, 99L, new BigDecimal("200.00"), "Test"));
    }
}
