package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record CarPageDto(
		List<CarListItemDto> items,
        int page,
        int totalPages
) {}
