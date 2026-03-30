package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;

// DTO per rappresentare i dati di una permuta
public record TradeInDto(
		
	String brand,
	String model,
	Integer year,
	Integer km,
	BigDecimal purchaseValue
	
){}
