package com.example.buchalterapiclient.auth.config.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

class Base64PasswordAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
  Base64PasswordAuthenticationFilter() {
    setRequiresAuthenticationRequestMatcher(request ->
        "POST".equals(request.getMethod())
            && ("/api/login".equals(request.getServletPath()) || "/api/login/".equals(request.getServletPath())));
    setUsernameParameter("email");
  }

  @Override
  public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
      throws AuthenticationException {
    String email = obtainUsername(request);
    String encodedPassword = obtainPassword(request);
    String password = decodePassword(encodedPassword);
    StringBuilder builder = new StringBuilder();
    builder.append("LOGIN ATTEMPT FOR:\n");
    builder.append("email:");
    builder.append(email + "\n");
    System.out.println(builder.toString());

    UsernamePasswordAuthenticationToken authenticationRequest =
        UsernamePasswordAuthenticationToken.unauthenticated(email, password);
    setDetails(request, authenticationRequest);

    return getAuthenticationManager().authenticate(authenticationRequest);
  }

  private String decodePassword(String encodedPassword) {
    if (encodedPassword == null) {
      return "";
    }

    try {
      return new String(Base64.getDecoder().decode(encodedPassword), StandardCharsets.UTF_8);
    } catch (IllegalArgumentException exception) {
      throw new BadCredentialsException("Password must be Base64 encoded", exception);
    }
  }
}
