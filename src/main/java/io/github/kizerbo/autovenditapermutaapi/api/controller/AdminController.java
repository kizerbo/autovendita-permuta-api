package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCreatedResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalCreatedResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.PickupLocationCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.service.AdminService;

// Controller per gestire le operazioni amministrative, come la creazione di optional e auto.

@RestController
@RequestMapping("/api/admin")
public class AdminController {
	
	private final AdminService adminService;
	
	public AdminController(AdminService adminService) {
		this.adminService = adminService;
	}
	
	
	
	
	// Endpoint per creare un nuovo optional con immagine. Richiede il ruolo ADMIN.
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping(value = "/optionals" , consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public OptionalCreatedResponse createOptional(
			
			@RequestPart("data") OptionalCreateRequest data,
			
			//required indica se quella parte della richiesta deve essere obbligatoriamente presente oppure no.
			// in questo caso, se photo è obbligatoria, Spring controllerà che la richiesta contenga effettivamente
			//una parte chiamata "photo" e che non sia vuota. Se manca o è vuota, Spring restituirà 
			//un errore 400 Bad Request al client, indicando che la richiesta non è valida.
			//quando non è specificato, il valore predefinito di required è true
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
}
