package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.Optional;
import java.util.Set;

import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;

import java.util.List;

// Repository interface for managing OptionalItem entities
public interface OptionalRepository {
	
	List<OptionalItem> findAll();
	Optional <OptionalItem> findById(Long id);
	List<OptionalItem> findByIds(Set <Long> ids);
	OptionalItem save(OptionalItem optionalItem);
	Boolean existsByNameAndDescription(String Name, String description);
	void deleteAll();

}
