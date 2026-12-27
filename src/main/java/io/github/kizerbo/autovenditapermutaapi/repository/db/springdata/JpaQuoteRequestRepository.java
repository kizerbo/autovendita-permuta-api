package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;


// This interface extends JpaRepository to provide CRUD operations for QuoteRequest entities.

public interface JpaQuoteRequestRepository extends JpaRepository<QuoteRequest, Long> {
	
	Boolean existsByCarConfigId(Long CarConfigId);
	
	// "_" serve per navigare nella relazione: pickupLocation -> id
	// equivalente a: quoteRequest.getPickupLocation().getId()
	// Spring Data JPA interpreta questo metodo come una query che cerca QuoteRequest in base all'id del pickupLocation associato.
	// se non ci fosse "_", Spring Data JPA cercherebbe un campo chiamato "pickupLocation_Id" direttamente nella tabella QuoteRequest, che non esiste.
	List<QuoteRequest> findByPickupLocation_Id(Long pickupLocationId);

	List<QuoteRequest> findByCarConfigUserId(Long userId);
	
	List <QuoteRequest> findByCarConfigUserUsernameOrderByCreatedAtDesc(String username);
	
	@EntityGraph(attributePaths = {
		    "carConfig",
		    "carConfig.car",
		    "carConfig.car.carImages"
		})
	Optional <QuoteRequest> findByIdAndCarConfigUserUsername(Long quoteId, String username);

	Long countByCarConfigUserUsername(String username);
	
	
	// Recupera una pagina di preventivi applicando i filtri valorizzati.
	// La ricerca controlla il testo nella marca e nel modello dell'auto configurata.
	
	@EntityGraph(attributePaths = {"carConfig", "carConfig.car"})
	@Query("""
			
	    SELECT q FROM QuoteRequest q
	    JOIN q.carConfig cfg
	    JOIN cfg.car car
	    WHERE (:status IS NULL OR q.status = :status) 
			AND (:quoteType IS NULL OR q.quoteType = :quoteType)
			AND (:userId IS NULL OR cfg.user.id = :userId)
			AND (:brand = '' OR LOWER(car.brand) = LOWER(:brand))
			AND (:pickupLocationId IS NULL OR q.pickupLocation.id = :pickupLocationId)
			AND (:search = '' OR LOCATE ( LOWER(:search) , LOWER(CONCAT( CONCAT(car.brand, ' ') ,  car.model))) > 0)
	    
	    """)
	Page <QuoteRequest> findQuoteByFilters(
			@Param("status") QuoteStatus status,
			@Param("quoteType") QuoteType quoteType,
			@Param("userId") Long userId,
		    @Param("brand") String brand,
		    @Param("pickupLocationId") Long pickupLocationId,
		    @Param("search") String search,
		    Pageable pageable
	);
	
	
	// Recupera il dettaglio del preventivo per ID, stato e tipo,
	// caricando configurazione, utente, auto, permuta e immagini.
	
	@EntityGraph(attributePaths = {
	        "carConfig",
	        "carConfig.user",
	        "carConfig.car",
	        "tradeInVehicle",
	        "tradeInVehicle.images"
	})
	Optional<QuoteRequest> findByIdAndStatusAndQuoteType(Long quoteId, QuoteStatus status, QuoteType quoteType);
	        
	        
	        
	
}
