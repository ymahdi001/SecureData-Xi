package fr.univ.pd2s.backend.security;

import fr.univ.pd2s.backend.model.AuthenticationRequest;
import fr.univ.pd2s.backend.model.AuthenticationResponse;
import fr.univ.pd2s.backend.model.JwtUserAdapter;
import fr.univ.pd2s.backend.model.User;
import fr.univ.pd2s.backend.model.UserRequest;
import fr.univ.pd2s.backend.repository.UserRepository;
import fr.univ.pd2s.backend.utils.Role;
import fr.univ.pd2s.common_auth.exception.UsernameAlreadyExistsException;
import fr.univ.pd2s.common_auth.model.JwtUser;
import fr.univ.pd2s.common_auth.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
  private final PasswordEncoder passwordEncoder;
  private final UserRepository userRepository;
  private final AuthenticationManager authenticationManager;
  private final JwtService jwtService;

  /**
   * Authenticates a user and generates a JWT token containing user claims.
   *
   * @param request The authentication request with user credentials.
   * @return AuthenticationResponse containing the JWT token.
   */
  public AuthenticationResponse authenticate(AuthenticationRequest request) {
    var auth =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

    var authenticatedUser = ((User) auth.getPrincipal());
    JwtUser jwtUser = new JwtUserAdapter(authenticatedUser);

    var jwtToken = jwtService.generateToken(jwtUser);

    return new AuthenticationResponse(jwtToken);
  }

  /**
   * Registers a new user
   *
   * @param request the registration request containing user info
   */
  public void createUser(UserRequest request) {
    boolean exists = userRepository.existsByUsername(request.username());
    if (exists) {
      throw new UsernameAlreadyExistsException(request.username());
    }
    final Role role = request.role() != null ? request.role() : Role.USER;

    var user =
        User.builder()
            .username(request.username())
            .password(passwordEncoder.encode(request.password()))
            .role(role)
            // .plainPassword(request.getPlainPassword())

            .build();

    userRepository.save(user);
  }
}
