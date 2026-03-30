package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;
import java.util.Set;

import io.github.kizerbo.autovenditapermutaapi.domain.Color;

// DTO per la richiesta di creazione di una nuova auto

public record CarCreateRequest(
		
		String brand,
	    String model,
	    String info,
	    int year,

	    String engine,
	    String fuel,
	    String gearbox,
	    String traction,
	    String category,

	    double powerCv,
	    double powerKwh,

	    double maxSpeed,
	    double expectedConsumption,

	    double height,
	    double width,
	    double length,

	    double weightKg,
	    double trunkLiters,
	    double tankLiters,
	    double wheelInches,
	    double basePrice,
	    
	    List<Color> colors,
	    Set<Long> optionalIds

){}
