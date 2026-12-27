package io.github.kizerbo.autovenditapermutaapi.repository.adapter.db;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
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
	
	@Override
	public List<QuoteRequest> findAllByUsername(String username) {
		return jpa.findByCarConfigUserUsernameOrderByCreatedAtDesc(username);
	}

	@Override
	public Optional <QuoteRequest> findDetailsByIdAndUsername(Long quoteId, String username) {
		return jpa.findByIdAndCarConfigUserUsername(quoteId, username);
	}

	@Override
	public Long countByUsername(String username) {
		return jpa.countByCarConfigUserUsername(username);
	}
	
	@Override
	public Page<QuoteRequest> findQuoteByFilters(QuoteStatus status, QuoteType quoteType, Long userId, String brand, Long pickupLocationId,String search, int page, int size) {
		
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt" , "id"));
		return jpa.findQuoteByFilters(status, quoteType, userId, brand, pickupLocationId, search, pageable);
	}

	@Override
	public Optional<QuoteRequest> findByIdAndStatusAndQuoteType(Long quoteId, QuoteStatus status, QuoteType quoteType) {
		return jpa.findByIdAndStatusAndQuoteType(quoteId, status, quoteType);
	}
		
	
}
