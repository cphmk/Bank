package com.skole.bankapp.service;

import com.skole.bankapp.dto.LoanPayment;
import com.skole.bankapp.dto.LoanResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class LoanService {

    public LoanResponse calculateLoan(BigDecimal amount, double annualRatePercent, int termYears) {
        if (amount == null) {
            throw new IllegalArgumentException("Lånebeløb må ikke være null");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Lånebeløb skal være positivt");
        }
        if (amount.compareTo(BigDecimal.valueOf(10_000_000)) > 0) {
            throw new IllegalArgumentException("Lån over 10.000.000 kr kræver personlig rådgivning, kontakt din bankrådgiver");
        }
        if (Double.isNaN(annualRatePercent)) {
            throw new IllegalArgumentException("Rente er ikke et gyldigt tal");
        }
        if (annualRatePercent <= 0 || annualRatePercent > 100) {
            throw new IllegalArgumentException("Rente skal være mellem 0 og 100%");
        }
        if (termYears < 1 || termYears > 30) {
            throw new IllegalArgumentException("Løbetid skal være mellem 1 og 30 år");
        }

        int totalMonths = termYears * 12;
        BigDecimal monthlyRate = BigDecimal.valueOf(annualRatePercent)
                .divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);

        // M = P × r(1+r)^n / ((1+r)^n − 1)
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowN = onePlusR.pow(totalMonths, MathContext.DECIMAL64);
        BigDecimal numerator = amount.multiply(monthlyRate).multiply(onePlusRPowN);
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);
        BigDecimal monthlyPayment = numerator.divide(denominator, 2, RoundingMode.HALF_UP);

        List<LoanPayment> schedule = new ArrayList<>();
        BigDecimal remaining = amount;
        BigDecimal totalPaid = BigDecimal.ZERO;

        for (int month = 1; month <= totalMonths; month++) {
            BigDecimal interestPart = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalPart = monthlyPayment.subtract(interestPart);

            if (month == totalMonths) {
                principalPart = remaining;
                BigDecimal lastPayment = principalPart.add(interestPart);
                remaining = BigDecimal.ZERO;
                totalPaid = totalPaid.add(lastPayment);
                schedule.add(new LoanPayment(month, lastPayment, principalPart, interestPart, BigDecimal.ZERO.setScale(2)));
            } else {
                remaining = remaining.subtract(principalPart);
                totalPaid = totalPaid.add(monthlyPayment);
                schedule.add(new LoanPayment(month, monthlyPayment, principalPart, interestPart, remaining.setScale(2, RoundingMode.HALF_UP)));
            }
        }

        BigDecimal totalInterest = totalPaid.subtract(amount).setScale(2, RoundingMode.HALF_UP);

        return new LoanResponse(monthlyPayment, totalPaid.setScale(2, RoundingMode.HALF_UP), totalInterest, schedule);
    }
}
