package com.example.buchalterapiclient.app.user;

import com.example.buchalterapiclient.business.user.model.UserDto;
import com.example.buchalterapiclient.business.user.service.UserBusinessService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CurrentUserController {
  private final UserBusinessService userBusinessService;

  public CurrentUserController(UserBusinessService userBusinessService) {
    this.userBusinessService = userBusinessService;
  }

  @GetMapping("/me")
  public UserResponse me(Authentication authentication) {
    String email = authentication.getName();
    UserDto user = userBusinessService.loadUserByUsername(email);
    return new UserResponse(user.getId(), user.getEmail(), user.getUsername());
  }
}
