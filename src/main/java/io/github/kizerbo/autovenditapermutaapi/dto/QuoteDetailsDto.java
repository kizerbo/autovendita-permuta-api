package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;

public record QuoteDetailsDto( 
		Long id,
	    Long carConfigId,
	    String imageUrl,
	    BigDecimal finalPrice,
	    BigDecimal  minimumDeposit,
	    QuoteStatus quoteStatus,
	    LocalDateTime expiresAt,
	    boolean orderCreated

) {}
