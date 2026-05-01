package com.skole.bankapp.controller;

import com.skole.bankapp.dto.*;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.Transaction;
import com.skole.bankapp.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@RequestParam Long userId) {
        Account account = accountService.createAccount(userId);
        return ResponseEntity.ok(AccountResponse.fromEntity(account));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getBalance(@PathVariable Long id) {
        BigDecimal balance = accountService.getBalance(id);
        AccountResponse response = new AccountResponse();
        response.setId(id);
        response.setBalance(balance);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponse> deposit(@PathVariable Long id, @RequestBody DepositRequest request) {
        BigDecimal newBalance = accountService.deposit(id, request.getAmount(), request.getDescription());
        AccountResponse response = new AccountResponse();
        response.setId(id);
        response.setBalance(newBalance);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(@PathVariable Long id, @RequestBody WithdrawRequest request) {
        BigDecimal newBalance = accountService.withdraw(id, request.getAmount(), request.getDescription());
        AccountResponse response = new AccountResponse();
        response.setId(id);
        response.setBalance(newBalance);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@RequestBody TransferRequest request) {
        accountService.transfer(request.getFromAccountId(), request.getToAccountId(), request.getAmount(), request.getDescription());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id) {
        List<Transaction> transactions = accountService.getTransactionHistory(id);
        List<TransactionResponse> response = transactions.stream()
                .map(TransactionResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/interest")
    public ResponseEntity<AccountResponse> calculateInterest(@PathVariable Long id, @RequestBody InterestRequest request) {
        BigDecimal interest = accountService.calculateInterest(id, request.getAnnualRatePercent());
        BigDecimal newBalance = accountService.getBalance(id);
        AccountResponse response = new AccountResponse();
        response.setId(id);
        response.setBalance(newBalance);
        return ResponseEntity.ok(response);
    }
}
