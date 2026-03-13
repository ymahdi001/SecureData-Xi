package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class BeansConfigTest {

  private final UserDetailsService userDetailsService = mock(UserDetailsService.class);
  private final BeansConfig beansConfig = new BeansConfig(userDetailsService);

  @Test
  void shouldCreatePasswordEncoder() {
    PasswordEncoder encoder = beansConfig.passwordEncoder();

    assertNotNull(encoder);
    assertEquals("BCryptPasswordEncoder", encoder.getClass().getSimpleName());
  }

  @Test
  void shouldCreateAuthenticationProvider() {
    AuthenticationProvider provider = beansConfig.authenticationProvider();

    assertNotNull(provider);
    assertEquals("DaoAuthenticationProvider", provider.getClass().getSuperclass().getSimpleName());
  }

  @Test
  void shouldCreateAuthenticationManager() throws Exception {

    AuthenticationConfiguration configuration = mock(AuthenticationConfiguration.class);
    AuthenticationManager manager = mock(AuthenticationManager.class);

    when(configuration.getAuthenticationManager()).thenReturn(manager);

    AuthenticationManager result = beansConfig.authenticationManager(configuration);

    assertNotNull(result);
    assertEquals(manager, result);
  }

  @Test
  void shouldInjectPasswordEncoderIntoDaoAuthenticationProvider() throws Exception {
    DaoAuthenticationProvider provider =
        (DaoAuthenticationProvider) beansConfig.authenticationProvider();

    // Reflection to call the protected getPasswordEncoder method
    Method getPasswordEncoderMethod =
        DaoAuthenticationProvider.class.getDeclaredMethod("getPasswordEncoder");
    getPasswordEncoderMethod.setAccessible(true);

    Object encoder = getPasswordEncoderMethod.invoke(provider);

    assertNotNull(encoder);
    assertEquals(BCryptPasswordEncoder.class, encoder.getClass());
  }

  @Test
  void shouldThrowRuntimeExceptionWhenAuthenticationManagerFails() throws Exception {
    AuthenticationConfiguration configuration = mock(AuthenticationConfiguration.class);

    // Use a RuntimeException instead of checked Exception
    when(configuration.getAuthenticationManager())
        .thenThrow(new RuntimeException("Test exception"));

    RuntimeException ex =
        assertThrows(
            RuntimeException.class, () -> beansConfig.authenticationManager(configuration));

    assertEquals("Test exception", ex.getMessage());
  }
}
