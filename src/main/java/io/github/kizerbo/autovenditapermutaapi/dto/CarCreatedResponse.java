package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

// DTO per rappresentare la risposta alla creazione di un'auto

public record CarCreatedResponse(
	
	Long id,
	String brand,
	String model,
	List<OptionalCreatedResponse> optionals,
	List<String> signedImageUrls

) {}
