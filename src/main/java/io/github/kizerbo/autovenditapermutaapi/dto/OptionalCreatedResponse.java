package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

// DTO per rappresentare la risposta alla creazione di un OptionalItem
public record OptionalCreatedResponse (
	 Long id,
	 String name,
	 String description,
	 double price,
	 List<String> imageUrls
	 
	) {}

