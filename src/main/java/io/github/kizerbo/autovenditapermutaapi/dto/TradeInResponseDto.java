package io.github.kizerbo.autovenditapermutaapi.dto;

public record TradeInResponseDto(
		
	Long id,
	String brand,
	Integer year,
	Integer km,
	java.math.BigDecimal purchaseValue,
	java.util.List<String> signedImageUrls

	
){}
