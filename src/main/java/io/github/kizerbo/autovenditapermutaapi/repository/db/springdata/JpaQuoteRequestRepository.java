package io.github.kizerbo.autovenditapermutaapi.repository.db.springdata;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;


// This interface extends JpaRepository to provide CRUD operations for QuoteRequest entities.

public interface JpaQuoteRequestRepository extends JpaRepository<QuoteRequest, Long> {
	
	Boolean existsByCarConfigId(Long CarConfigId);
	
	// "_" serve per navigare nella relazione: pickupLocation -> id
	// equivalente a: quoteRequest.getPickupLocation().getId()
	// Spring Data JPA interpreta questo metodo come una query che cerca QuoteRequest in base all'id del pickupLocation associato.
	// se non ci fosse "_", Spring Data JPA cercherebbe un campo chiamato "pickupLocation_Id" direttamente nella tabella QuoteRequest, che non esiste.
	List<QuoteRequest> findByPickupLocation_Id(Long pickupLocationId);

	List<QuoteRequest> findByCarConfigUserId(Long userId);

}
