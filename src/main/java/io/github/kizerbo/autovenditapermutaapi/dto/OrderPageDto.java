package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

public record OrderPageDto(
        List<OrderListDto> items,
        int page,
        int totalPages
) {}
