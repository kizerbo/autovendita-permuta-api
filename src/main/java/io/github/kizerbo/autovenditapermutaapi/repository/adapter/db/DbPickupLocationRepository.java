package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaPickupLocationRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.PickupLocationRepository;


// This class is an implementation of the PickupLocationRepository interface that uses a JPA repository to interact with the database.
@Repository
public class DbPickupLocationRepository implements PickupLocationRepository {
	


	private final JpaPickupLocationRepository jpa;;
	
	public DbPickupLocationRepository(JpaPickupLocationRepository jpa) {
		this.jpa = jpa;
	}
	
	@Override
	public Optional<PickupLocation> findById(Long id) {
		return  jpa.findById(id); 
	}

	@Override
	public List<PickupLocation> findAll() {
		return jpa.findAll();
	}

	
	@Override
	public PickupLocation save(PickupLocation pickupLocation) {
		return jpa.save(pickupLocation);
	}
}
