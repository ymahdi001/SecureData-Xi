package fr.pd2s.backend.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.pd2s.backend.config.ApiEndpoints;
import fr.pd2s.backend.model.AuthenticationRequest;
import fr.pd2s.backend.model.AuthenticationResponse;
import fr.pd2s.backend.model.User;
import fr.pd2s.backend.model.UserRequest;
import fr.pd2s.backend.repository.UserRepository;
import fr.univ.pd2s.common_auth.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AuthenticationControllerE2ETest {
    // =======================
    // Constants
    // =======================
    private static final String ADMIN_USERNAME = "admin@example.com";
    private static final String ADMIN_PASSWORD = "adminpass";
    private static final String LOGIN_USER = "loginuser@example.com";
    private static final String LOGIN_PASSWORD = "password123";
    private static final String UNKNOWN_USER = "unknown@example.com";
    private static final String WRONG_PASSWORD = "wrongpassword";
    private static final String NEW_USER = "newuser@example.com";
    public static final String BEARER_PREFIX = "Bearer ";

    @Autowired private MockMvc mockMvc;

    @Autowired private UserRepository userRepository;

    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private JwtService jwtService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        // Clean the database before each test
        userRepository.deleteAll();
    }

    // =======================
    // Positive Tests
    // =======================
    @Test
    void loginUser_ShouldAuthenticateSuccessfully() throws Exception {
        // Arrange: create a user
        User user =
                User.builder()
                        .username(LOGIN_USER)
                        .password(passwordEncoder.encode(LOGIN_PASSWORD))
                        .build();
        userRepository.save(user);

        AuthenticationRequest loginRequest = new AuthenticationRequest(LOGIN_USER, LOGIN_PASSWORD);
        String loginJson = objectMapper.writeValueAsString(loginRequest);

        // Act
        MvcResult result =
                mockMvc
                        .perform(post(ApiEndpoints.LOGIN).contentType(MediaType.APPLICATION_JSON).content(loginJson))
                        .andExpect(status().isOk())
                        .andReturn();

        // Assert: token must not be blank
        String responseJson = result.getResponse().getContentAsString();
        AuthenticationResponse response =
                objectMapper.readValue(responseJson, AuthenticationResponse.class);
        assertThat(response.token()).isNotBlank();
    }

    @Test
    void registerUser_ShouldCreateUser_WithRealAdminToken() throws Exception {
        // Arrange: create admin
        User admin =
                User.builder()
                        .username(ADMIN_USERNAME)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .build();
        userRepository.save(admin);

        // Login as admin to get JWT token
        AuthenticationRequest loginRequest = new AuthenticationRequest(ADMIN_USERNAME, ADMIN_PASSWORD);
        String loginJson = objectMapper.writeValueAsString(loginRequest);

        MvcResult loginResult =
                mockMvc
                        .perform(post(ApiEndpoints.LOGIN).contentType(MediaType.APPLICATION_JSON).content(loginJson))
                        .andExpect(status().isOk())
                        .andReturn();

        AuthenticationResponse loginResponse =
                objectMapper.readValue(
                        loginResult.getResponse().getContentAsString(), AuthenticationResponse.class);
        String realToken = loginResponse.token();

        // Call /register with token
        UserRequest newUser = new UserRequest(NEW_USER, LOGIN_PASSWORD);
        String registerJson = objectMapper.writeValueAsString(newUser);

        mockMvc
                .perform(
                        post(ApiEndpoints.REGISTER)
                                .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + realToken)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registerJson))
                .andExpect(status().isCreated());

        // Assert: new user saved
        assertThat(userRepository.findByUsername(NEW_USER)).isPresent();
    }

    // =======================
    // Negative Tests
    // =======================

    @Test
    void loginUser_ShouldFailWithWrongPassword() throws Exception {
        User user =
                User.builder()
                        .username(LOGIN_USER)
                        .password(passwordEncoder.encode(LOGIN_PASSWORD))
                        .build();
        userRepository.save(user);

        AuthenticationRequest loginRequest = new AuthenticationRequest(LOGIN_USER, WRONG_PASSWORD);
        String loginJson = objectMapper.writeValueAsString(loginRequest);

        mockMvc
                .perform(post(ApiEndpoints.LOGIN).contentType(MediaType.APPLICATION_JSON).content(loginJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginUser_ShouldFailWithUnknownUser() throws Exception {
        AuthenticationRequest loginRequest = new AuthenticationRequest(UNKNOWN_USER, LOGIN_PASSWORD);
        String loginJson = objectMapper.writeValueAsString(loginRequest);

        mockMvc
                .perform(post(ApiEndpoints.LOGIN).contentType(MediaType.APPLICATION_JSON).content(loginJson))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerUser_ShouldFail_WhenNoToken() throws Exception {
        UserRequest request = new UserRequest(NEW_USER, LOGIN_PASSWORD);
        String json = objectMapper.writeValueAsString(request);

        mockMvc
                .perform(post(ApiEndpoints.REGISTER).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerUser_ShouldFail_WithInvalidToken() throws Exception {
        UserRequest request = new UserRequest(NEW_USER, LOGIN_PASSWORD);
        String json = objectMapper.writeValueAsString(request);

        mockMvc
                .perform(
                        post(ApiEndpoints.REGISTER)
                                .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + "invalid-token")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                .andExpect(status().isUnauthorized());
    }
}
