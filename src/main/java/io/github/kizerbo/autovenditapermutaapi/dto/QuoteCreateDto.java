package io.github.kizerbo.autovenditapermutaapi.dto;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;

public record QuoteCreateDto(
		
	Long carConfigId,
	Long pickupLocationId,
	QuoteType quoteType,
	TradeInDto tradeIn		
	
) {}
