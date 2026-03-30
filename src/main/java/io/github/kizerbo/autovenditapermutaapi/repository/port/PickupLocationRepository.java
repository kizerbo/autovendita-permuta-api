package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;


// This interface defines the contract for a repository that manages PickupLocation entities.

public interface PickupLocationRepository {
	
	Optional <PickupLocation> findById(Long PickupLocationId);
	
	List <PickupLocation> findAll();
	
	PickupLocation save(PickupLocation pickupLocation);

}
