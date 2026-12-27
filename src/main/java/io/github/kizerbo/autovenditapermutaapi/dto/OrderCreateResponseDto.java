package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.github.kizerbo.autovenditapermutaapi.domain.OrderStatus;

public record OrderCreateResponseDto(
	Long id,
    Long quoteRequestId,
    BigDecimal accontoPagato,
    BigDecimal saldoRimanente,
    LocalDateTime dataCreazione,
    LocalDateTime dataConsegna,
    OrderStatus status

){}
