package com.example.buchalterapiclient;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.buchalterapiclient.business.user.model.UserDto;
import com.example.buchalterapiclient.infrastructure.user.model.AppUser;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

class UserMappingTests {
  private static final Instant CREATED_AT = Instant.parse("2026-01-01T00:00:00Z");
  private MappingMongoConverter converter;

  @BeforeEach
  void setUp() {
    MongoMappingContext mappingContext = new MongoMappingContext();
    converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, mappingContext);
    mappingContext.setSimpleTypeHolder(converter.getCustomConversions().getSimpleTypeHolder());
    mappingContext.afterPropertiesSet();
    converter.afterPropertiesSet();
  }

  @Test
  void readsPersistedUserAndMapsPublicProfile() {
    Document stored = new Document("_id", "user-1")
        .append("email", "ada@example.test")
        .append("displayName", "Ada")
        .append("password", "stored-hash")
        .append("roles", List.of("USER"))
        .append("createdAt", Date.from(CREATED_AT));

    AppUser user = converter.read(AppUser.class, stored);
    UserDto profile = new UserDto(user);

    assertThat(profile.getId()).isEqualTo("user-1");
    assertThat(profile.getEmail()).isEqualTo("ada@example.test");
    assertThat(profile.getUsername()).isEqualTo("Ada");
    assertThat(profile.getRoles()).containsExactly("USER");
    assertThat(user.getPassword()).isEqualTo("stored-hash");
    assertThat(user.getCreatedAt()).isEqualTo(CREATED_AT);
  }

  @Test
  void changingProfileFieldsLeavesSourceUserIntact() {
    AppUser user = new AppUser("ada@example.test", "Ada", "stored-hash", List.of("USER"), CREATED_AT);
    UserDto profile = new UserDto(user);

    profile.setId("user-2");
    profile.setUsername("Grace");
    profile.setEmail("grace@example.test");
    profile.setRoles(List.of("ADMIN"));

    assertThat(profile.getId()).isEqualTo("user-2");
    assertThat(profile.getUsername()).isEqualTo("Grace");
    assertThat(profile.getEmail()).isEqualTo("grace@example.test");
    assertThat(profile.getRoles()).containsExactly("ADMIN");
    assertThat(user.getId()).isNull();
    assertThat(user.getDisplayName()).isEqualTo("Ada");
    assertThat(user.getEmail()).isEqualTo("ada@example.test");
    assertThat(user.getRoles()).containsExactly("USER");
  }
}
