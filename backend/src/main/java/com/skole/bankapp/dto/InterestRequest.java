package com.skole.bankapp.dto;

public class InterestRequest {

    private double annualRatePercent;

    public InterestRequest() {}

    public InterestRequest(double annualRatePercent) {
        this.annualRatePercent = annualRatePercent;
    }

    public double getAnnualRatePercent() { return annualRatePercent; }
    public void setAnnualRatePercent(double annualRatePercent) { this.annualRatePercent = annualRatePercent; }
}
