package com.skole.bankapp.service;

import com.skole.bankapp.exception.EmailAlreadyExistsException;
import com.skole.bankapp.exception.InvalidCredentialsException;
import com.skole.bankapp.model.Account;
import com.skole.bankapp.model.User;
import com.skole.bankapp.repository.AccountRepository;
import com.skole.bankapp.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AccountService accountService;
    private final AccountRepository accountRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository, AccountService accountService, AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountService = accountService;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public User registerUser(String name, String email, String password) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Navn må ikke være tomt");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Ugyldig email");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password for kort");
        }
        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email er allerede i brug");
        }

        User user = new User(name.trim(), email.trim(), passwordEncoder.encode(password));
        user = userRepository.save(user);

        if (user.getRole() != User.Role.ADMIN) {
            accountService.createAccount(user.getId());
        }

        return user;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Ugyldige loginoplysninger"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException("Ugyldige loginoplysninger");
        }

        return user;
    }
}
