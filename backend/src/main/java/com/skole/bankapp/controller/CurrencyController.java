package com.skole.bankapp.controller;

import com.skole.bankapp.dto.CurrencyResponse;
import com.skole.bankapp.service.CurrencyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/currency")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/convert")
    public ResponseEntity<CurrencyResponse> convert(@RequestParam Long accountId, @RequestParam String currency) {
        CurrencyResponse response = currencyService.convertBalance(accountId, currency);
        return ResponseEntity.ok(response);
    }
}
