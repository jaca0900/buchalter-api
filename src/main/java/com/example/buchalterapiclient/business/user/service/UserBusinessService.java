package com.example.buchalterapiclient.business.user.service;

import com.example.buchalterapiclient.business.user.model.UserDto;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface UserBusinessService {
  UserDto loadUserByUsername(String username) throws UsernameNotFoundException;
}
