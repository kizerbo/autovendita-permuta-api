
package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record CarCardDto(
		Long id,
		String label,
        Double basePrice,
        List<String> imageUrl
) {}
