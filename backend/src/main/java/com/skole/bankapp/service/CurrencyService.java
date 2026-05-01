package com.skole.bankapp.service;

import com.skole.bankapp.dto.CurrencyResponse;
import com.skole.bankapp.exception.AccountNotFoundException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Service
public class CurrencyService {

    private final AccountRepository accountRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String API_URL = "https://v6.exchangerate-api.com/v6/%s/latest/DKK";

    public CurrencyService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public CurrencyResponse convertBalance(Long accountId, String currency, String apiKey) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Konto ikke fundet"));

        BigDecimal balance = account.getBalance();

        try {
            String url = String.format(API_URL, apiKey);
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            @SuppressWarnings("unchecked")
            Map<String, Number> rates = (Map<String, Number>) response.get("conversion_rates");

            Number rateValue = rates.get(currency.toUpperCase());
            if (rateValue == null) {
                CurrencyResponse error = new CurrencyResponse();
                error.setOriginalBalance(balance);
                error.setCurrency("DKK");
                error.setMessage("Ugyldig valutakode: " + currency);
                return error;
            }

            BigDecimal rate = BigDecimal.valueOf(rateValue.doubleValue());
            BigDecimal converted = balance.multiply(rate).setScale(2, RoundingMode.HALF_UP);

            return new CurrencyResponse(balance, converted, currency.toUpperCase(), rate);

        } catch (Exception e) {
            CurrencyResponse fallback = new CurrencyResponse();
            fallback.setOriginalBalance(balance);
            fallback.setConvertedBalance(balance);
            fallback.setCurrency("DKK");
            fallback.setMessage("Valutaomregning er ikke tilgængelig lige nu. Viser saldo i DKK.");
            return fallback;
        }
    }
}
