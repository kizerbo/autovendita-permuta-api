package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;


import io.github.kizerbo.autovenditapermutaapi.domain.Car;

public interface CarRepository {
	
	List<Car> findAll();

    // Il profilo CSV ricava le marche dal proprio catalogo.
    default List<String> findDistinctBrands() {
        return findAll().stream()
                .map(Car::getBrand)
                .filter(brand -> brand != null && !brand.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    Optional<Car> findById(Long id);
    Car save(Car car); 
    void deleteAll();
    Boolean existsByBrandAndModel(String brand, String model);
  
    // Ricerca le automobili applicando filtri opzionali per testo,
    // marca, categoria, alimentazione e cambio.
    // page indica l'indice della pagina richiesta (a partire da 0).
    // size indica il numero massimo di automobili per pagina.
    // Restituisce una Page<Car> contenente i risultati della ricerca
    // e le informazioni sulla paginazione.
  	Page<Car> searchCars(String search, String brand, String category, String fuel, String gearbox, int page, int size);
}



