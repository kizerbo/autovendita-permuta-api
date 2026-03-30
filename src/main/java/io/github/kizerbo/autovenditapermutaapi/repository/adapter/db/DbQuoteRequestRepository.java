package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;
import io.github.kizerbo.autovenditapermutaapi.repository.db.springdata.JpaQuoteRequestRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.QuoteRequestRepository;


// This class implements the QuoteRequestRepository interface and serves as an adapter to interact with the database using JPA.
@Repository
public class DbQuoteRequestRepository implements QuoteRequestRepository {

	private final JpaQuoteRequestRepository jpa;;

	public DbQuoteRequestRepository(JpaQuoteRequestRepository jpa) {
		this.jpa = jpa;
	}

	@Override
	public QuoteRequest save(QuoteRequest quoteRequest) {
		return jpa.save(quoteRequest);
	}

	@Override
	public Boolean existsByCarConfigId(Long carConfigId) {
		return jpa.existsByCarConfigId(carConfigId);
	}

	@Override
	public Optional<QuoteRequest> findById(Long QuoteRequestId) {
		return jpa.findById(QuoteRequestId);
	}
	
	@Override
	public List <QuoteRequest> findAll(){
		return jpa.findAll();
	}

	@Override
	public List<QuoteRequest> findByPickupLocation_Id(Long pickupLocationId) {
	    return jpa.findByPickupLocation_Id(pickupLocationId);
	}

	@Override
	public List<QuoteRequest> findByCarConfigUserId(Long userId) {
		return jpa.findByCarConfigUserId(userId);
	}
		
	
}
