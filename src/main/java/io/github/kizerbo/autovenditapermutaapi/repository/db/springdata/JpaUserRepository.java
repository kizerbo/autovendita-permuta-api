package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.kizerbo.autovenditapermutaapi.domain.User;

public interface JpaUserRepository extends JpaRepository<User, Long>{
	
	//save and findById sono gia definiti in JpaRepository quindi 
	// non serve ridefinirli qui
	Optional<User> findByUsername(String username);
	Optional<User> findIdByUsername(String username);
	boolean existsByUsername(String username);
}