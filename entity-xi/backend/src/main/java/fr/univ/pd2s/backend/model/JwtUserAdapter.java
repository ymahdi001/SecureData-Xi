package fr.univ.pd2s.backend.model;

import fr.univ.pd2s.common_auth.model.JwtUser;
import org.apache.logging.log4j.internal.annotation.SuppressFBWarnings;

@SuppressFBWarnings("EI_EXPOSE_REP2")
public class JwtUserAdapter implements JwtUser {

  private final User user;

  public JwtUserAdapter(User user) {
    this.user = user;
  }

  @Override
  public String getId() {
    return user.getId();
  }

  @Override
  public String getUsername() {
    return user.getUsername();
  }

  @Override
  public String[] getRoles() {
    // user has no roles, so we return an empty array.
    return new String[0];
  }
}
