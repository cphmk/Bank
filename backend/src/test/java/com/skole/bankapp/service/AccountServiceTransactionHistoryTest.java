package com.skole.bankapp.service;

import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Happy-path tests er udeladt: getTransactionHistory() har ingen forretningslogik — sorteringen sker i SQL-queryen.
// En unit test ville kun verificere mock'ens returvaerdi. Testes bedre som integrationstest med rigtig database.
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
