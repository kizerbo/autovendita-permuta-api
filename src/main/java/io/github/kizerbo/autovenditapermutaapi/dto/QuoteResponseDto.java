package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;

// DTO per rappresentare la risposta di una quotazione
public record QuoteResponseDto(
	
	 Long id,
	 Long carConfigId,
	 Long pickupLocationId,
	 QuoteType quoteType,
	 BigDecimal finalPrice,
	 java.time.LocalDateTime createdAt,
	 QuoteStatus quoteStatus,
	 TradeInResponseDto tradeIn	
				
){}
