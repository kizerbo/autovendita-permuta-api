package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteBackOfficeDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteBackOfficeListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteCreateDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteResponseDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;
import io.github.kizerbo.autovenditapermutaapi.service.QuoteService;

@RestController
@RequestMapping("/api/quotes")
// Controller per gestire le richieste relative alle quotazioni (quote)
public class QuoteController {
	
	private final QuoteService quoteService;
	private final UserRepository userRepository;
	
	
	public QuoteController(QuoteService quoteService, UserRepository userRepository) {
		this.quoteService = quoteService;
		this.userRepository = userRepository;
	}
	
	// Endpoint per creare una nuova quotazione, accetta dati multipart (QuoteCreateDto e immagini) e restituisce un QuoteResponseDto in formato JSON
	
	/*consumes = MediaType.MULTIPART_FORM_DATA_VALUE per indicare che il metodo accetta dati multipart,
	 *in particolare un oggetto QuoteCreateDto e una lista di immagini
	 *produces = MediaType.APPLICATION_JSON_VALUE per indicare che la risposta sarà in formato JSON, rappresentata da QuoteResponseDto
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
	
	/**
	 * Endpoint per ottenere la lista delle quotazioni dell'utente autenticato, 
	 * restituisce una lista di QuoteResponseDto	
	 */
	@GetMapping
	public List<QuoteResponseDto> listQuotes(Principal principal) {
		String username = principal.getName();

		User user = userRepository.findByUsername(username)
		        .orElseThrow(() -> new IllegalArgumentException("Utente non trovato"));

		Long userId = user.getId();
		
		return quoteService.listQuotesForUser(userId);
	}

	// Endpoint per ottenere tutte le quotazioni per il backoffice, restituisce una lista di QuoteBackOfficeListItemDto
	@GetMapping("/backoffice")
	public List < QuoteBackOfficeListItemDto > getQuotesForBackOffice() {
		return quoteService.getAllQuotesForBackoffice();
	}
	
	// Endpoint per ottenere i dettagli di una quotazione specifica per il backoffice, restituisce un QuoteBackOfficeDetailsDto
	@GetMapping("/backoffice/{id}")
	public QuoteBackOfficeDetailsDto getQuoteDetailsForBackOffice(@PathVariable Long id) {
		return quoteService.details(id);
	}
	
}


