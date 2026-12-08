package com.example.buchalterapiclient.business.user.model;

import com.example.buchalterapiclient.infrastructure.user.model.AppUser;

import java.util.List;

public class UserDto {
  private String username;
  private String email;
  private String id;
  private List<String> roles;

  public UserDto(AppUser user) {
    this.username = user.getDisplayName();
    this.email = user.getEmail();
    this.roles = user.getRoles();
    this.id = user.getId();
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public List<String> getRoles() {
    return roles;
  }

  public void setRoles(List<String> roles) {
    this.roles = roles;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }
}
