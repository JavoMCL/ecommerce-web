package com.ecommerce.ecommerce_web.auth.controller;

import com.ecommerce.ecommerce_web.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;

@RestController
@RequiredArgsConstructor
@Validated
public class AuthViewController {

    private final AuthService authService;
    private final com.ecommerce.ecommerce_web.auth.user.UserRepository userRepository;

    @GetMapping("/login")
    public AuthRouteResponse loginView() {
        return new AuthRouteResponse("login", "Submit credentials to /auth/login");
    }

    @GetMapping("/register")
    public AuthRouteResponse registerView() {
        return new AuthRouteResponse("register", "Submit JSON to /register or /auth/register");
    }

    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmailExists(@RequestParam String email) {
        boolean exists = userRepository.findByEmail(email.trim()).isPresent();
        return ResponseEntity.ok(exists);
    }

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody LegacyRegisterRequest request) {
        if (request.passwordConfirm() != null && !request.password().equals(request.passwordConfirm())) {
            throw new com.ecommerce.ecommerce_web.exception.InvalidInputException("Passwords do not match");
        }
        RegisterRequest registration = new RegisterRequest(
                request.name().trim(),
                request.email().trim(),
                request.password()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(registration));
    }

    public record AuthRouteResponse(String route, String message) {}
}
