package com.skole.bankapp.service;

import com.skole.bankapp.exception.EmailAlreadyExistsException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.User;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceRegisterTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AccountService accountService;
    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private UserService userService;

    // ==================== NAME TESTS ====================

    @Test
    @DisplayName("F6: Gyldigt navn 'Hans' opretter bruger")
    void registerUser_gyldigtNavn_opretterBruger() {
        // Arrange
        when(userRepository.existsByEmail("hans@bank.dk")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(10L);
            return u;
        });
        when(accountService.createAccount(10L)).thenReturn(new Account());

        // Act
        User resultat = userService.registerUser("Hans", "hans@bank.dk", "secret");

        // Assert
        assertNotNull(resultat);
        assertEquals("Hans", resultat.getName());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("F6: Tomt navn kaster IllegalArgumentException")
    void registerUser_tomtNavn_kasterException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("", "hans@bank.dk", "secret"));
    }

    @Test
    @DisplayName("F6: Null navn kaster IllegalArgumentException")
    void registerUser_nullNavn_kasterException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(null, "hans@bank.dk", "secret"));
    }

    // ==================== EMAIL TESTS ====================

    @Test
    @DisplayName("F6: Gyldig email opretter bruger")
    void registerUser_gyldigEmail_opretterBruger() {
        // Arrange
        when(userRepository.existsByEmail("hans@bank.dk")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(11L);
            return u;
        });
        when(accountService.createAccount(11L)).thenReturn(new Account());

        // Act
        User resultat = userService.registerUser("Hans", "hans@bank.dk", "secret");

        // Assert
        assertNotNull(resultat);
        assertEquals("hans@bank.dk", resultat.getEmail());
    }

    @Test
    @DisplayName("F6: Email uden snabel-a kaster IllegalArgumentException")
    void registerUser_emailUdenSnabelA_kasterException() {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("Hans", "hansbankdk", "secret"));
    }

    @Test
    @DisplayName("F6: Email der allerede findes kaster EmailAlreadyExistsException")
    void registerUser_emailEksisterer_kasterException() {
        // Arrange
        when(userRepository.existsByEmail("hans@bank.dk")).thenReturn(true);

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.registerUser("Hans", "hans@bank.dk", "secret"));
    }

    // ==================== PASSWORD TESTS ====================

    // Dataprovider, for korte passwords
    static Stream<Arguments> shortPasswordData() {
        return Stream.of(
                Arguments.of("hi"),
                Arguments.of("hej1"),
                Arguments.of("hi123")
        );
    }

    @ParameterizedTest
    @MethodSource("shortPasswordData")
    @DisplayName("F6: For kort password kaster IllegalArgumentException")
    void registerUser_forKortPassword_kasterException(String password) {
        // Arrange & Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("Hans", "hans@bank.dk", password));
    }

    // Dataprovider, gyldige passwords
    static Stream<Arguments> validPasswordData() {
        return Stream.of(
                Arguments.of("secret"),
                Arguments.of("secret1")
        );
    }

    @ParameterizedTest
    @MethodSource("validPasswordData")
    @DisplayName("F6: Gyldigt password opretter bruger")
    void registerUser_gyldigtPassword_opretterBruger(String password) {
        // Arrange
        when(userRepository.existsByEmail("test@bank.dk")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(12L);
            return u;
        });
        when(accountService.createAccount(12L)).thenReturn(new Account());

        // Act
        User resultat = userService.registerUser("Hans", "test@bank.dk", password);

        // Assert
        assertNotNull(resultat);
        verify(userRepository).save(any(User.class));
    }
}
