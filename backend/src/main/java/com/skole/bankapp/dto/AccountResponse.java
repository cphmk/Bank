package com.skole.bankapp.dto;

import com.skole.bankapp.model.Account;

import java.math.BigDecimal;

public class AccountResponse {

    private Long id;
    private Long userId;
    private BigDecimal balance;

    public AccountResponse() {}

    public AccountResponse(Long id, Long userId, BigDecimal balance) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
    }

    public static AccountResponse fromEntity(Account account) {
        return new AccountResponse(account.getId(), account.getUser().getId(), account.getBalance());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
