package com.example.buchalterapiclient.infrastructure.user.service;
import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsSecService implements UserDetailsService {
  private final MongoUserDetailsService mongoUserDetailsService;

  UserDetailsSecService(MongoUserDetailsService mongoUserDetailsService) {
    this.mongoUserDetailsService = mongoUserDetailsService;

  }

  @Override
  public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
    AppUser user = mongoUserDetailsService.getUserByUserName(username);
    return User.withUsername(user.getEmail())
        .password(user.getPassword())
        .roles(user.getRoles().toArray(String[]::new))
        .build();
  }
}
