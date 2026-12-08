package com.example.buchalterapiclient.infrastructure.user.service;

import java.util.Locale;

import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import com.example.buchalterapiclient.infrastructure.user.repository.AppUserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MongoUserDetailsService implements AppUserInterface {
  private final AppUserRepository userRepository;

  public MongoUserDetailsService(AppUserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public AppUser getUserByUserName(String username) throws UsernameNotFoundException {
    String email = username.trim().toLowerCase(Locale.ROOT);

    return userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found"));
  }
}
