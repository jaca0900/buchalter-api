package com.example.buchalterapiclient.app.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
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
  public @NonNull Authentication attemptAuthentication(
      @NonNull HttpServletRequest request, @NonNull HttpServletResponse response)
      throws AuthenticationException {
    String email = obtainUsername(request);
    String encodedPassword = obtainPassword(request);
    String password = decodePassword(encodedPassword);

    UsernamePasswordAuthenticationToken authenticationRequest =
        UsernamePasswordAuthenticationToken.unauthenticated(email, password);
    setDetails(request, authenticationRequest);

    return getAuthenticationManager().authenticate(authenticationRequest);
  }

  private static String decodePassword(@Nullable String encodedPassword) {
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
