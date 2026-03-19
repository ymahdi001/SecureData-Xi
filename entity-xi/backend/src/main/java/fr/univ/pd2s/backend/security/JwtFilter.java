package fr.univ.pd2s.backend.security;

import fr.univ.pd2s.backend.model.JwtUserAdapter;
import fr.univ.pd2s.backend.model.User;
import fr.univ.pd2s.common_auth.exception.InvalidTokenException;
import fr.univ.pd2s.common_auth.exception.TokenExpiredException;
import fr.univ.pd2s.common_auth.model.JwtUser;
import fr.univ.pd2s.common_auth.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotNull;
import java.io.IOException;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

@Service
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
  private final JwtService jwtService;
  private final UserDetailsService userDetailsService;
  private static final String PATH_AUTH = "/auth/**";
  public static final String BEARER_PREFIX = "Bearer ";
  public static final int BEARER_LENGTH = BEARER_PREFIX.length();
  private static final AntPathMatcher pathMatcher = new AntPathMatcher();

  /**
   * Filters each HTTP request to validate the JWT token from the Authorization header.
   *
   * <p>If the request is for the authentication endpoint, it bypasses the filter. Otherwise, it
   * extracts and validates the JWT token, then sets the authentication in the security context if
   * the token is valid.
   *
   * @param request the incoming HTTP request
   * @param response the HTTP response
   * @param filterChain the filter chain to proceed to the next filter
   * @throws ServletException if an error occurs during filtering
   * @throws IOException if an I/O error occurs during filtering
   */
  @Override
  protected void doFilterInternal(
      @NotNull HttpServletRequest request,
      @NotNull HttpServletResponse response,
      @NotNull FilterChain filterChain)
      throws ServletException, IOException {

    // Skip filtering for authentication endpoints
    if (isAuthEndpoint(request)) {
      filterChain.doFilter(request, response);
      return;
    }

    final Optional<String> jwtToken = extractJwtFromRequest(request);
    if (jwtToken.isEmpty()) {
      filterChain.doFilter(request, response);
      return;
    }

    String jwt = jwtToken.get();
    try {
      final String userEmail = jwtService.extractUsername(jwt);
      if (userEmail == null || SecurityContextHolder.getContext().getAuthentication() != null) {
        filterChain.doFilter(request, response);
        return;
      }
      authenticateUser(userEmail, jwt, request);
      // Continue filter chain
      filterChain.doFilter(request, response);
    } catch (InvalidTokenException ex) {
      // Exceptions like InvalidTokenException must be caught here because
      // filters run before controllers, so @ExceptionHandler cannot handle them.
      // We return 401 and clear the security context for invalid tokens.
      SecurityContextHolder.clearContext();
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
    } catch (TokenExpiredException ex) {
      // Handle expired token exception
      SecurityContextHolder.clearContext();
      response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
    }
  }

  private boolean isAuthEndpoint(HttpServletRequest request) {
    return pathMatcher.match(PATH_AUTH, request.getServletPath());
  }

  private Optional<String> extractJwtFromRequest(HttpServletRequest request) {
    String header = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (header != null && header.startsWith(BEARER_PREFIX)) {
      return Optional.of(header.substring(BEARER_LENGTH));
    }

    return Optional.empty();
  }

  private void authenticateUser(String userEmail, String jwt, HttpServletRequest request) {

    UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
    JwtUser jwtUser = new JwtUserAdapter((User) userDetails);
    if (!jwtService.isTokenValid(jwt, jwtUser)) {
      throw new InvalidTokenException("Invalid token for user " + userEmail);
    }
    // Validate token against user details

    // Create authentication token and set it in SecurityContext
    UsernamePasswordAuthenticationToken authToken =
        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
    SecurityContextHolder.getContext().setAuthentication(authToken);
  }
}
