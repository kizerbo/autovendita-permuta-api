package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.Optional;

import io.github.kizerbo.autovenditapermutaapi.domain.User;

public interface UserRepository {
	Optional<User> findIdByUsername(String username);
    Optional<User> findByUsername(String username);
    User save(User user);
    boolean existsByUsername(String username);
}