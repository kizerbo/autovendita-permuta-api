package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.kizerbo.autovenditapermutaapi.dto.CarCardDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigDataResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.CarListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalConfigDto;
import io.github.kizerbo.autovenditapermutaapi.service.CarService;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }
    
    // Endpoint per la ricerca delle auto, con filtri opzionali per marca, categoria, 
    //tipo di carburante e tipo di cambio.
    
    @GetMapping
    public List<CarListItemDto> list(
    		@RequestParam(required = false) String brand,
    		@RequestParam(required = false) String category,
    		@RequestParam(required = false) String fuel,
    		@RequestParam(required = false) String gearbox
    		
    		) {
    	
    	if((brand == null || brand.isBlank()) &&
    		(category == null || category.isBlank()) &&
		    (fuel == null || fuel.isBlank()) && 
		    (gearbox == null || gearbox.isBlank())) {
    		return carService.listCars();
    	}
    			
        return carService.search(brand, category, fuel, gearbox);
    }
    
    // Get car by id
    
    @GetMapping("/{id}")
    public CarCardDto get(@PathVariable Long id) {
        return carService.getById(id);
    }
    
    // Endpoint per recuperare i dati di configurazione di una macchina
    @GetMapping("/{id}/config-data")
    public CarConfigDataResponse getcarConfigData(@PathVariable("id") Long carId) {
        return carService.getcarConfigData(carId);
    }
    
    
    @GetMapping("/{id}/optional-data")
    public OptionalConfigDto getOptionalConfigData(@PathVariable("id") Long carId) {
		return carService.getOptionalConfigDataByOptionalId(carId);
	}
}
