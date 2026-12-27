package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;

public record OrderCreateDto(
		
		Long quoteRequestId,
		BigDecimal accontoPagato
		
) {}
