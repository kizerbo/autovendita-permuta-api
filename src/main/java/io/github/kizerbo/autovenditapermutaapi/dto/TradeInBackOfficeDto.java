package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;
import java.util.List;

// DTO per rappresentare i dati di una permuta da visualizzare nel back office
public record TradeInBackOfficeDto(
		
	 String brand,
	 String model,
	 Integer year,
	 Integer km,
	 BigDecimal purchaseValue,
	 List<String> signedImageUrls //  lista vuota se 0 immagini 
		
) {}
