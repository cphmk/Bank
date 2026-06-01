package unit_test;

import com.skole.bankapp.service.AccountService;
import com.skole.bankapp.service.UserService;

import com.skole.bankapp.exception.InvalidCredentialsException;
import com.skole.bankapp.model.User;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceLoginTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AccountService accountService;
    @Mock
    private AccountRepository accountRepository;
    @InjectMocks
    private UserService userService;

    private User mette;

    @BeforeEach
    void setUp() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        mette = new User("Mette Jensen", "mette@ka.dk", encoder.encode("mette123"));
        mette.setId(3L);
    }

    @Test
    @DisplayName("F7: Gyldigt login returnerer bruger")
    void login_gyldig_returnererBruger() {
        // Arrange
        when(userRepository.findByEmail("mette@ka.dk")).thenReturn(Optional.of(mette));

        // Act
        User resultat = userService.login("mette@ka.dk", "mette123");

        // Assert
        assertNotNull(resultat);
        assertEquals("Mette Jensen", resultat.getName());
        assertEquals("mette@ka.dk", resultat.getEmail());
    }

    @Test
    @DisplayName("F7: Ukendt email kaster InvalidCredentialsException")
    void login_ukendt_email_kasterException() {
        // Arrange
        when(userRepository.findByEmail("ukendt@ka.dk")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class,
                () -> userService.login("ukendt@ka.dk", "mette123"));
    }

    @Test
    @DisplayName("F7: Forkert password kaster InvalidCredentialsException")
    void login_forkertPassword_kasterException() {
        // Arrange
        when(userRepository.findByEmail("mette@ka.dk")).thenReturn(Optional.of(mette));

        // Act & Assert
        assertThrows(InvalidCredentialsException.class,
                () -> userService.login("mette@ka.dk", "forkert123"));
    }

    @Test
    @DisplayName("F7: Null email kaster InvalidCredentialsException")
    void login_nullEmail_kasterException() {
        // Arrange
        when(userRepository.findByEmail(null)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class,
                () -> userService.login(null, "mette123"));
    }

    @Test
    @DisplayName("F7: Tom email kaster InvalidCredentialsException")
    void login_tomEmail_kasterException() {
        // Arrange
        when(userRepository.findByEmail("")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class,
                () -> userService.login("", "mette123"));
    }

    @Test
    @DisplayName("F7: Null password kaster exception")
    void login_nullPassword_kasterException() {
        // Arrange
        when(userRepository.findByEmail("mette@ka.dk")).thenReturn(Optional.of(mette));

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> userService.login("mette@ka.dk", null));
    }

    @Test
    @DisplayName("F7: Tomt password kaster InvalidCredentialsException")
    void login_tomtPassword_kasterException() {
        // Arrange
        when(userRepository.findByEmail("mette@ka.dk")).thenReturn(Optional.of(mette));

        // Act & Assert
        assertThrows(InvalidCredentialsException.class,
                () -> userService.login("mette@ka.dk", ""));
    }
}
