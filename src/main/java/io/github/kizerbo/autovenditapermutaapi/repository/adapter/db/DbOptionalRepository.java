package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaOptionalRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OptionalRepository;

@Repository
@Profile("db") // attivo solo nel profilo "db" -> applicazione.properties
public class DbOptionalRepository implements OptionalRepository {	
	
	private final JpaOptionalRepository jpa;
	
	public DbOptionalRepository(JpaOptionalRepository jpa) {
		this.jpa = jpa;
	}
	
	public List<OptionalItem> findAll () {
		return jpa.findAll();
	}
	
	public Optional<OptionalItem> findById (Long id) {
		return jpa.findById(id);	
	}
	
	public List<OptionalItem> findByIds(Set<Long> ids) {
		return jpa.findByIdIn(ids);
	}
	
	public Boolean existsByNameAndDescription(String name, String description) {
		return jpa.existsByNameAndDescription(name, description);
	}
	
	public void deleteAll() {
		jpa.deleteAll();
		
	}
	
	public OptionalItem save(OptionalItem optionalItem) {
		return jpa.save(optionalItem);
	}

}

