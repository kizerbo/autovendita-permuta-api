package io.github.kizerbo.autovenditapermutaapi.dto;


// DTO per rappresentare i dettagli di una configurazione auto
public record CarConfigDetailsDto(
		Long id,
		String label,
		double totalPrice,
		String imageUrl,
		boolean quoteRequested
		) {}
