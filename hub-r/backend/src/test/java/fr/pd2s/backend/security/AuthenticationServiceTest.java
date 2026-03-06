package fr.pd2s.backend.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.pd2s.backend.model.*;
import fr.pd2s.backend.repository.UserRepository;
import fr.univ.pd2s.common_auth.exception.UsernameAlreadyExistsException;
import fr.univ.pd2s.common_auth.model.JwtUser;
import fr.univ.pd2s.common_auth.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthenticationServiceTest {

    // -------------------- Constants --------------------
    private static final String EXISTING_USERNAME = "existing@example.com";
    private static final String NEW_USERNAME = "newuser@example.com";
    private static final String TEST_USERNAME = "test@example.com";
    private static final String TEST_PASSWORD = "password123";
    private static final String HASHED_PASSWORD = "hashed-password";
    private static final String JWT_TOKEN = "fake-jwt-token";

    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserRepository userRepository;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    @InjectMocks private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -------------------- Positive test: authenticate --------------------
    @Test
    void authenticate_ShouldReturnToken_WhenCredentialsAreValid() {
        // Arrange
        AuthenticationRequest request = new AuthenticationRequest(TEST_USERNAME, TEST_PASSWORD);

        User user = new User();
        user.setId("1");
        user.setUsername(TEST_USERNAME);
        user.setPassword(TEST_PASSWORD);

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(user);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(auth);

        // Use any(JwtUser.class) so Mockito matches the new adapter created inside the service
        when(jwtService.generateToken(any(JwtUser.class))).thenReturn(JWT_TOKEN);

        // Act
        AuthenticationResponse response = authenticationService.authenticate(request);

        // Assert
        assertNotNull(response);
        assertEquals(JWT_TOKEN, response.token());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService).generateToken(any(JwtUser.class));
    }

    // -------------------- Negative test: authenticate --------------------
    @Test
    void authenticate_ShouldThrowException_WhenCredentialsAreInvalid() {
        // Arrange
        AuthenticationRequest request = new AuthenticationRequest("user", "wrongpass");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Bad credentials"));

        // Act & Assert
        RuntimeException exception =
                assertThrows(RuntimeException.class, () -> authenticationService.authenticate(request));
        assertEquals("Bad credentials", exception.getMessage());
    }

    // -------------------- Positive test: createUser --------------------
    @Test
    void createUser_ShouldSaveUser_WhenUsernameDoesNotExist() {
        // Arrange
        UserRequest request = new UserRequest(NEW_USERNAME, TEST_PASSWORD);

        when(userRepository.existsByUsername(NEW_USERNAME)).thenReturn(false);
        when(passwordEncoder.encode(TEST_PASSWORD)).thenReturn(HASHED_PASSWORD);

        // Act
        authenticationService.createUser(request);

        // Assert
        verify(userRepository).existsByUsername(NEW_USERNAME);
        verify(passwordEncoder).encode(TEST_PASSWORD);
        verify(userRepository)
                .save(
                        argThat(
                                user ->
                                        user.getUsername().equals(NEW_USERNAME)
                                                && user.getPassword().equals(HASHED_PASSWORD)));
    }

    // -------------------- Negative test: createUser --------------------
    @Test
    void createUser_ShouldThrowException_WhenUsernameAlreadyExists() {
        // Arrange
        UserRequest request = new UserRequest(EXISTING_USERNAME, TEST_PASSWORD);

        when(userRepository.existsByUsername(EXISTING_USERNAME)).thenReturn(true);

        // Act & Assert
        UsernameAlreadyExistsException exception =
                assertThrows(
                        UsernameAlreadyExistsException.class, () -> authenticationService.createUser(request));

        assertEquals("Username already exists: " + EXISTING_USERNAME, exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }
}
