package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto;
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
	
	public List<User> findAll(){
		return jpaRepo.findAll();
	}
	
	// Recupera le opzioni utente (ID e username), applicando
	// eventualmente il filtro sui preventivi in base allo stato
	// e al tipo specificati, delegando l'interrogazione al repository JPA.
	public List<UserOptionDto> findUserOptions(Boolean onlyPendingTradeIns, QuoteStatus status, QuoteType quoteType ){
		return jpaRepo.findUserOptions(onlyPendingTradeIns, status, quoteType);
	}

	
}