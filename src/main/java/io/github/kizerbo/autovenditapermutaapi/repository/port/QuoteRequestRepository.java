package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;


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

}

