package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;

public record OrderDetailsDto(
		
		long id,
		BigDecimal saldoRimanente,
		LocalDateTime dataConsegna,
		OrderStatus statoOrdine,
		String imageUrl
) {}


