package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.FinalizeQuoteDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteBackOfficeDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteCreateDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuotePageDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteResponseDto;
import io.github.kizerbo.autovenditapermutaapi.dto.UserOptionDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;
import io.github.kizerbo.autovenditapermutaapi.service.QuoteService;
import io.github.kizerbo.autovenditapermutaapi.service.UserQueryService;

@RestController
@RequestMapping("/api/quotes")
// Controller per gestire le richieste relative alle quotazioni (quote)
public class QuoteController {
	
	private final QuoteService quoteService;
	private final UserRepository userRepository;
	private final UserQueryService userQueryService;

	
	public QuoteController(QuoteService quoteService, UserRepository userRepository, UserQueryService userQueryService) {
		this.quoteService = quoteService;
		this.userRepository = userRepository;
		this.userQueryService = userQueryService;
	}
	
	
	@GetMapping
	public List<QuoteListItemDto> listItemQuotes(Principal principal){
		return quoteService.listQuotes(principal.getName());
	}
	
	
	
	
	// Recupera i dettagli di un preventivo tramite il suo id.
	// Principal rappresenta l'utente autenticato: getName() restituisce il suo username.
	// Passiamo sia id che username al service per recuperare il preventivo
	// assicurandoci che appartenga all'utente attualmente autenticato.
	@GetMapping("/{id}")
	public QuoteDetailsDto quoteDetais(@PathVariable Long id, Principal principal) {
		return quoteService.quoteDetails(id, principal.getName());
	}
	
	
	
	
	// Endpoint per creare una nuova quotazione, accetta dati multipart (QuoteCreateDto e immagini) e restituisce un QuoteResponseDto in formato JSON
	
	/**
	 * consumes = MediaType.MULTIPART_FORM_DATA_VALUE per indicare che il metodo accetta dati multipart,
	 * in particolare un oggetto QuoteCreateDto e una lista di immagini
	 * produces = MediaType.APPLICATION_JSON_VALUE per indicare che la risposta sarà in formato JSON, rappresentata da QuoteResponseDto
	*/
	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
				 produces = MediaType.APPLICATION_JSON_VALUE)
	public QuoteResponseDto createQuote(
			
			Principal principal,
			@RequestPart("data") QuoteCreateDto dto,
			
			//required indica se quella parte della richiesta deve essere obbligatoriamente presente oppure no.
		    @RequestPart(value="images", required=false) List<MultipartFile> images
			
			) {
		String username = principal.getName();

		User user = userRepository.findByUsername(username)
		        .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));

		Long userId = user.getId();
		
		return quoteService.createQuote(dto, images, userId);
	}
	
	
	
	// Recupera i preventivi per il backoffice con filtri opzionali
	// per stato e tipo, riservato ad ADMIN e SEGRETARY.
	
	@PreAuthorize("hasAnyRole('ADMIN', 'SEGRETARY')")
	@GetMapping("/backoffice")
	public QuotePageDto getQuotesForBackOffice(
			
	        @RequestParam(required = false) Long userId,
	        @RequestParam(required = false) String brand,
	        @RequestParam(required = false) Long pickupLocationId,
	        @RequestParam(required = false) String search,
	        @RequestParam(defaultValue = "0") int page
	        
	 ) {    
		Page<QuoteListItemDto> result = quoteService.getQuoteByFilters(QuoteStatus.PENDING, null, userId, brand, pickupLocationId, search, page);
		
		return new QuotePageDto(
				result.getContent(),
				result.getNumber(),
				result.getTotalPages()
		);
	}
	
	
	
	// Endpoint per ottenere i dettagli di una quotazione specifica per il backoffice, restituisce un QuoteBackOfficeDetailsDto
	@PreAuthorize("hasAnyRole('ADMIN', 'SEGRETARY')")
	@GetMapping("/backoffice/{id}")
	public QuoteBackOfficeDetailsDto getQuoteDetailsForBackOffice(@PathVariable Long id) {
		return quoteService.details(id);
	}
	
	
	//	ResponseEntity permette di controllare la risposta HTTP che Spring Boot invia a React, compresi status, header e body.
	//	- ResponseEntity<Void>: non restituiamo un body.
	//	- noContent(): scegliamo lo status HTTP 204.
	//	- build(): costruiamo la risposta.
	//	Se il Service termina senza errori, React riceve 204 No Content. Se viene lanciata un'eccezione, 
	//	la risposta di successo non viene eseguita e Spring gestisce l'errore.
	
	@PatchMapping("/backoffice/{id}/finalize")
	public ResponseEntity<Void> finalizeQuote(
	        @PathVariable Long id,
	        @RequestBody FinalizeQuoteDto dto) {

	    quoteService.finalizeQuote(id, dto.tradeInValue());

	    return ResponseEntity.noContent().build();
	}
	
	// Carica le opzioni del filtro Utente per la coda delle permute.
	@PreAuthorize("hasAnyRole('ADMIN', 'SEGRETARY')")
	@GetMapping("/backoffice/users")
	public List<UserOptionDto> getUserByOption(){
		return userQueryService.listUsersWithPendingTradeInQuotes();
		
	}
}


