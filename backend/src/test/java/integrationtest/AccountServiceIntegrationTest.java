package integrationtest;

import com.skole.bankapp.BankAppApplication;
import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.exception.InsufficientFundsException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.Transaction;
import com.skole.bankapp.model.User;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import com.skole.bankapp.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = BankAppApplication.class)
@ActiveProfiles("test")

class AccountServiceIntegrationTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
        userRepository.deleteAll();
    }

    // Helpers
    private Account createUserAndAccount(String name, String email) {
        User savedUser = createUser(name, email);

        Account account = new Account(savedUser);
        return accountRepository.save(account);
    }

    private User createUser(String name, String email) {
        User user = new User(name, email, "password123");
        return userRepository.save(user);
    }


    // Test Methods

    @Test
    void createAccount_createsAccountForUser() {
        User user = createUser("Create Account User", "createaccount@test.dk");

        Account account = accountService.createAccount(user.getId());

        assertNotNull(account.getId());
        assertEquals(user.getId(), account.getUser().getId());
        assertTrue(accountRepository.existsByUserId(user.getId()));
    }

    @Test
    void getBalance_returnsBalance() {
        Account account = createUserAndAccount("Balance User", "balance@test.dk");

        accountService.deposit(account.getId(), new BigDecimal("500.00"), "Deposit");

        BigDecimal balance = accountService.getBalance(account.getId());

        assertEquals(0, new BigDecimal("500.00").compareTo(balance));
    }

    @Test
    void getTransactionHistory_returnsTransactions() {
        Account account = createUserAndAccount("History User", "history@test.dk");

        accountService.deposit(account.getId(), new BigDecimal("300.00"), "Deposit");
        accountService.withdraw(account.getId(), new BigDecimal("100.00"), "Withdraw");

        List<Transaction> transactions = accountService.getTransactionHistory(account.getId());

        assertEquals(2, transactions.size());
    }

    @Test
    void deposit_updatesBalanceAndCreatesTransaction() {
        Account account = createUserAndAccount("Deposit User", "deposit@test.dk");

        BigDecimal newBalance = accountService.deposit(
                account.getId(),
                new BigDecimal("250.00"),
                "Integrationstest deposit"
        );

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());

        assertEquals(0, new BigDecimal("250.00").compareTo(newBalance));
        assertEquals(0, new BigDecimal("250.00").compareTo(updatedAccount.getBalance()));

        assertEquals(1, transactions.size());
        assertEquals(Transaction.Type.DEPOSIT, transactions.get(0).getType());
        assertEquals(0, new BigDecimal("250.00").compareTo(transactions.get(0).getAmount()));
        assertEquals("Integrationstest deposit", transactions.get(0).getDescription());
    }

    @Test
    void deposit_invalidAmount_throwsException() {
        Account account = createUserAndAccount("Invalid Deposit User", "invaliddeposit@test.dk");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.deposit(
                        account.getId(),
                        BigDecimal.ZERO,
                        "Invalid deposit"
                )
        );

        assertEquals("Beløb skal være positivt", exception.getMessage());

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());

        assertEquals(0, BigDecimal.ZERO.compareTo(updatedAccount.getBalance()));
        assertEquals(0, transactions.size());
    }

    @Test
    void deposit_accountNotFound_throwsException() {
        AccountNotFoundException exception = assertThrows(
                AccountNotFoundException.class,
                () -> accountService.deposit(
                        999999L,
                        new BigDecimal("100.00"),
                        "Deposit to missing account"
                )
        );

        assertEquals("Konto ikke fundet", exception.getMessage());
    }

    @Test
    void withdraw_updatesBalanceAndCreatesTransaction() {
        Account account = createUserAndAccount("Withdraw User", "withdraw@test.dk");

        accountService.deposit(
                account.getId(),
                new BigDecimal("500.00"),
                "Initial deposit"
        );

        BigDecimal newBalance = accountService.withdraw(
                account.getId(),
                new BigDecimal("150.00"),
                "Integrationstest withdraw"
        );

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());

        assertEquals(0, new BigDecimal("350.00").compareTo(newBalance));
        assertEquals(0, new BigDecimal("350.00").compareTo(updatedAccount.getBalance()));

        assertEquals(2, transactions.size());

        boolean hasWithdrawal = transactions.stream()
                .anyMatch(t ->
                        t.getType() == Transaction.Type.WITHDRAWAL
                                && t.getAmount().compareTo(new BigDecimal("150.00")) == 0
                                && "Integrationstest withdraw".equals(t.getDescription())
                );

        assertTrue(hasWithdrawal);
    }

    @Test
    void withdraw_insufficientFunds_throwsException() {
        Account account = createUserAndAccount("Poor User", "poor@test.dk");

        accountService.deposit(
                account.getId(),
                new BigDecimal("100.00"),
                "Initial deposit"
        );

        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> accountService.withdraw(
                        account.getId(),
                        new BigDecimal("300.00"),
                        "Too large withdraw"
                )
        );

        assertEquals("Ikke nok penge på kontoen", exception.getMessage());

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());

        assertEquals(0, new BigDecimal("100.00").compareTo(updatedAccount.getBalance()));
        assertEquals(1, transactions.size());
        assertEquals(Transaction.Type.DEPOSIT, transactions.get(0).getType());
    }

    @Test
    void transfer_movesMoneyAndCreatesTransactions() {
        Account fromAccount = createUserAndAccount("Sender", "sender@test.dk");
        Account toAccount = createUserAndAccount("Receiver", "receiver@test.dk");

        accountService.deposit(
                fromAccount.getId(),
                new BigDecimal("500.00"),
                "Initial deposit"
        );

        accountService.transfer(
                fromAccount.getId(),
                toAccount.getId(),
                new BigDecimal("125.50"),
                "Integrationstest transfer"
        );

        Account updatedFromAccount = accountRepository.findById(fromAccount.getId()).orElseThrow();
        Account updatedToAccount = accountRepository.findById(toAccount.getId()).orElseThrow();

        List<Transaction> fromTransactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(fromAccount.getId());

        List<Transaction> toTransactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(toAccount.getId());

        assertEquals(0, new BigDecimal("374.50").compareTo(updatedFromAccount.getBalance()));
        assertEquals(0, new BigDecimal("125.50").compareTo(updatedToAccount.getBalance()));

        assertEquals(2, fromTransactions.size());
        assertEquals(1, toTransactions.size());

        boolean senderHasTransfer = fromTransactions.stream()
                .anyMatch(t ->
                        t.getType() == Transaction.Type.TRANSFER
                                && t.getAmount().compareTo(new BigDecimal("125.50")) == 0
                                && "Integrationstest transfer".equals(t.getDescription())
                );

        boolean receiverHasTransfer = toTransactions.stream()
                .anyMatch(t ->
                        t.getType() == Transaction.Type.TRANSFER
                                && t.getAmount().compareTo(new BigDecimal("125.50")) == 0
                                && "Integrationstest transfer".equals(t.getDescription())
                );

        assertTrue(senderHasTransfer);
        assertTrue(receiverHasTransfer);
    }

    @Test
    void transfer_sameAccount_throwsException() {
        Account account = createUserAndAccount("Same Account User", "same@test.dk");

        accountService.deposit(
                account.getId(),
                new BigDecimal("500.00"),
                "Initial deposit"
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.transfer(
                        account.getId(),
                        account.getId(),
                        new BigDecimal("100.00"),
                        "Invalid transfer"
                )
        );

        assertEquals("Kan ikke overføre til samme konto", exception.getMessage());

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());

        assertEquals(0, new BigDecimal("500.00").compareTo(updatedAccount.getBalance()));
        assertEquals(1, transactions.size());
        assertEquals(Transaction.Type.DEPOSIT, transactions.get(0).getType());
    }

    @Test
    void transfer_insufficientFunds_throwsException() {
        Account fromAccount = createUserAndAccount("Poor Sender", "poorsender@test.dk");
        Account toAccount = createUserAndAccount("Receiver", "receiverfunds@test.dk");

        accountService.deposit(
                fromAccount.getId(),
                new BigDecimal("100.00"),
                "Initial deposit"
        );

        InsufficientFundsException exception = assertThrows(
                InsufficientFundsException.class,
                () -> accountService.transfer(
                        fromAccount.getId(),
                        toAccount.getId(),
                        new BigDecimal("300.00"),
                        "Too large transfer"
                )
        );

        assertEquals("Ikke nok penge på kontoen", exception.getMessage());

        Account updatedFromAccount = accountRepository.findById(fromAccount.getId()).orElseThrow();
        Account updatedToAccount = accountRepository.findById(toAccount.getId()).orElseThrow();

        assertEquals(0, new BigDecimal("100.00").compareTo(updatedFromAccount.getBalance()));
        assertEquals(0, BigDecimal.ZERO.compareTo(updatedToAccount.getBalance()));

        List<Transaction> fromTransactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(fromAccount.getId());

        List<Transaction> toTransactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(toAccount.getId());

        assertEquals(1, fromTransactions.size());
        assertEquals(0, toTransactions.size());
    }

    @Test
    void calculateInterest_calculatesInterestAndUpdatesBalance() {
        Account account = createUserAndAccount("Interest User", "interest@test.dk");

        accountService.deposit(account.getId(), new BigDecimal("1000.00"), "Deposit");

        BigDecimal interest = accountService.calculateInterest(account.getId(), 5.0);

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();

        assertEquals(0, new BigDecimal("50.000").compareTo(interest));
        assertEquals(0, new BigDecimal("1050.000").compareTo(updatedAccount.getBalance()));
    }

    @Test
    void calculateInterest_invalidRate_throwsException() {
        Account account = createUserAndAccount("Invalid Interest User", "invalidinterest@test.dk");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> accountService.calculateInterest(account.getId(), 0)
        );

        assertEquals("Rente skal være positiv", exception.getMessage());

        Account updatedAccount = accountRepository.findById(account.getId()).orElseThrow();
        List<Transaction> transactions =
                transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId());

        assertEquals(0, BigDecimal.ZERO.compareTo(updatedAccount.getBalance()));
        assertEquals(0, transactions.size());
    }

}