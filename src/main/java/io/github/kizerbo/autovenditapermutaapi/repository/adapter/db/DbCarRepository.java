package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaCarRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarRepository;

@Repository
@Profile("db") // attivo solo nel profilo "db" -> applicazione.properties
public class DbCarRepository implements CarRepository {
	
	private final JpaCarRepository jpa;
	
	public DbCarRepository(JpaCarRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public List<Car> findAll() {
		return jpa.findAll();
	}

	@Override
	public Optional<Car> findById(Long id) {
		return jpa.findById(id);	
	}
	
	

	@Override
	public Boolean existsByBrandAndModel(String brand, String model) {
		return jpa.existsByBrandAndModel(brand, model);
	}	

	@Override
	public Car save(Car car) {
		return jpa.save(car);
	}

	@Override
	public void deleteAll() {
		jpa.deleteAll();
		
	}

	
	
}
