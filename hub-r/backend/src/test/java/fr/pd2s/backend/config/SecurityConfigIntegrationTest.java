package fr.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.pd2s.backend.model.AuthenticationResponse;
import fr.pd2s.backend.security.AuthenticationService;
import fr.pd2s.backend.security.JwtFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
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

  // -------------------- AUTOWIRED --------------------
  @Autowired private MockMvc mockMvc;
  @MockitoBean private AuthenticationService authenticationService;
  @Autowired private SecurityFilterChain filterChain;

  @MockitoBean private JwtFilter jwtFilter;

  // -------------------- SETUP --------------------
  @BeforeEach
  void setup() throws Exception {
    // Mock JwtFilter to pass all requests
    Mockito.doAnswer(
            invocation -> {
              FilterChain chain = invocation.getArgument(2);
              chain.doFilter(invocation.getArgument(0), invocation.getArgument(1));
              return null;
            })
        .when(jwtFilter)
        .doFilter(Mockito.any(), Mockito.any(), Mockito.any());

    // Mock AuthenticationService to return a fake JWT token
    Mockito.when(authenticationService.authenticate(Mockito.any()))
        .thenReturn(new AuthenticationResponse("fake-jwt-token"));
  }

  @Test
  void securityFilterChainIsCreated() {
    assertNotNull(filterChain);
  }

  // ------------------------------
  // Positive tests: endpoints accessible without authentication
  // ------------------------------
  @Nested
  class PositiveTests {

    @Test
    void whitelistEndpointsAccessible() throws Exception {
      // POST endpoint
      mockMvc
          .perform(
              post("/api/auth/login")
                  .contentType("application/json")
                  .content("{\"username\":\"test\",\"password\":\"123456\"}"))
          .andExpect(status().isOk());
    }
  }

  // ------------------------------
  // Negative tests: endpoints require authentication
  // ------------------------------
  @Nested
  class NegativeTests {

    @Test
    void protectedEndpointsReturnUnauthorizedWithoutUser() throws Exception {
      mockMvc.perform(get("/api/protected/resource")).andExpect(status().isUnauthorized());
    }
  }
}
