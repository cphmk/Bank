package com.skole.bankapp.dto;

import java.math.BigDecimal;

public class LoanRequest {

    private BigDecimal amount;
    private double annualRatePercent;
    private int termYears;

    public LoanRequest() {}

    public LoanRequest(BigDecimal amount, double annualRatePercent, int termYears) {
        this.amount = amount;
        this.annualRatePercent = annualRatePercent;
        this.termYears = termYears;
    }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public double getAnnualRatePercent() { return annualRatePercent; }
    public void setAnnualRatePercent(double annualRatePercent) { this.annualRatePercent = annualRatePercent; }

    public int getTermYears() { return termYears; }
    public void setTermYears(int termYears) { this.termYears = termYears; }
}
