package fr.univ.pd2s.backend.model;

import java.util.Collection;
import java.util.Collections;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Represents a user in the system.
 *
 * <p>This class implements {@link UserDetails} to integrate with Spring Security. No roles are
 * used; all users are treated equally. Passwords are stored hashed.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User implements UserDetails {

  @Id private String id;

  private String username;
  private String password;
  public static final String FIELD_USERNAME = "username";

  @Transient private String plainPassword;

  /**
   * Returns the authorities granted to the user.
   *
   * <p>Since no roles are used in this project, this returns an empty collection.
   *
   * @return empty collection of authorities
   */
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return Collections.emptyList();
  }

  @Override
  public String getPassword() {
    return password;
  }

  @Override
  public String getUsername() {
    return username;
  }
}
