package com.shop.auth.web;

import com.shop.auth.service.AuthService;
import com.shop.auth.service.TokenService;
import com.shop.auth.user.User;
import com.shop.auth.web.AuthDtos.LoginRequest;
import com.shop.auth.web.AuthDtos.RegisterRequest;
import com.shop.auth.web.AuthDtos.TokenResponse;
import com.shop.auth.web.AuthDtos.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = authService.register(request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new UserResponse(user.getId(), user.getEmail(), user.getRole()));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        User user = authService.authenticate(request.email(), request.password());
        return new TokenResponse(tokenService.createAccessToken(user), "Bearer",
                tokenService.accessTokenSeconds());
    }
}