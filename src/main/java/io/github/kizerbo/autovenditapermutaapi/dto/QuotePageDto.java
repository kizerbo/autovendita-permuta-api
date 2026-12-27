package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record QuotePageDto(
	
		 List<QuoteListItemDto> items,
	        int page,
	        int totalPages
		
		
) {}
