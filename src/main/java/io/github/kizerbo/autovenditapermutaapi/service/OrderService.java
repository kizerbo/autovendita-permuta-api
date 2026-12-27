package io.github.kizerbo.autovenditapermutaapi.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.kizerbo.autovenditapermutaapi.common.CommonUtils;
import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.CarConfig;
import io.github.kizerbo.autovenditapermutaapi.domain.Order;
import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.AdminOrderSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderCreateDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderCreateResponseDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderListDto;
import io.github.kizerbo.autovenditapermutaapi.dto.PaymentResponseDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteListItemDto;
import io.github.kizerbo.autovenditapermutaapi.exception.ResourceNotFoundException;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarConfigRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OrderRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.QuoteRequestRepository;

@Service
public class OrderService {
	
	private final OrderRepository orderRepo;
	private final QuoteRequestRepository quoterepo;
	private final CarConfigRepository carConfigRepo;
	private final CommonUtils commonUtils;
	
	public OrderService(OrderRepository orderRepo, QuoteRequestRepository quoterepo,
						CarConfigRepository carConfigRepo, CommonUtils commonUtils) {
		this.orderRepo = orderRepo;
		this.quoterepo = quoterepo;
		this.carConfigRepo = carConfigRepo;
		this.commonUtils = commonUtils;
		
	}




	public OrderCreateResponseDto createOrder (OrderCreateDto dto, Long userId) {
		
		//validazione input
		
		if(dto == null) throw new IllegalArgumentException("data mancante");
		if(dto.quoteRequestId() == null) throw new IllegalArgumentException("preventivo id  mancante");
		if(dto.accontoPagato() == null) throw new IllegalArgumentException("preventivo id  mancante");
		
		Optional<QuoteRequest> qrOptional = quoterepo.findById(dto.quoteRequestId());
		if(qrOptional.isEmpty()) throw new IllegalArgumentException("Preventivo non trovato");
		
		QuoteRequest qr = qrOptional.get();
		
		BigDecimal minimumDeposit = commonUtils.calculateMinimumDeposit(qr.getFinalPrice());

		
		// L'acconto non può essere inferiore al minimo richiesto
		if (dto.accontoPagato().compareTo(minimumDeposit) < 0) {
		    throw new IllegalArgumentException(
		        "L'acconto minimo è " + minimumDeposit + " €"
		    );
		}
		
		// L'acconto non può superare il prezzo totale del preventivo
		if (dto.accontoPagato().compareTo(qr.getFinalPrice()) > 0) {
		    throw new IllegalArgumentException(
		        "L'acconto non può superare il prezzo totale di "
		        + qr.getFinalPrice() + " €"
		    );
		}
		
		// a parte la validazione  di nullita, recuperiamo anche l'entita CarConfig perche ci serve creare la QuoteRequest
		CarConfig cfg = carConfigRepo.findById(qr.getCarConfig().getId())
				.orElseThrow(() -> new IllegalArgumentException("carConfigId non valido"));
		
		// sicurezza : validazione che il carConfigId appartenga all'utente corrente, altrimenti potrebbe essere 
		// un tentativo di accesso a dati di altri utentikiz
		if(cfg.getUser().getId() != userId) throw new IllegalArgumentException("carConfigId non appartiene all'utente corrente");
		
		// Se tutte le validazioni passano, possiamo procedere con la creazione della Order
		
		Order order = new Order();
		
		order.setQuoteRequest(qr);
		order.setDataConsegna(LocalDateTime.now().plusDays(30));
		order.setAccontoPagato(dto.accontoPagato());
		
		// Calcola quanto resta da pagare dopo l'acconto
		BigDecimal restoDaPagare =
		        qr.getFinalPrice().subtract(dto.accontoPagato());
		
		order.setSaldoRimanente(restoDaPagare);
	
		if (restoDaPagare.compareTo(BigDecimal.ZERO) == 0) {
			
		    order.setStatoOrdine(OrderStatus.READY);
		    
		} else {
			
		    order.setStatoOrdine(OrderStatus.NOT_READY);
		}
		
		orderRepo.save(order);
		
		
		return new OrderCreateResponseDto(
				
				order.getId(),
				order.getQuoteRequest().getId(),
				order.getAccontoPagato(),
				order.getSaldoRimanente(),
				order.getCreatedAt(),
				order.getDataConsegna(),
				order.getStatoOrdine()
				
				);
				
	}	
	
	
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<OrderListDto> getAdminOrdersByFilters(
            OrderStatus status,
            Long userId,
            String brand,
            Long pickupLocationId,
            String search,
            int page
    ) {
        if (page < 0) {
            throw new IllegalArgumentException("La pagina deve essere maggiore o uguale a zero.");
        }

        return orderRepo.findOrdersByFilters(
                status,
                userId,
                normalizeFilter(brand),
                pickupLocationId,
                normalizeFilter(search),
                page,
                20
        ).map(this::toOrderListItem);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public AdminOrderSummaryDto getAdminOrderSummary(Long orderId) {
        Order order = orderRepo.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Ordine non trovato"));

        // Dal preventivo arrivano il cliente, il totale e la sede.
        QuoteRequest quote = order.getQuoteRequest();
        PickupLocation pickupLocation = quote.getPickupLocation();

        return new AdminOrderSummaryDto(
                order.getId(),
                quote.getId(),
                quote.getCarConfig().getUser().getUsername(),
                order.getCreatedAt(),
                order.getStatoOrdine(),
                quote.getFinalPrice(),
                order.getAccontoPagato(),
                order.getSaldoRimanente(),
                order.getDataConsegna(),
                pickupLocation.getCity(),
                pickupLocation.getAddress()
        );
    }

    public List<OrderListDto> listOrders(String username) {
        return orderRepo.findAllByUsername(username)
                .stream()
                .map(this::toOrderListItem)
                .toList();
    }

    private OrderListDto toOrderListItem(Order order) {
        Car car = order.getQuoteRequest().getCarConfig().getCar();
        return new OrderListDto(order.getId(), commonUtils.label(car));
    }

    private String normalizeFilter(String value) {
        return value == null ? "" : value.trim();
    }
	
	
	public OrderDetailsDto orderDetails (Long id, String username) {
		Order order = orderRepo.findDetailsByIdAndUsername(id, username)
				.orElseThrow(() -> new IllegalArgumentException("ordine non trovato"));
		
		Car car = order.getQuoteRequest().getCarConfig().getCar();
		String imageUrl = commonUtils.firstImage(car);
		BigDecimal saldoRimanente = order.getSaldoRimanente();
		
		return new OrderDetailsDto(
				id,
				saldoRimanente,
				order.getDataConsegna(),
				order.getStatoOrdine(),
				imageUrl
				);
		
	}




	public PaymentResponseDto payBalance(Long orderId, String username) {

	    Order order = orderRepo.findById(orderId)
	            .orElseThrow(() ->
	                    new IllegalArgumentException("Ordine non trovato")
	            );

	    // Verifica che l'ordine appartenga all'utente autenticato
	    if (!order.getQuoteRequest()
	            .getCarConfig()
	            .getUser()
	            .getUsername()
	            .equals(username)) {

	        throw new IllegalArgumentException(
	                "Non sei autorizzato a pagare questo ordine"
	        );
	    }
	    
	    
  
	    // Evita un secondo pagamento
	    if (order.getStatoOrdine() == OrderStatus.READY) {
	        throw new IllegalArgumentException(
	                "L'ordine è già stato pagato"
	        );
	    }

	    // Pagamento dell'intero saldo rimanente
	    order.setSaldoRimanente(BigDecimal.ZERO);
	    order.setStatoOrdine(OrderStatus.READY);

	    orderRepo.save(order);
	    

	    PaymentResponseDto response = new PaymentResponseDto(
	            order.getSaldoRimanente(),
	            order.getStatoOrdine()
	    );

	    return response;
	}
		
}























