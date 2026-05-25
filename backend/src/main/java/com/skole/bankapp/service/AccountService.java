package com.skole.bankapp.service;

import com.skole.bankapp.exception.*;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.Transaction;
import com.skole.bankapp.model.User;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.TransactionRepository;
import com.skole.bankapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BigDecimal deposit(Long accountId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Beløb skal være positivt");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Konto ikke fundet"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        transactionRepository.save(new Transaction(account, Transaction.Type.DEPOSIT, amount, description));

        return account.getBalance();
    }

    @Transactional
    public BigDecimal withdraw(Long accountId, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Beløb skal være positivt");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Konto ikke fundet"));

        if (amount.compareTo(account.getBalance()) > 0) {
            throw new InsufficientFundsException("Ikke nok penge på kontoen");
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        transactionRepository.save(new Transaction(account, Transaction.Type.WITHDRAWAL, amount, description));

        return account.getBalance();
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount, String description) {
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Kan ikke overføre til samme konto");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Beløb skal være positivt");
        }

        Account fromAccount = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Afsenderkonto ikke fundet"));

        Account toAccount = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new AccountNotFoundException("Modtagerkonto ikke fundet"));

        if (amount.compareTo(fromAccount.getBalance()) > 0) {
            throw new InsufficientFundsException("Ikke nok penge på kontoen");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        transactionRepository.save(new Transaction(fromAccount, Transaction.Type.TRANSFER, amount, description));
        transactionRepository.save(new Transaction(toAccount, Transaction.Type.TRANSFER, amount, description));
    }

    public BigDecimal getBalance(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Konto ikke fundet"));
        return account.getBalance();
    }

    public List<Transaction> getTransactionHistory(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException("Konto ikke fundet");
        }
        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    @Transactional
    public BigDecimal calculateInterest(Long accountId, double annualRatePercent) {
        if (annualRatePercent <= 0) {
            throw new IllegalArgumentException("Rente skal være positiv");
        }
        if (annualRatePercent > 100) {
            throw new IllegalArgumentException("Rente må ikke overstige 100%");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Konto ikke fundet"));

        BigDecimal rate = BigDecimal.valueOf(annualRatePercent).divide(BigDecimal.valueOf(100));
        BigDecimal interest = account.getBalance().multiply(rate);

        account.setBalance(account.getBalance().add(interest));
        accountRepository.save(account);

        if (interest.compareTo(BigDecimal.ZERO) > 0) {
            transactionRepository.save(new Transaction(account, Transaction.Type.DEPOSIT, interest, "Rentetilskrivning"));
        }

        return interest;
    }

    public Account getAccountByUserId(Long userId) {
        return accountRepository.findByUserId(userId)
                .orElseThrow(() -> new AccountNotFoundException("Ingen konto fundet for bruger"));
    }

    @Transactional
    public Account createAccount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Bruger ikke fundet"));

        if (accountRepository.existsByUserId(userId)) {
            throw new AccountAlreadyExistsException("Bruger har allerede en konto");
        }

        Account account = new Account(user);
        return accountRepository.save(account);
    }


}