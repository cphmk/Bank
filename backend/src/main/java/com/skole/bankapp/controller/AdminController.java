package com.skole.bankapp.controller;

import com.skole.bankapp.dto.AccountResponse;
import com.skole.bankapp.dto.InterestRequest;
import com.skole.bankapp.dto.TransactionResponse;
import com.skole.bankapp.dto.UserResponse;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.Transaction;
import com.skole.bankapp.model.User;
import com.skole.bankapp.service.AccountService;
import com.skole.bankapp.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;
    private final AccountService accountService;

    public AdminController(UserService userService, AccountService accountService) {
        this.userService = userService;
        this.accountService = accountService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers().stream()
                .map(UserResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        List<AccountResponse> accounts = userService.getAllAccounts().stream()
                .map(AccountResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(accounts);
    }

    @PostMapping("/accounts/{id}/interest")
    public ResponseEntity<AccountResponse> calculateInterest(@PathVariable Long id, @RequestBody InterestRequest request) {
        BigDecimal interest = accountService.calculateInterest(id, request.getAnnualRatePercent());
        BigDecimal newBalance = accountService.getBalance(id);
        AccountResponse response = new AccountResponse();
        response.setId(id);
        response.setBalance(newBalance);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/accounts/{id}/transactions")
    public ResponseEntity<List<TransactionResponse>> getTransactions(@PathVariable Long id) {
        List<Transaction> transactions = accountService.getTransactionHistory(id);
        List<TransactionResponse> response = transactions.stream()
                .map(TransactionResponse::fromEntity)
                .toList();
        return ResponseEntity.ok(response);
    }
}
