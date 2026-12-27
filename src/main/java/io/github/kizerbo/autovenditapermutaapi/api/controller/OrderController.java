package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderCreateDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderCreateResponseDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderListDto;
import io.github.kizerbo.autovenditapermutaapi.dto.PaymentResponseDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;
import io.github.kizerbo.autovenditapermutaapi.service.OrderService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepo;

    public OrderController(OrderService orderService, UserRepository userRepo) {
        this.orderService = orderService;
        this.userRepo = userRepo;
    }

    @PostMapping
    public ResponseEntity<OrderCreateResponseDto> createOrder(
            @Valid @RequestBody OrderCreateDto dto,
            Principal principal) {
    	
    	String username = principal.getName();

		User user = userRepo.findByUsername(username)
		        .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));

		Long userId = user.getId();

    	OrderCreateResponseDto response =
                orderService.createOrder(dto, userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    
    @GetMapping
	public List<OrderListDto> listItemOrders(Principal principal){
		return orderService.listOrders(principal.getName());
	}
    
    @GetMapping("/{id}")
	public OrderDetailsDto orderDetais(@PathVariable Long id, Principal principal) {
		return orderService.orderDetails(id, principal.getName());
	}
    
    // PATCH perché aggiorniamo parzialmente un ordine esistente
    // (saldo e stato), senza creare una nuova risorsa come tipicamente avviene con POST.
    
    @PatchMapping("/{orderId}/pay-balance")
    public PaymentResponseDto payBalance(
            @PathVariable Long orderId,
            Principal principal) {

        return orderService.payBalance(
            orderId,
            principal.getName()
        );
    }
    
}