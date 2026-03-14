package fr.univ.pd2s.backend.model;

import fr.univ.pd2s.backend.utils.Role;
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
 * <p>This class implements {@link UserDetails} to integrate with Spring Security. Passwords are
 * stored hashed.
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

  @Builder.Default private Role role = Role.USER;

  /**
   * Returns the authorities granted to the user.
   *
   * @return a collection of granted authorities
   */
  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return Collections.singletonList(() -> "ROLE_" + role.name());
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
