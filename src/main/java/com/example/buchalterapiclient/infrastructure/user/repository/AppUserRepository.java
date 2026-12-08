package com.example.buchalterapiclient.infrastructure.user.repository;

import java.util.Optional;

import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AppUserRepository extends MongoRepository<AppUser, String> {
  Optional<AppUser> findByEmail(String email);

  boolean existsByEmail(String email);
}
