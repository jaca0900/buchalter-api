package com.example.buchalterapiclient.business.user.service;

import com.example.buchalterapiclient.business.user.model.UserDto;
import com.example.buchalterapiclient.infrastructure.user.service.MongoUserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserbusinessServiceImpl implements UserBusinessService {
  private final MongoUserDetailsService mongoUserDetailsService;

  UserbusinessServiceImpl(MongoUserDetailsService mongoUserDetailsService) {
    this.mongoUserDetailsService = mongoUserDetailsService;
  }

  @Override
  public UserDto loadUserByUsername(String username) throws UsernameNotFoundException {
    return new UserDto(mongoUserDetailsService.getUserByUserName(username));
  }
}
