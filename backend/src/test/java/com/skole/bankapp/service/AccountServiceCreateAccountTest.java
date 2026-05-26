package com.skole.bankapp.service;

import com.skole.bankapp.exception.AccountAlreadyExistsException;
import com.skole.bankapp.exception.UserNotFoundException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.User;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceCreateAccountTest {

    @Mock
    private AccountRepository accountRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private AccountService accountService;

    @Test
    @DisplayName("F8: Bruger eksisterer uden konto, opretter ny konto")
    void createAccount_brugerUdenKonto_opretterKonto() {
        // Arrange
        User user = new User("Test", "test@bank.dk", "encoded");
        user.setId(3L);
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(accountRepository.existsByUserId(3L)).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account a = invocation.getArgument(0);
            a.setId(1L);
            return a;
        });

        // Act
        Account resultat = accountService.createAccount(3L);

        // Assert
        assertNotNull(resultat);
        assertEquals(0, BigDecimal.ZERO.compareTo(resultat.getBalance()));
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    @DisplayName("F8: Bruger ikke fundet kaster UserNotFoundException")
    void createAccount_brugerIkkeFundet_kasterException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class,
                () -> accountService.createAccount(99L));
    }

    @Test
    @DisplayName("F8: Bruger har allerede konto kaster AccountAlreadyExistsException")
    void createAccount_harAlleredeKonto_kasterException() {
        // Arrange
        User user = new User("Test", "test@bank.dk", "encoded");
        user.setId(2L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(accountRepository.existsByUserId(2L)).thenReturn(true);

        // Act & Assert
        assertThrows(AccountAlreadyExistsException.class,
                () -> accountService.createAccount(2L));
    }

    @Test
    @DisplayName("F8: Null userId kaster exception")
    void createAccount_nullUserId_kasterException() {
        // Arrange
        when(userRepository.findById(null)).thenThrow(new IllegalArgumentException("Id must not be null"));

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> accountService.createAccount(null));
    }

    // Dataprovider, boundary vaerdier omkring 0
    @ParameterizedTest
    @ValueSource(longs = {-2L, -1L, 0L, 1L})
    @DisplayName("F8: Boundary userId kaster UserNotFoundException")
    void createAccount_boundaryUserId_kasterException(long userId) {
        // Arrange
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class,
                () -> accountService.createAccount(userId));
    }
}
