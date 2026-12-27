package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;

public record AdminOrderSummaryDto(
        Long id,
        Long quoteId,
        String username,
        LocalDateTime createdAt,
        OrderStatus statoOrdine,
        BigDecimal totalPrice,
        BigDecimal accontoPagato,
        BigDecimal saldoRimanente,
        LocalDateTime dataConsegna,
        String pickupCity,
        String pickupAddress
) {}
