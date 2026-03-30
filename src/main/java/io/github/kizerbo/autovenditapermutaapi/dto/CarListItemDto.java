package io.github.kizerbo.autovenditapermutaapi.dto;

// DTO per la lista di auto, con solo id e label (marca + modello)
public record CarListItemDto(
        Long id,
        String label
) {}
