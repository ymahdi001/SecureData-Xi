package fr.pd2s.backend.security;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.model.JwtUserAdapter;
import fr.pd2s.backend.model.User;
import fr.univ.pd2s.common_auth.model.JwtUser;
import fr.univ.pd2s.common_auth.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

class JwtFilterTest {

    private JwtFilter jwtFilter;

    @Mock private JwtService jwtService;
    @Mock private UserDetailsService userDetailsService;
    @Mock private FilterChain filterChain;

    private MockHttpServletResponse response;

    private static final String SECURED_ENDPOINT = ApiEndpoints.SEARCH;
    private static final String USER_MAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        jwtFilter = new JwtFilter(jwtService, userDetailsService);
        response = new MockHttpServletResponse();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private MockHttpServletRequest createRequest(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath(path);
        return request;
    }

    // Utility method to create a valid user
    private User createUser(String email) {
        User user = new User();
        user.setId("1");
        user.setUsername(email);
        user.setPassword("password123");
        return user;
    }

    @Test
    void shouldSkipFilter_WhenAuthEndpoint() throws ServletException, IOException {
        MockHttpServletRequest request = createRequest(ApiEndpoints.LOGIN);

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoMoreInteractions(jwtService, userDetailsService);
    }

    @Test
    void shouldSkipFilter_WhenNoAuthorizationHeader() throws ServletException, IOException {
        MockHttpServletRequest request = createRequest(SECURED_ENDPOINT);

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoMoreInteractions(jwtService, userDetailsService);
    }

    @Test
    void shouldSkipFilter_WhenAuthorizationHeaderIsNotBearer() throws ServletException, IOException {
        MockHttpServletRequest request = createRequest(SECURED_ENDPOINT);
        request.addHeader(HttpHeaders.AUTHORIZATION, "Basic abcdefg");

        jwtFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoMoreInteractions(jwtService, userDetailsService);
    }

    @Test
    void shouldAuthenticate_WhenTokenIsValid() throws ServletException, IOException {
        // -------------------- Arrange --------------------
        // Create a real JwtService with secret key and expiration
        JwtService realJwtService =
                new JwtService("1fGueh53kT1kT4zUvAn4m5+vZl9D2Z+UcZ7gEdcCqUM=", 3600000);

        // Create a real user
        User user = createUser(USER_MAIL);

        // Adapter for the token
        JwtUser jwtUser = new JwtUserAdapter(user);

        // Generate a real valid token
        String token = realJwtService.generateToken(jwtUser);

        // Prepare the HTTP request with the Authorization header
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setServletPath(SECURED_ENDPOINT);
        request.addHeader(HttpHeaders.AUTHORIZATION, JwtFilter.BEARER_PREFIX + token);

        // Mock the UserDetailsService to return our user
        when(userDetailsService.loadUserByUsername(user.getUsername())).thenReturn(user);

        // -------------------- Act --------------------
        // Call the filter using the real JwtService to validate the token
        JwtFilter filter = new JwtFilter(realJwtService, userDetailsService);
        filter.doFilter(request, response, filterChain);

        // -------------------- Assert --------------------
        // Verify that the user is authenticated
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(user, SecurityContextHolder.getContext().getAuthentication().getPrincipal());

        // Verify that the filter chain was called
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void shouldReturn401_WhenTokenInvalid() throws ServletException, IOException {
        MockHttpServletRequest request = createRequest(SECURED_ENDPOINT);
        request.addHeader(HttpHeaders.AUTHORIZATION, JwtFilter.BEARER_PREFIX + "invalid.token");

        User user = createUser(USER_MAIL);

        when(jwtService.extractUsername(anyString())).thenReturn(USER_MAIL);
        when(userDetailsService.loadUserByUsername(USER_MAIL)).thenReturn(user);
        when(jwtService.isTokenValid(anyString(), any(JwtUserAdapter.class))).thenReturn(false);

        jwtFilter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpServletResponse.SC_UNAUTHORIZED, response.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
}
