package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import org.springframework.data.jpa.repository.JpaRepository;
import io.github.kizerbo.autovenditapermutaapi.domain.Car;

// JPA repository interface for Car entity
public interface JpaCarRepository extends JpaRepository<Car, Long> {

	Boolean existsByBrandAndModel(String brand, String model);

}