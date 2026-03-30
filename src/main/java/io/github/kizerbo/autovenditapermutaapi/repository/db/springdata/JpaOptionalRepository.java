package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.Collection;
import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;

// JPA repository interface for OptionalItem entity
public interface JpaOptionalRepository extends JpaRepository<OptionalItem, Long> {
	
	//In -> collection<T> permette di fare una query con una lista di valori
	List<OptionalItem> findByIdIn(Collection<Long> ids);
	Boolean existsByNameAndDescription(String name, String description);
	 	
}
