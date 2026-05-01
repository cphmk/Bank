package com.skole.bankapp.dto;

import java.math.BigDecimal;

public class CurrencyResponse {

    private BigDecimal originalBalance;
    private BigDecimal convertedBalance;
    private String currency;
    private BigDecimal rate;
    private String message;

    public CurrencyResponse() {}

    public CurrencyResponse(BigDecimal originalBalance, BigDecimal convertedBalance, String currency, BigDecimal rate) {
        this.originalBalance = originalBalance;
        this.convertedBalance = convertedBalance;
        this.currency = currency;
        this.rate = rate;
    }

    public BigDecimal getOriginalBalance() { return originalBalance; }
    public void setOriginalBalance(BigDecimal originalBalance) { this.originalBalance = originalBalance; }

    public BigDecimal getConvertedBalance() { return convertedBalance; }
    public void setConvertedBalance(BigDecimal convertedBalance) { this.convertedBalance = convertedBalance; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
