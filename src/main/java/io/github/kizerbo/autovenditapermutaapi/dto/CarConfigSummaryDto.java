package io.github.kizerbo.autovenditapermutaapi.dto;

import java.time.LocalDateTime;
import java.util.List;

import io.github.kizerbo.autovenditapermutaapi.domain.Color;


// DTO che rappresenta il riepilogo di una configurazione auto
// include il DTO car e DTO OptionalItemDto
public record CarConfigSummaryDto(
		
		Long id,
        String label,
        Color color,
        double totalPrice,
        LocalDateTime createdAt,
        CarSummaryDto carSummary,
        List<OptionalItemDto> optionals
		
		) {}
