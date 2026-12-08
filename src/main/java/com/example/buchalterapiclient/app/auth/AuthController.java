package com.example.buchalterapiclient.app.auth;

import com.example.buchalterapiclient.app.auth.model.EmailAlreadyRegisteredException;
import com.example.buchalterapiclient.app.auth.model.RegisterRequest;
import com.example.buchalterapiclient.business.auth.AuthService;
import com.example.buchalterapiclient.app.user.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/auth")
public class AuthController {
  private final AuthService authService;

  public AuthController(AuthService authService) {
    this.authService = authService;
  }

  @PostMapping("/register")
  public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
  }

  @ExceptionHandler(EmailAlreadyRegisteredException.class)
  ResponseEntity<ErrorResponse> handleEmailAlreadyRegistered() {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(new ErrorResponse("EMAIL_ALREADY_REGISTERED", "Email is already registered"));
  }

  record ErrorResponse(String code, String message) {
  }
}
