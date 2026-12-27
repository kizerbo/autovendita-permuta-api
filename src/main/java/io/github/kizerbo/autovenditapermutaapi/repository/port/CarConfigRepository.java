package io.github.kizerbo.autovenditapermutaapi.repository.port;

import java.util.List;
import java.util.Optional;

import io.github.kizerbo.autovenditapermutaapi.domain.CarConfig;
import io.github.kizerbo.autovenditapermutaapi.dto.PickupLocationListItemDto;

public interface CarConfigRepository {

	// CRUD operations for CarConfig entities
    CarConfig save(CarConfig config);

    // Retrieve a CarConfig by its ID
    List<CarConfig> findAllByUserId(Long userId);
    
    // Delete all CarConfig entities
    void deleteAll();
    
    // Delete CarConfig entities by User ID
    void deleteByIdAndUsername(Long configId, String username);
    
    //lista tutte le configurazioni di un utente dato il suo username
    List<CarConfig> findAllByUsername(String username);
    
    //trova una configurazione auto specifica di un utente dato il suo username e l'id della config
    Optional<CarConfig> findByIdAndUsername(Long id, String username);
    
    Optional<CarConfig> findById(Long id);
    
    //trova una configurazione auto specifica di un utente dato il suo username e l'id della config
    //con i dettagli necessari per il riepilogo cioè i dati joinati(car, optionals ecc)
    Optional<CarConfig> findSummaryByIdAndUsername(Long id, String username);  
    
    Long countByUsername(String username);
    
}
   

