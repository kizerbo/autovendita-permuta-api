package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record OptionalConfigDto(
		
		String description,
		double price,
		List<String> imageUrl
				
) {}
