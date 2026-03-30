package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;

public interface CarRepository {
  List<Car> findAll();
  Optional<Car> findById(Long id);
  Car save(Car car); 
  void deleteAll();
  Boolean existsByBrandAndModel(String brand, String model);
  
  
}



