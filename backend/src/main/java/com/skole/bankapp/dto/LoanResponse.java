package com.skole.bankapp.dto;

import java.math.BigDecimal;
import java.util.List;

public class LoanResponse {

    private BigDecimal monthlyPayment;
    private BigDecimal totalPayment;
    private BigDecimal totalInterest;
    private List<LoanPayment> schedule;

    public LoanResponse() {}

    public LoanResponse(BigDecimal monthlyPayment, BigDecimal totalPayment, BigDecimal totalInterest, List<LoanPayment> schedule) {
        this.monthlyPayment = monthlyPayment;
        this.totalPayment = totalPayment;
        this.totalInterest = totalInterest;
        this.schedule = schedule;
    }

    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public void setMonthlyPayment(BigDecimal monthlyPayment) { this.monthlyPayment = monthlyPayment; }

    public BigDecimal getTotalPayment() { return totalPayment; }
    public void setTotalPayment(BigDecimal totalPayment) { this.totalPayment = totalPayment; }

    public BigDecimal getTotalInterest() { return totalInterest; }
    public void setTotalInterest(BigDecimal totalInterest) { this.totalInterest = totalInterest; }

    public List<LoanPayment> getSchedule() { return schedule; }
    public void setSchedule(List<LoanPayment> schedule) { this.schedule = schedule; }
}
