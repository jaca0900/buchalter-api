package com.example.buchalterapiclient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.buchalterapiclient.business.user.service.UserBusinessService;
import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import com.example.buchalterapiclient.infrastructure.user.repository.AppUserRepository;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(
    useMainMethod = SpringBootTest.UseMainMethod.ALWAYS,
    properties = "app.cors.allowed-origins=https://client.example.test, , https://other.example.test"
)
class BuchalterApiClientApplicationTests {
  private static final String EMAIL = "ada@example.test";
  private static final String PASSWORD = "test-password";
  private static final String REGISTRATION = """
      {"email":"Ada@Example.Test","password":"test-password","displayName":" Ada "}
      """;

  @Autowired
  private WebApplicationContext context;
  @Autowired
  private FilterChainProxy securityFilterChain;
  @Autowired
  private PasswordEncoder passwordEncoder;
  @Autowired
  private UserBusinessService userBusinessService;
  @MockitoBean
  private AppUserRepository users;
  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(securityFilterChain).build();
  }

  @Test
  void registersUserWithNormalizedEmailAndEncodedPassword() throws Exception {
    Instant before = Instant.now();
    given(users.save(any(AppUser.class))).willAnswer(invocation -> {
      AppUser user = invocation.getArgument(0);
      assertThat(user.getEmail()).isEqualTo(EMAIL);
      assertThat(user.getDisplayName()).isEqualTo("Ada");
      assertThat(user.getRoles()).containsExactly("USER");
      assertThat(user.getCreatedAt()).isBetween(before, Instant.now());
      assertThat(user.getPassword()).isNotEqualTo(PASSWORD);
      assertThat(passwordEncoder.matches(PASSWORD, user.getPassword())).isTrue();
      return user;
    });

    register(REGISTRATION).andExpect(status().isCreated())
        .andExpect(jsonPath("$.email").value(EMAIL))
        .andExpect(jsonPath("$.displayName").value("Ada"))
        .andExpect(jsonPath("$.password").doesNotExist());
    verify(users).save(any(AppUser.class));
  }

  @Test
  void rejectsInvalidRegistrationBeforeAccessingRepository() throws Exception {
    register("""
        {"email":"invalid","password":"short","displayName":""}
        """).andExpect(status().isBadRequest());
    verifyNoInteractions(users);
  }

  @Test
  void rejectsRegisteredEmailBeforeSaving() throws Exception {
    given(users.existsByEmail(EMAIL)).willReturn(true);

    expectDuplicateEmail();
    verify(users, never()).save(any(AppUser.class));
  }

  @Test
  void translatesDuplicateDetectedDuringSaveToConflict() throws Exception {
    given(users.save(any(AppUser.class))).willThrow(new DuplicateKeyException("duplicate email"));

    expectDuplicateEmail();
  }

  @ParameterizedTest
  @ValueSource(strings = {"/api/login", "/api/login/"})
  void authenticatesRegisteredUserAndKeepsSessionOnBothLoginPaths(String path) throws Exception {
    given(users.findByEmail(EMAIL)).willReturn(Optional.of(registeredUser()));
    String encoded = Base64.getEncoder().encodeToString(PASSWORD.getBytes(StandardCharsets.UTF_8));

    MockHttpSession existingSession = new MockHttpSession();
    String previousId = existingSession.getId();
    var login = mvc.perform(login(path).formField("password", encoded).session(existingSession))
        .andExpect(status().isOk())
        .andReturn();
    MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
    assertThat(session).isNotNull();
    assertThat(session.getId()).isNotEqualTo(previousId);

    mvc.perform(get("/api/me").session(session))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(EMAIL))
        .andExpect(jsonPath("$.displayName").value("Ada"));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"not valid Base64!", "d3JvbmctcGFzc3dvcmQ="})
  void rejectsMissingEmptyMalformedOrIncorrectLoginPassword(String password) throws Exception {
    given(users.findByEmail(EMAIL)).willReturn(Optional.of(registeredUser()));
    MockHttpServletRequestBuilder request = login("/api/login");
    if (password != null) {
      request.formField("password", password);
    }

    mvc.perform(request).andExpect(status().isUnauthorized());
  }

  @Test
  void returnsCurrentUserForAuthenticatedEmail() throws Exception {
    given(users.findByEmail(EMAIL)).willReturn(Optional.of(
        new AppUser(EMAIL, "Ada", "encoded", List.of("USER"), Instant.EPOCH)));

    mvc.perform(get("/api/me").session(authenticatedSession(" Ada@Example.Test ")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(EMAIL))
        .andExpect(jsonPath("$.displayName").value("Ada"));
    verify(users).findByEmail(EMAIL);
  }

  @Test
  void reportsMissingUserFromRepository() {
    given(users.findByEmail(EMAIL)).willReturn(Optional.empty());

    assertThatThrownBy(() -> userBusinessService.loadUserByUsername(EMAIL))
        .isInstanceOf(UsernameNotFoundException.class)
        .hasMessage("User not found");
  }

  @Test
  void logsOutAndInvalidatesSession() throws Exception {
    MockHttpSession session = authenticatedSession(EMAIL);
    var response = mvc.perform(get("/not-mapped").session(session)).andReturn();
    CsrfToken token = (CsrfToken) response.getRequest().getAttribute(CsrfToken.class.getName());
    String tokenValue = token.getToken();
    var cookie = response.getResponse().getCookie("XSRF-TOKEN");
    assertThat(cookie).isNotNull();

    mvc.perform(post("/api/logout").session(session).cookie(cookie)
            .param(token.getParameterName(), tokenValue))
        .andExpect(status().isNoContent());
    assertThat(session.isInvalid()).isTrue();
  }

  @Test
  void allowsPreflightFromConfiguredOrigin() throws Exception {
    mvc.perform(options("/api/public/auth/register")
            .header("Origin", "https://other.example.test")
            .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isOk())
        .andExpect(header().string("Access-Control-Allow-Origin", "https://other.example.test"));
  }

  private ResultActions register(String body) throws Exception {
    return mvc.perform(post("/api/public/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
  }

  private void expectDuplicateEmail() throws Exception {
    register(REGISTRATION).andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_REGISTERED"))
        .andExpect(jsonPath("$.message").value("Email is already registered"));
  }

  private MockHttpServletRequestBuilder login(String path) {
    return post(path).formField("email", EMAIL).with(request -> {
      request.setServletPath(path);
      return request;
    });
  }

  private AppUser registeredUser() {
    return new AppUser(EMAIL, "Ada", passwordEncoder.encode(PASSWORD), List.of("USER"), Instant.EPOCH);
  }

  private MockHttpSession authenticatedSession(String email) {
    MockHttpSession session = new MockHttpSession();
    var authentication = UsernamePasswordAuthenticationToken.authenticated(email, null, List.of());
    session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
        new SecurityContextImpl(authentication));
    return session;
  }
}
