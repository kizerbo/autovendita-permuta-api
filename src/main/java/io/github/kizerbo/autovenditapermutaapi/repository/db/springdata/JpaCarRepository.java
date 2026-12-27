package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;

// JPA repository interface for Car entity
public interface JpaCarRepository extends JpaRepository<Car, Long> {

	Boolean existsByBrandAndModel(String brand, String model);

    // Legge soltanto le marche presenti nel catalogo.
    @Query("""
            SELECT DISTINCT car.brand FROM Car car
            WHERE TRIM(car.brand) <> ''
            ORDER BY car.brand
            """)
    List<String> findDistinctBrands();
	
	
	// Ricerca paginata delle automobili attraverso marca e modello.
	// CONCAT unisce marca e modello, mentre LOCATE verifica
	// la presenza del testo cercato nella stringa risultante.
	// LOWER permette confronti senza distinguere maiuscole e minuscole.
	// I filtri sono facoltativi: se il parametro è una stringa vuota,
	// la relativa condizione viene ignorata.
	// @Param associa i parametri Java ai parametri nominati della query.
	// Pageable gestisce la paginazione e l'ordinamento.

	@Query("""
			SELECT 	car FROM Car car
			WHERE (:search = ''  OR LOCATE (LOWER(:search), LOWER(CONCAT(CONCAT(car.brand, ' '), car.model)))>0)
			AND (:brand = '' OR LOWER(:brand) = LOWER(car.brand))
			AND (:category = '' OR LOWER(car.category) = LOWER(:category))
		    AND (:fuel = '' OR LOWER(car.fuel) = LOWER(:fuel))
		    AND (:gearbox = '' OR LOWER(car.gearbox) = LOWER(:gearbox))

			""")
	Page<Car> searchCars(
			
			@Param("search") String search,
			@Param("brand") String brand,
			@Param("category") String category,
	        @Param("fuel") String fuel,
	        @Param("gearbox") String gearbox,
	        Pageable pageable
			
			);
}