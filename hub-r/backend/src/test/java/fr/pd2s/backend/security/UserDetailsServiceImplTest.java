package fr.pd2s.backend.security;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import fr.pd2s.backend.model.User;
import fr.pd2s.backend.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class UserDetailsServiceImplTest {

    private static final String TEST_USERNAME = "test@example.com";
    private static final String TEST_PASSWORD = "password123";

    @Mock private UserRepository userRepository;

    @InjectMocks private UserDetailsServiceImpl userDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        testUser = User.builder().id("1").username(TEST_USERNAME).password(TEST_PASSWORD).build();
    }

    @Test
    void loadUserByUsername_ShouldReturnUser_WhenUserExists() {
        // Arrange
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.of(testUser));

        // Act
        UserDetails userDetails = userDetailsService.loadUserByUsername(TEST_USERNAME);

        // Assert
        assertNotNull(userDetails);
        assertEquals(TEST_USERNAME, userDetails.getUsername());
        assertEquals(TEST_PASSWORD, userDetails.getPassword());

        verify(userRepository, times(1)).findByUsername(TEST_USERNAME);
    }

    @Test
    void loadUserByUsername_ShouldThrow_WhenUserDoesNotExist() {
        // Arrange
        when(userRepository.findByUsername(TEST_USERNAME)).thenReturn(Optional.empty());

        // Act & Assert
        UsernameNotFoundException exception =
                assertThrows(
                        UsernameNotFoundException.class,
                        () -> userDetailsService.loadUserByUsername(TEST_USERNAME));

        assertEquals("Invalid username or password", exception.getMessage());
        verify(userRepository).findByUsername(TEST_USERNAME);
    }

    @Test
    void save_ShouldReturnSavedUser() {
        // Arrange
        when(userRepository.save(testUser)).thenReturn(testUser);

        // Act
        User savedUser = userDetailsService.save(testUser);

        // Assert
        assertNotNull(savedUser);
        assertEquals(TEST_USERNAME, savedUser.getUsername());
        verify(userRepository).save(testUser);
    }
}
