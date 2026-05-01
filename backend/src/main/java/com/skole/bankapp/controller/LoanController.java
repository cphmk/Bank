package com.skole.bankapp.controller;

import com.skole.bankapp.dto.LoanRequest;
import com.skole.bankapp.dto.LoanResponse;
import com.skole.bankapp.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loan")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/calculate")
    public ResponseEntity<LoanResponse> calculateLoan(@RequestBody LoanRequest request) {
        LoanResponse response = loanService.calculateLoan(
                request.getAmount(),
                request.getAnnualRatePercent(),
                request.getTermYears()
        );
        return ResponseEntity.ok(response);
    }
}
