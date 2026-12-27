package io.github.kizerbo.autovenditapermutaapi.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.github.kizerbo.autovenditapermutaapi.dto.CarCardDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigDataResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.CarPageDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalConfigDto;
import io.github.kizerbo.autovenditapermutaapi.service.CarService;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }
    
    // Ricerca paginata delle auto per testo e filtri opzionali.
    @GetMapping
    public CarPageDto listSearchCars(
    		
    		@RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String brand,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "") String fuel,
            @RequestParam(defaultValue = "") String gearbox,
            @RequestParam(defaultValue = "0") int page) {
            	
            
            var result = carService.searchCars(search, brand, category, fuel, gearbox, page);	
            
            return new CarPageDto( result.getContent(), result.getNumber(), result.getTotalPages());
            	
    }
    
    @GetMapping("/brands")
    public List<String> listBrands() {
        return carService.listBrands();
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
