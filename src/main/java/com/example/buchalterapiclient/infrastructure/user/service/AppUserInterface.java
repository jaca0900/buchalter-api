package com.example.buchalterapiclient.infrastructure.user.service;

import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface AppUserInterface {
  AppUser getUserByUserName(String username) throws UsernameNotFoundException;
}