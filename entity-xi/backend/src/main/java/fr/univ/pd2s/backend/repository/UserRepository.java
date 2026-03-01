package fr.univ.pd2s.backend.repository;

import fr.univ.pd2s.backend.model.User;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {
  /**
   * Find a user by username.
   *
   * @param username username to search
   * @return Optional<User>
   */
  Optional<User> findByUsername(String username);

  /**
   * Check if a username already exists.
   *
   * @param username username to check
   * @return true if exists
   */
  boolean existsByUsername(String username);
}
