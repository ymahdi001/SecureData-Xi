package fr.univ.pd2s.backend.config;

import fr.univ.pd2s.backend.model.User;
import fr.univ.pd2s.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

  @Value("${admin.username}")
  private String adminUsername;

  @Value("${admin.password}")
  private String adminPassword;

  @Bean
  CommandLineRunner createDefaultAdmin(
      UserRepository userRepository, PasswordEncoder passwordEncoder) {
    return args -> {
      if (userRepository.findByUsername(adminUsername).isEmpty()) {
        User admin =
            User.builder()
                .username(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .build();
        userRepository.save(admin);
        System.out.println("✅ Default admin created: " + adminPassword);
      }
    };
  }
}
