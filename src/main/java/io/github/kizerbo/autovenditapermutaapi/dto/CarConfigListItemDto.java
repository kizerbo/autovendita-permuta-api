package io.github.kizerbo.autovenditapermutaapi.dto;

// DTO per rappresentare un elemento della lista delle configurazioni auto
public record CarConfigListItemDto (
	
	Long id,
	String label,
	double totalPrice,
	java.time.LocalDateTime createdAt
	
) {}
