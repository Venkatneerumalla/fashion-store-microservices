package com.shop.auth.service;

import com.shop.auth.user.User;
import com.shop.auth.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Transactional
    public User register(String email, String rawPassword) {
        String normalized = email.trim().toLowerCase();
        if (users.existsByEmail(normalized)) {
            throw new EmailAlreadyUsedException(normalized);
        }
        User user = User.builder()
                .email(normalized)
                .passwordHash(encoder.encode(rawPassword))
                .role("USER")
                .build();
        try {
            return users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException(normalized);   // two requests raced past the check
        }
    }

    @Transactional(readOnly = true)
    public User authenticate(String email, String rawPassword) {
        String normalized = email.trim().toLowerCase();
        User user = users.findByEmail(normalized).orElseThrow(InvalidCredentialsException::new);
        if (!encoder.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();   // same error for unknown email and wrong password
        }
        return user;
    }
}