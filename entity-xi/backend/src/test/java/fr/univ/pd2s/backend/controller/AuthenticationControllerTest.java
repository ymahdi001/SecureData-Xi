package fr.univ.pd2s.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.univ.pd2s.backend.config.ApiEndoints;
import fr.univ.pd2s.backend.config.SecurityConfig;
import fr.univ.pd2s.backend.model.AuthenticationRequest;
import fr.univ.pd2s.backend.model.AuthenticationResponse;
import fr.univ.pd2s.backend.model.UserRequest;
import fr.univ.pd2s.backend.security.AuthenticationService;
import fr.univ.pd2s.common_auth.exception.UsernameAlreadyExistsException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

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

  @MockitoBean private AuthenticationService authenticationService;

  @Autowired private ObjectMapper objectMapper;

  @Nested
  class LoginTests {
    @Test
    void login_ShouldReturnAuthenticationResponse_WhenCredentialsAreValid() throws Exception {
      AuthenticationRequest request = new AuthenticationRequest(USER_EMAIL, USER_PASSWORD);
      AuthenticationResponse response = new AuthenticationResponse("fake-jwt-token");
      when(authenticationService.authenticate(any(AuthenticationRequest.class)))
          .thenReturn(response);

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.LOGIN)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.token").value("fake-jwt-token"));

      verify(authenticationService)
          .authenticate(
              argThat(
                  req ->
                      USER_EMAIL.equals(req.username()) && USER_PASSWORD.equals(req.password())));
    }

    @Test
    void login_ShouldReturnUnauthorized_WhenCredentialsAreInvalid() throws Exception {
      AuthenticationRequest request = new AuthenticationRequest(WRONG_EMAIL, WRONG_PASSWORD);
      when(authenticationService.authenticate(request))
          .thenThrow(new BadCredentialsException("Invalid username or password"));

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.LOGIN)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isUnauthorized())
          .andExpect(jsonPath("$.error").value("AUTH_ERROR"));

      verify(authenticationService)
          .authenticate(
              argThat(
                  req ->
                      WRONG_EMAIL.equals(req.username()) && WRONG_PASSWORD.equals(req.password())));
    }
  }

  @Nested
  class RegisterTests {
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createUser_ShouldReturnCreated_WhenUserIsRegistered() throws Exception {
      UserRequest request = new UserRequest(NEW_USER_EMAIL, USER_PASSWORD);

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.REGISTER)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isCreated());

      verify(authenticationService)
          .createUser(
              argThat(
                  req ->
                      NEW_USER_EMAIL.equals(req.username())
                          && USER_PASSWORD.equals(req.password())));
    }

    @Test
    void createUser_ShouldReturnUnauthorized_WhenNoAuthentication() throws Exception {
      UserRequest request = new UserRequest(NEW_USER_EMAIL, USER_PASSWORD);

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.REGISTER)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isUnauthorized());

      verify(authenticationService, never()).createUser(any(UserRequest.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createUser_ShouldReturnBadRequest_WhenPasswordIsEmpty() throws Exception {
      UserRequest request = new UserRequest(NEW_USER_EMAIL, "");

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.REGISTER)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));

      verify(authenticationService, never()).createUser(any(UserRequest.class));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createUser_ShouldReturnBadRequest_WhenUsernameExists() throws Exception {
      UserRequest request = new UserRequest(NEW_USER_EMAIL, USER_PASSWORD);
      doThrow(new UsernameAlreadyExistsException("Username already exists"))
          .when(authenticationService)
          .createUser(any(UserRequest.class));

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.REGISTER)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.error").value("USERNAME_DUPLICATE"));

      verify(authenticationService).createUser(any(UserRequest.class));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void createUser_ShouldReturnForbidden_WhenUserIsNotAdmin() throws Exception {
      UserRequest request = new UserRequest(NEW_USER_EMAIL, USER_PASSWORD);

      mockMvc
          .perform(
              post(ApiEndoints.API_BASE + ApiEndoints.REGISTER)
                  .contentType(MediaType.APPLICATION_JSON)
                  .content(objectMapper.writeValueAsString(request)))
          .andExpect(status().isForbidden());

      verify(authenticationService, never()).createUser(any(UserRequest.class));
    }
  }
}
