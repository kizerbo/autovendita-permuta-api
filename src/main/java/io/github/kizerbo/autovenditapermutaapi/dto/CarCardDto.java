package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record CarCardDto(
        Double basePrice,
        List<String> imageUrl
) {}
