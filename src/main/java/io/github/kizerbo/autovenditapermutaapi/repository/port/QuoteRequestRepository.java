package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;


// This interface defines the contract for a repository that manages QuoteRequest entities. 
//It provides methods for saving a QuoteRequest, checking if a QuoteRequest exists by its associated CarConfigId,
//and finding a QuoteRequest by its unique identifier (QuoteRequestId). 
//The implementation of this interface will handle the actual data storage and retrieval logic,
//allowing for flexibility in how QuoteRequests are persisted (e.g., using a database, in-memory storage, etc.).


public interface  QuoteRequestRepository {
	
	List <QuoteRequest> findAll();	
	
	QuoteRequest save (QuoteRequest quoteRequest);
	
	Boolean existsByCarConfigId(Long CarConfigId);
	
	Optional <QuoteRequest> findById(Long  QuoteRequestId);
	
	List<QuoteRequest> findByPickupLocation_Id(Long pickupLocationId);

	List <QuoteRequest> findByCarConfigUserId(Long userId);	
	
	//lista tutti i preventivi di un utente dato il suo username
    List<QuoteRequest> findAllByUsername(String username);
    
	// Recupera il dettaglio del preventivo tramite il suo id,
	// verificando anche che appartenga all'utente autenticato tramite username.
    Optional <QuoteRequest> findDetailsByIdAndUsername(Long quoteId, String username);
    
    Long countByUsername(String username);
    
    // Recupera i preventivi con filtri opzionali per stato e tipo.
    Page <QuoteRequest> findQuoteByFilters(QuoteStatus status, QuoteType quoteType, Long userId, String brand, Long pickupLocationId,String search, int page, int size);
    
    // Recupera il dettaglio del preventivo per ID, stato e tipo.	
    Optional<QuoteRequest> findByIdAndStatusAndQuoteType(Long quoteId, QuoteStatus status, QuoteType quoteType);

}

