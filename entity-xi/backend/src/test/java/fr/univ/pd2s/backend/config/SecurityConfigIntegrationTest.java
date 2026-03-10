package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.univ.pd2s.backend.model.AuthenticationResponse;
import fr.univ.pd2s.backend.security.AuthenticationService;
import fr.univ.pd2s.backend.security.JwtFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityConfigIntegrationTest {

  // -------------------- CONSTANTS --------------------
  private static final String URL_LOGIN = "/auth/login";
  private static final String URL_FETCH = "/fetch";
  private static final String URL_PRIVATE = "/private/resource";

  private static final String TEST_USERNAME = "test";
  private static final String TEST_PASSWORD = "123456";

  private static final String JSON_LOGIN_PAYLOAD =
      String.format("{\"username\":\"%s\",\"password\":\"%s\"}", TEST_USERNAME, TEST_PASSWORD);

  private static final String JSON_FETCH_PAYLOAD = "{\"hash1\":\"value1\",\"hash2\":\"value2\"}";

  // -------------------- AUTOWIRED --------------------
  @Autowired private MockMvc mockMvc;

  @Autowired private SecurityFilterChain filterChain;

  @MockitoBean private JwtFilter jwtFilter;

  @MockitoBean private AuthenticationService authenticationService;

  // -------------------- SETUP --------------------
  @BeforeEach
  void setup() throws Exception {
    // Mock AuthenticationService to always return a fake JWT token
    Mockito.when(authenticationService.authenticate(Mockito.any()))
        .thenReturn(new AuthenticationResponse("fake-jwt-token"));

    // Mock JwtFilter to pass all requests
    Mockito.doAnswer(
            invocation -> {
              FilterChain chain = invocation.getArgument(2);
              chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
              return null;
            })
        .when(jwtFilter)
        .doFilter(Mockito.any(), Mockito.any(), Mockito.any());
  }

  // -------------------- TESTS --------------------
  @Test
  void securityFilterChainIsCreated() {
    assertNotNull(filterChain);
  }

  @Test
  void publicPostUrlsShouldBeAccessibleWithoutAuthentication() throws Exception {
    // /auth/login
    mockMvc
        .perform(post(URL_LOGIN).contentType("application/json").content(JSON_LOGIN_PAYLOAD))
        .andExpect(status().isOk());

    // /fetch
    mockMvc
        .perform(post(URL_FETCH).contentType("application/json").content(JSON_FETCH_PAYLOAD))
        .andExpect(status().isOk());
  }

  @Test
  void protectedPostUrlsShouldReturnUnauthorizedWithoutUser() throws Exception {
    mockMvc
        .perform(post(URL_PRIVATE).contentType("application/json"))
        .andExpect(status().isUnauthorized());
  }
}
