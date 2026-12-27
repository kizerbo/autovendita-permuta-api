package io.github.kizerbo.autovenditapermutaapi.dto;

import io.github.kizerbo.autovenditapermutaapi.domain.Role;

public record UserListItemDto(
        Long id,
        String username,
        Role role
) {}
