package fr.univ.pd2s.backend.config;

import static org.junit.jupiter.api.Assertions.*;

import fr.univ.pd2s.backend.model.User;
import fr.univ.pd2s.backend.repository.UserRepository;
import fr.univ.pd2s.backend.utils.Role;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

class AdminInitializerTest {

  private static final String ADMIN_USERNAME = "admin";
  private static final String ADMIN_PASSWORD = "password";
  private static final String EMPTY_STRING = "";
  private static final String ENCODED_PASSWORD = "encoded-password";
  private static final long DATABASE_EMPTY = 0L;
  private static final long DATABASE_NOT_EMPTY = 5L;

  private ApplicationContext context;
  private UserRepository userRepository;
  private PasswordEncoder passwordEncoder;
  private AdminInitializer initializer;

  @BeforeEach
  void setup() {
    context = Mockito.mock(ApplicationContext.class);
    userRepository = Mockito.mock(UserRepository.class);
    passwordEncoder = Mockito.mock(PasswordEncoder.class);
    initializer = new AdminInitializer();
  }

  // ------------------------------
  // Negative test: Admin not created, missing credentials
  // ------------------------------
  @Test
  void testAdminNotSet() {
    ReflectionTestUtils.setField(initializer, "adminUsername", EMPTY_STRING);
    ReflectionTestUtils.setField(initializer, "adminPassword", EMPTY_STRING);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_NOT_EMPTY);
    Mockito.when(passwordEncoder.encode(Mockito.anyString())).thenReturn(ENCODED_PASSWORD);

    try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
      initializer.createDefaultAdmin(userRepository, passwordEncoder, context);

      mocked.verify(() -> SpringApplication.exit(Mockito.eq(context), Mockito.any()));
      Mockito.verify(userRepository, Mockito.never()).save(Mockito.any(User.class));
    }
  }

  // ------------------------------
  // Positive test: Admin created when database is empty
  // ------------------------------
  @Test
  void testAdminCreatedWhenDatabaseEmpty() {
    ReflectionTestUtils.setField(initializer, "adminUsername", ADMIN_USERNAME);
    ReflectionTestUtils.setField(initializer, "adminPassword", ADMIN_PASSWORD);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_EMPTY);
    Mockito.when(passwordEncoder.encode(Mockito.anyString())).thenReturn(ENCODED_PASSWORD);

    initializer.createDefaultAdmin(userRepository, passwordEncoder, context);

    Mockito.verify(userRepository, Mockito.times(1))
        .save(
            Mockito.argThat(
                user ->
                    user.getUsername().equals(ADMIN_USERNAME)
                        && user.getPassword().equals(ENCODED_PASSWORD)
                        && user.getRole() == Role.ADMIN));
  }

  // ------------------------------
  // Negative test: Admin not created if database already has users
  // ------------------------------
  @Test
  void testAdminNotCreatedIfDatabaseNotEmpty() {
    ReflectionTestUtils.setField(initializer, "adminUsername", ADMIN_USERNAME);
    ReflectionTestUtils.setField(initializer, "adminPassword", ADMIN_PASSWORD);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_NOT_EMPTY);

    initializer.createDefaultAdmin(userRepository, passwordEncoder, context);

    Mockito.verify(userRepository, Mockito.never()).save(Mockito.any(User.class));
  }

  @Test
  void testAdminNotCreatedwithNullCredentials() {
    ReflectionTestUtils.setField(initializer, "adminUsername", null);
    ReflectionTestUtils.setField(initializer, "adminPassword", null);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_EMPTY);

    initializer.createDefaultAdmin(userRepository, passwordEncoder, context);

    Mockito.verify(userRepository, Mockito.never()).save(Mockito.any(User.class));
  }

  @Test
  void testInitializeAdminBeanExecutesCreateDefaultAdmin() throws Exception {
    ReflectionTestUtils.setField(initializer, "adminUsername", ADMIN_USERNAME);
    ReflectionTestUtils.setField(initializer, "adminPassword", ADMIN_PASSWORD);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_EMPTY);
    Mockito.when(passwordEncoder.encode(Mockito.anyString())).thenReturn(ENCODED_PASSWORD);

    // Appel du CommandLineRunner
    initializer.initializeAdmin(userRepository, passwordEncoder, context).run();

    Mockito.verify(userRepository, Mockito.times(1)).save(Mockito.any(User.class));
  }

  @Test
  void testAdminNotSetPrintsMessage() {
    ReflectionTestUtils.setField(initializer, "adminUsername", EMPTY_STRING);
    ReflectionTestUtils.setField(initializer, "adminPassword", EMPTY_STRING);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_NOT_EMPTY);

    PrintStream originalOut = System.out;
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outContent));

    try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
      initializer.createDefaultAdmin(userRepository, passwordEncoder, context);
      String output = outContent.toString();
      assertTrue(output.contains("❌ Admin username or password not set"));
    } finally {
      System.setOut(originalOut);
    }
  }

  @Test
  void testAdminUsernameSetPasswordEmpty() {
    ReflectionTestUtils.setField(initializer, "adminUsername", ADMIN_USERNAME);
    ReflectionTestUtils.setField(initializer, "adminPassword", EMPTY_STRING);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_EMPTY);

    try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
      initializer.createDefaultAdmin(userRepository, passwordEncoder, context);
      mocked.verify(() -> SpringApplication.exit(Mockito.eq(context), Mockito.any()));
      Mockito.verify(userRepository, Mockito.never()).save(Mockito.any(User.class));
    }
  }

  @Test
  void testAdminUsernameEmptyPasswordSet() {
    ReflectionTestUtils.setField(initializer, "adminUsername", EMPTY_STRING);
    ReflectionTestUtils.setField(initializer, "adminPassword", ADMIN_PASSWORD);

    Mockito.when(userRepository.count()).thenReturn(DATABASE_EMPTY);

    try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
      initializer.createDefaultAdmin(userRepository, passwordEncoder, context);
      mocked.verify(() -> SpringApplication.exit(Mockito.eq(context), Mockito.any()));
      Mockito.verify(userRepository, Mockito.never()).save(Mockito.any(User.class));
    }
  }
}
