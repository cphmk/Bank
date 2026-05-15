package com.skole.bankapp.service;

import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.model.Account;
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
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    // Dataprovider, gyldige kontoer
    static Stream<Arguments> validAccountData() {
        return Stream.of(
                Arguments.of(1L, "750.00"),
                Arguments.of(2L, "750.00"),
                Arguments.of(5L, "750.00")
        );
    }

    @ParameterizedTest
    @MethodSource("validAccountData")
    @DisplayName("F4: Gyldig konto returnerer saldo")
    void getBalance_gyldigKonto_returnererSaldo(long accountId, String saldo) {
        // Arrange
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal(saldo));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        // Act
        BigDecimal resultat = accountService.getBalance(accountId);

        // Assert
        assertEquals(0, new BigDecimal(saldo).compareTo(resultat));
    }

    // Dataprovider, ugyldige eller ikke eksisterende kontoer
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
