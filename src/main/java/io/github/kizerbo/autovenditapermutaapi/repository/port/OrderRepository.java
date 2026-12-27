package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;

import io.github.kizerbo.autovenditapermutaapi.domain.Order;
import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;

public interface OrderRepository {

	Order save (Order order);
	
	List <Order> findAllForBackoffice();
	
    Page<Order> findOrdersByFilters(
            OrderStatus status,
            Long userId,
            String brand,
            Long pickupLocationId,
            String search,
            int page,
            int size
    );

	Optional <Order> findById(Long orderId);
	
	//lista tutti i preventivi di un utente dato il suo username
    List<Order> findAllByUsername(String username);
    
	// Recupera il dettaglio del preventivo tramite il suo id,
	// verificando anche che appartenga all'utente autenticato tramite username.
    Optional <Order> findDetailsByIdAndUsername(Long OderId, String username);
    
    Long countByUsername(String username);
    
    boolean existsByQuoteRequest_Id(Long quoteRequestId);
    
}

