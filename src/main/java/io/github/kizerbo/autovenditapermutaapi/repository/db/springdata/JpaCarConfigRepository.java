package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.kizerbo.autovenditapermutaapi.domain.CarConfig;

public interface JpaCarConfigRepository extends JpaRepository<CarConfig, Long> {

	List<CarConfig> findByUserIdOrderByCreatedAtDesc(Long userId);
	
	void deleteByIdAndUser_Username(Long configId, String username);
	
	
	//per la lista delle configurazioni auto di un utente
	// Recupera tutte le configurazioni auto associate a un username specifico
	// Ordina i risultati in ordine decrescente in base alla data di creazione
	
	List <CarConfig> findByUserUsernameOrderByCreatedAtDesc(String username);
	
	//clicando su una configurazione auto specifica
	// Trova una configurazione auto per ID(CArConfig) e username dell'utente
	//si puo fare cosi perche c'e la relazione tra CarConfig e User
	
	Optional<CarConfig> findByIdAndUserUsername(Long id, String username);
	
	//per il resoconto dettagliato della configurazione auto
	// Recupera una configurazione auto con i dettagli necessari per il riepilogo
	// Utilizza EntityGraph per caricare in modo efficiente le relazioni necessarie
	//perche altrimenti non le entita joinate(car, optionals ecc) sarebbero lazy e non caricate
	//e withsummary non è un chiave di jpa repository standard,è un metodo personalizzato
	//withsummary viene ignorato da jpa repository riprendendo solo il nome del metodo findByIdAndUserUsername
	
	//@EntityGraph(attributePaths = {"car", "car.imageUrls", "car.Colors", "car.OptionalIds", "optionals"})
	//@EntityGraph(attributePaths = {"car", "car.carImages", "car.colors", "car.optionals", "optionals"})
	@EntityGraph(attributePaths = {
		    "car",
		    "optionals"
		})
	Optional<CarConfig> findWithSummaryByIdAndUserUsername(Long id, String username);
	
	//restituisce il numero totale di configurazione per questo utente
	Long countByUserUsername(String username);
	
	
}