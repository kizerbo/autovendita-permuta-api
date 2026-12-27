package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
import io.github.kizerbo.autovenditapermutaapi.dto.AdminOrderSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.AdminQuoteSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCreatedResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalCreatedResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalPageDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderListDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OrderPageDto;
import io.github.kizerbo.autovenditapermutaapi.dto.PickupLocationCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuotePageDto;
import io.github.kizerbo.autovenditapermutaapi.dto.UserListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto;
import io.github.kizerbo.autovenditapermutaapi.service.AdminService;
import io.github.kizerbo.autovenditapermutaapi.service.OrderService;
import io.github.kizerbo.autovenditapermutaapi.service.QuoteService;
import io.github.kizerbo.autovenditapermutaapi.service.UserQueryService;

// Controller per gestire le operazioni amministrative, come la creazione di optional e auto.

@RestController
@RequestMapping("/api/admin")
public class AdminController {
	
	private final AdminService adminService;
	private final UserQueryService userQueryService;
	private final QuoteService quoteService;
    private final OrderService orderService;

    public AdminController(
            AdminService adminService,
            UserQueryService userQueryService,
            QuoteService quoteService,
            OrderService orderService
    ) {
        this.adminService = adminService;
        this.userQueryService = userQueryService;
        this.quoteService = quoteService;
        this.orderService = orderService;
    }
	
	
	
	
	// Endpoint per creare un nuovo optional con immagine. Richiede il ruolo ADMIN.
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping(value = "/optionals" , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public OptionalCreatedResponse createOptional(
			
			@RequestPart("data") OptionalCreateRequest data,
			
			/**required indica se quella parte della richiesta deve essere obbligatoriamente presente oppure no.
			* in questo caso, se photo è obbligatoria, Spring controllerà che la richiesta contenga effettivamente
			* una parte chiamata "photo" e che non sia vuota. Se manca o è vuota, Spring restituirà 
			* un errore 400 Bad Request al client, indicando che la richiesta non è valida.
			* quando non è specificato, il valore predefinito di required è true
			*/
			@RequestPart(value = "photo", required = true) MultipartFile photo
			) {
		return adminService.createOptional(data, photo);
	}
	
	
	
	// Endpoint per creare una nuova auto con immagini. Richiede il ruolo ADMIN.
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping(value = "/cars", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public CarCreatedResponse createCar(
			
			@RequestPart("data") CarCreateRequest data,
			@RequestPart(value = "photos") List<MultipartFile> photos
			) {
		
		return adminService.createCar(data, photos);
	}
	
	

	// Endpoint per creare una nuova pickup location. Richiede il ruolo ADMIN.
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping(value = "/pickup-locations", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Long> createPickupLocation(@RequestBody PickupLocationCreateRequest data) {
		Long id = adminService.createPickupLocation(data);
		
		//ResponseEntity.ok() è un metodo statico di Spring che serve a creare una risposta HTTP con status 200 (OK).
		//Il corpo della risposta sarà il valore passato come argomento a ok(), in questo caso l'id della nuova pickup location creata.
		return ResponseEntity.ok(id);
		
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/optionals")
	public OptionalPageDto getOptionals(
		
		@RequestParam(defaultValue = "") String search,
		@RequestParam(defaultValue = "") int page ) {
		
		Page<OptionalItemDto> result = adminService.searchOptionals(search, page);
		
		return new OptionalPageDto (
				result.getContent(),
				result.getNumber(),
				result.getTotalPages()
				
				);
		
	}
	

	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/users")
	public List<UserListItemDto> getUsers(){
		return adminService.listUsers();		
	}
	
	// Carica tutti gli utenti per il filtro dei preventivi dell'admin.
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/quotes/users")
	public List<UserOptionDto> getQuoteUserOptions() {
	    return userQueryService.listAllUserOptions();
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/quotes")
	public QuotePageDto getQuotesForAmin(
			
			@RequestParam(required = false) QuoteStatus status,	
			@RequestParam(required = false) QuoteType quoteType,					
	        @RequestParam(required = false) Long userId,
	        @RequestParam(required = false) String brand,
	        @RequestParam(required = false) Long pickupLocationId,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page
	        
	 ) {    
		Page<QuoteListItemDto> result = quoteService.getQuoteByFilters(status, quoteType , userId, brand, pickupLocationId, search, page);
		
		return new QuotePageDto(
				result.getContent(),
				result.getNumber(),
				result.getTotalPages()
		);
	}
	
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/orders")
    public OrderPageDto getAdminOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Long pickupLocationId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page
    ) {
        Page<OrderListDto> result = orderService.getAdminOrdersByFilters(
                status, userId, brand, pickupLocationId, search, page
        );

        return new OrderPageDto(result.getContent(), result.getNumber(), result.getTotalPages());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/orders/{id}")
    public AdminOrderSummaryDto getAdminOrderSummary(@PathVariable Long id) {
        return orderService.getAdminOrderSummary(id);
    }

    // Restituisce il resoconto del preventivo selezionato dall'admin.
    @PreAuthorize("hasRole('ADMIN')")
	@GetMapping("/quotes/{id}")
	public AdminQuoteSummaryDto getAdminQuoteSummary(@PathVariable Long id) {
	    return quoteService.getAdminQuoteSummary(id);
	}
}
