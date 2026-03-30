package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.net.URI;
import java.security.Principal;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CreateCarConfigRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.CreateCarConfigResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.PickupLocationListItemDto;
import io.github.kizerbo.autovenditapermutaapi.service.CarConfigService;

// Controller per gestire le configurazioni delle auto create dagli utenti

@RestController
@RequestMapping("/api/configurations")
//cosa fa questo controller? espone gli endpoint per gestire le configurazioni delle auto
public class CarConfigController {

    private final CarConfigService service;

    public CarConfigController(CarConfigService service) { this.service = service; }
    
    //restituisce la lista delle configurazioni delle auto per l'utente autenticato
    @GetMapping
    public List<CarConfigListItemDto> listConfig(Principal principal) {
        return service.list(principal.getName());
    }
    
    //restituisce i dettagli di una configurazione specifica per l'utente autenticato
    @GetMapping("/{id}")
    public CarConfigDetailsDto details(@PathVariable Long id, Principal principal) {
        return service.details(id, principal.getName());
    }

    //restituisce il riepilogo di una configurazione specifica per l'utente autenticato
    @GetMapping("/{id}/summary")
    public CarConfigSummaryDto summary(@PathVariable Long id, Principal principal) {
        return service.summary(id, principal.getName());
    }
    
    // CREA nuova configurazione
    @PostMapping
    public ResponseEntity<CreateCarConfigResponse> create(@RequestBody CreateCarConfigRequest body,
                                                         Principal principal) {
        Long id = service.create(body, principal.getName());
        
        // Costruisce l'URI della nuova risorsa creata
        //facendo cosi si rispetta il principio REST che vuole che quando si crea una risorsa
        //si ritorni l'URI della risorsa creata nell'header Location della risposta
        //esempio: Location: HTTP 201 Created Location: /api/configurations/{id}
        
        URI location = URI.create("/api/configurations/" + id);
        return ResponseEntity.created(location).body(new CreateCarConfigResponse(id));
    }
    
    
    // Elimina una configurazione specifica per l'utente autenticato
    @PostMapping("/{id}/delete")
    public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
        service.delete(id, principal.getName());
        return ResponseEntity.noContent().build(); // 204
    }
    
    //restituisce la lista delle pickup location disponibili
    @GetMapping("/pickup-locations")
    public List<PickupLocationListItemDto> listPickupLocations() {
		return service.listPickupLocations();
	}

}
