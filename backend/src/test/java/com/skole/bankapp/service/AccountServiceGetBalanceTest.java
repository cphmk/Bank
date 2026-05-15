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

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Happy-path test er udeladt: getBalance() har ingen forretningslogik — den returnerer blot account.getBalance().
// En unit test ville kun verificere mock'ens returvaerdi. Testes bedre som integrationstest med rigtig database.
@ExtendWith(MockitoExtension.class)
class AccountServiceGetBalanceTest {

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
    @DisplayName("F4: Ugyldig konto kaster AccountNotFoundException")
    void getBalance_ugyldigKonto_kasterException(long accountId) {
        // Arrange
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getBalance(accountId));
    }
}
