package com.example.buchalterapiclient.business.auth;

import com.example.buchalterapiclient.app.auth.model.EmailAlreadyRegisteredException;
import com.example.buchalterapiclient.app.auth.model.RegisterRequest;
import com.example.buchalterapiclient.app.user.UserResponse;
import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import com.example.buchalterapiclient.infrastructure.user.repository.AppUserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private final AppUserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public UserResponse register(RegisterRequest request) {
    String email = request.email().trim().toLowerCase(Locale.ROOT);

    if (userRepository.existsByEmail(email)) {
      throw new EmailAlreadyRegisteredException();
    }

    AppUser user = new AppUser(
        email,
        request.displayName().trim(),
        passwordEncoder.encode(request.password()),
        List.of("USER"),
        Instant.now()
    );

    try {
      AppUser savedUser = userRepository.save(user);
      return toResponse(savedUser);
    } catch (DuplicateKeyException exception) {
      throw new EmailAlreadyRegisteredException();
    }
  }

  private UserResponse toResponse(AppUser user) {
    return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName());
  }
}
