package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;

import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;

public record PaymentResponseDto(
		
		BigDecimal saldoRimanente,
		OrderStatus statoOrdine
		
) {}
