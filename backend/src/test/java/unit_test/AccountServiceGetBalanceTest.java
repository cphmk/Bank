package unit_test;

import com.skole.bankapp.service.AccountService;

import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @Test
    @DisplayName("F4: Konto ikke fundet kaster AccountNotFoundException")
    void getBalance_kontoIkkeFundet_kasterException() {
        // Arrange
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getBalance(99L));
    }
}
