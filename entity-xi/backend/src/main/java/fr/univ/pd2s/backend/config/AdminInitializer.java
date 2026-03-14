package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.backend.model.User;
import fr.univ.pd2s.backend.repository.UserRepository;
import fr.univ.pd2s.backend.utils.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

/**
 * AdminInitializer is responsible for creating a default admin user when the application starts.
 *
 * <p>It reads the admin username and password from application properties: - admin.username -
 * admin.password
 *
 * <p>If the properties are missing, the application will exit. If the UserRepository is empty, a
 * default admin user will be created with the provided credentials.
 *
 * <p>This class is used mainly for initial setup in a fresh deployment.
 */
@Configuration
public class AdminInitializer {

  @Value("${admin.username:}")
  private String adminUsername;

  @Value("${admin.password:}")
  private String adminPassword;

  @Bean
  CommandLineRunner initializeAdmin(
      UserRepository userRepository, PasswordEncoder passwordEncoder, ApplicationContext context) {
    return args -> createDefaultAdmin(userRepository, passwordEncoder, context);
  }

  void createDefaultAdmin(
      UserRepository userRepository, PasswordEncoder passwordEncoder, ApplicationContext context) {
    if (!StringUtils.hasText(adminUsername) || !StringUtils.hasText(adminPassword)) {
      SpringApplication.exit(context, () -> 0);
      System.out.println(
          "❌ Admin username or password not set in application.properties. Application will stop.");
      return;
    }
    if (userRepository.count() == 0) {
      User admin =
          User.builder()
              .username(adminUsername)
              .password(passwordEncoder.encode(adminPassword))
              .role(Role.ADMIN)
              .build();
      userRepository.save(admin);
    }
  }
}
