 package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.CarConfig;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaCarConfigRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarConfigRepository;

@Repository
public class DbCarConfigrepository implements CarConfigRepository {


	private final JpaCarConfigRepository jpa;
	
	public DbCarConfigrepository(JpaCarConfigRepository jpa) {
		this.jpa = jpa;
	}
	
	@Override
	public CarConfig save(CarConfig config) {
		return jpa.save(config);
	}

	@Override
	public List<CarConfig> findAllByUserId(Long userId) {
		return jpa.findByUserIdOrderByCreatedAtDesc(userId);
	}
	
	
	@Override
	public Optional<CarConfig> findById(Long id) {
		return jpa.findById(id);
	}

	@Override
	public void deleteAll() {
		jpa.deleteAll();
		
	}

	@Override
	public void deleteByIdAndUsername(Long configId, String username) {
		jpa.deleteByIdAndUser_Username(configId, username);
		
	}
	
	
	@Override
	public List<CarConfig> findAllByUsername(String username) {
		return jpa.findByUserUsernameOrderByCreatedAtDesc(username);
	}

	@Override
	public Optional<CarConfig> findByIdAndUsername(Long id, String username) {
		return jpa.findByIdAndUserUsername(id, username);
	}

	@Override
	public Optional<CarConfig> findSummaryByIdAndUsername(Long id, String username) {
		return jpa.findWithSummaryByIdAndUserUsername(id, username);
	}

	@Override
	public Long countByUsername(String username) {
		return jpa.countByUserUsername(username);
	}
	
	
	
	
}

