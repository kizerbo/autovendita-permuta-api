package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

import io.github.kizerbo.autovenditapermutaapi.domain.Color;

// DTO per i dati di configurazione di una macchina, con solo
// i campi necessari per la configurazione

public record CarConfigDataResponse(
		
		String model,
		String info,
		String gearbox,
		String fuel,
		
		double powerCv,
		double exceptedConsumption,
		double trunkLiters,
		double tankLiters,
		double basePrice,
		
		List<Color> colors,
		List <OptionalSummary> optionalsIdAndNames,
		List<String> carImagesUrl
		
		
	
){
		
	public record OptionalSummary(
	        Long id,
	        String optionalName
	) {}


}