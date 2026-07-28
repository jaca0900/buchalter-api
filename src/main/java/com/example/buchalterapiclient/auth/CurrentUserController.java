package com.example.buchalterapiclient.auth;

import com.example.buchalterapiclient.user.AppUser;
import com.example.buchalterapiclient.user.AppUserRepository;
import java.security.Principal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CurrentUserController {
  private final AppUserRepository userRepository;

  public CurrentUserController(AppUserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @GetMapping("/me")
  public UserResponse me(Authentication authentication) {
    String email = ((Principal) authentication).getName();
    AppUser user = userRepository.findByEmail(email).orElseThrow();
    return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName());
  }
}
