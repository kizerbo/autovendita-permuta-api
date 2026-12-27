package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;

public record AdminQuoteSummaryDto(
		
		Long id,
        String username,
        QuoteStatus status,
        QuoteType quoteType,
        LocalDateTime createdAt,
        String pickupCity,
        String pickupAddress,
        BigDecimal basePrice,
        BigDecimal tradeInAppliedValue,
        BigDecimal finalPrice,
        CarConfigSummaryDto configuration
		
) {}
