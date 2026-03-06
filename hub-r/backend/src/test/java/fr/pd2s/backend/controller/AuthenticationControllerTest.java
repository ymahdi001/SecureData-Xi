package fr.pd2s.backend.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fr.pd2s.backend.config.SecurityConfig;
import fr.pd2s.backend.model.AuthenticationRequest;
import fr.pd2s.backend.model.AuthenticationResponse;
import fr.pd2s.backend.model.UserRequest;
import fr.pd2s.backend.security.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Unit tests for AuthenticationController. Tests both positive and negative cases for login and
 * register endpoints.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
// @TestPropertySource(properties = "spring.security.enabled=false")
@ActiveProfiles("test")
class AuthenticationControllerTest {

    // =======================
    // Constants
    // =======================
    private static final String USER_EMAIL = "user@example.com";
    private static final String USER_PASSWORD = "password";
    private static final String WRONG_EMAIL = "wrong@example.com";
    private static final String WRONG_PASSWORD = "badpassword";
    private static final String NEW_USER_EMAIL = "newuser@example.com";

    @Autowired private MockMvc mockMvc;

    @Mock private AuthenticationService authenticationService;

    @InjectMocks private AuthenticationController authenticationController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // =======================
    // Positive Tests
    // =======================

    @Test
    void login_ShouldReturnAuthenticationResponse_WhenCredentialsAreValid() {
        // Arrange
        AuthenticationRequest request = new AuthenticationRequest(USER_EMAIL, USER_PASSWORD);
        AuthenticationResponse response = new AuthenticationResponse("fake-jwt-token");
        when(authenticationService.authenticate(request)).thenReturn(response);

        // Act
        ResponseEntity<AuthenticationResponse> result = authenticationController.login(request);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("fake-jwt-token", result.getBody().token());
        verify(authenticationService).authenticate(request);
    }

    @Test
    void createUser_ShouldReturnCreated_WhenUserIsRegistered() {
        // Arrange
        UserRequest request = new UserRequest(NEW_USER_EMAIL, USER_PASSWORD);

        // Act
        ResponseEntity<Void> result = authenticationController.createUser(request);

        // Assert
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        verify(authenticationService).createUser(request);
    }

    // =======================
    // Negative Tests
    // =======================

    @Test
    void login_ShouldThrow_WhenCredentialsAreInvalid() {
        // Arrange: wrong credentials
        AuthenticationRequest request = new AuthenticationRequest(WRONG_EMAIL, WRONG_PASSWORD);
        when(authenticationService.authenticate(request))
                .thenThrow(new BadCredentialsException("Invalid username or password"));

        // Act & Assert: expect BadCredentialsException
        BadCredentialsException ex =
                assertThrows(BadCredentialsException.class, () -> authenticationController.login(request));
        assertEquals("Invalid username or password", ex.getMessage());
        verify(authenticationService).authenticate(request);
    }

    @Test
    void createUser_ShouldThrow_WhenPasswordIsEmpty() {
        // Arrange: empty password
        UserRequest request = new UserRequest(NEW_USER_EMAIL, "");
        doThrow(new IllegalArgumentException("Password cannot be empty"))
                .when(authenticationService)
                .createUser(request);

        // Act & Assert: expect IllegalArgumentException
        IllegalArgumentException ex =
                assertThrows(
                        IllegalArgumentException.class, () -> authenticationController.createUser(request));
        assertEquals("Password cannot be empty", ex.getMessage());
        verify(authenticationService).createUser(request);
    }
}
