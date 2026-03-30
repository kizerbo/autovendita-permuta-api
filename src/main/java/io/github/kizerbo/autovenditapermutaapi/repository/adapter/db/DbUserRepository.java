package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaUserRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;

@Repository
public class DbUserRepository implements UserRepository {

    private final JpaUserRepository jpaRepo;

    public DbUserRepository(JpaUserRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

	@Override
	public Optional<User> findByUsername(String username) {
		return jpaRepo.findByUsername(username);
	}
	
	@Override
	public Optional<User> findIdByUsername(String username) {
		return jpaRepo.findIdByUsername(username);
	}


	@Override
	public User save(User user) {
		return jpaRepo.save(user);
	}

	@Override
	public boolean existsByUsername(String username) {
		return jpaRepo.existsByUsername(username);
	}

	
   
}