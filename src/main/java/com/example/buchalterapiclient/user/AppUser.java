package com.example.buchalterapiclient.user;

import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class AppUser {
  @Id
  private String id;

  @Indexed(unique = true)
  private String email;

  private String displayName;
  private String password;
  private List<String> roles;
  private Instant createdAt;

  public AppUser() {
  }

  public AppUser(String email, String displayName, String password, List<String> roles, Instant createdAt) {
    this.email = email;
    this.displayName = displayName;
    this.password = password;
    this.roles = roles;
    this.createdAt = createdAt;
  }

  public String getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getDisplayName() {
    return displayName;
  }

  public String getPassword() {
    return password;
  }

  public List<String> getRoles() {
    return roles;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
