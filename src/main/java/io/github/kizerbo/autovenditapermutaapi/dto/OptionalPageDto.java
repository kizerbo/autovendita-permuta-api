package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record OptionalPageDto(
        List<OptionalItemDto> items,
        int page,
        int totalPages
) {}
