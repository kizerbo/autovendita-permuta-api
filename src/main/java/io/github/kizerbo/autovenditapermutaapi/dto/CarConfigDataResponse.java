package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

import io.github.kizerbo.autovenditapermutaapi.domain.Color;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalImage;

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
		List <OptionalSummary> optionalsIdAndNamesUrl,
		List<String> carImagesUrl
		
		
	
){
		
	public record OptionalSummary(
	        Long id,
	        String optionalName,
	        List<String> optionalImageUrl
	) {}


}