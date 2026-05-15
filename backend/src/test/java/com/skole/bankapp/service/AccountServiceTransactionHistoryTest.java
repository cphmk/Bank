package com.skole.bankapp.service;

import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.Transaction;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTransactionHistoryTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private AccountService accountService;

    // Dataprovider, kontoer med transaktioner
    static Stream<Arguments> accountsWithTransactions() {
        return Stream.of(
                Arguments.of(1L),
                Arguments.of(3L)
        );
    }

    @ParameterizedTest
    @MethodSource("accountsWithTransactions")
    @DisplayName("F5: Konto med transaktioner returnerer liste sorteret nyeste foerst")
    void getTransactionHistory_kontoMedTransaktioner_returnererListe(long accountId) {
        // Arrange
        Account account = new Account();
        account.setId(accountId);

        Transaction t1 = new Transaction(account, Transaction.Type.DEPOSIT, new BigDecimal("100.00"), "Foerste");
        t1.setCreatedAt(LocalDateTime.of(2025, 1, 1, 10, 0));
        Transaction t2 = new Transaction(account, Transaction.Type.WITHDRAWAL, new BigDecimal("50.00"), "Anden");
        t2.setCreatedAt(LocalDateTime.of(2025, 1, 2, 10, 0));

        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId))
                .thenReturn(List.of(t2, t1));

        // Act
        List<Transaction> resultat = accountService.getTransactionHistory(accountId);

        // Assert
        assertNotNull(resultat);
        assertEquals(2, resultat.size());
        assertTrue(resultat.get(0).getCreatedAt().isAfter(resultat.get(1).getCreatedAt()));
    }

    @ParameterizedTest
    @ValueSource(longs = {4L})
    @DisplayName("F5: Konto uden transaktioner returnerer tom liste")
    void getTransactionHistory_kontoUdenTransaktioner_returnererTomListe(long accountId) {
        // Arrange
        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId))
                .thenReturn(Collections.emptyList());

        // Act
        List<Transaction> resultat = accountService.getTransactionHistory(accountId);

        // Assert
        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    // Dataprovider, kontoer der ikke findes
    @ParameterizedTest
    @ValueSource(longs = {-10L, -1L, 0L, 99L})
    @DisplayName("F5: Konto ikke fundet kaster AccountNotFoundException")
    void getTransactionHistory_kontoIkkeFundet_kasterException(long accountId) {
        // Arrange
        when(accountRepository.existsById(accountId)).thenReturn(false);

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getTransactionHistory(accountId));
    }
}
