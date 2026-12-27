package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;

public record FinalizeQuoteDto(
        BigDecimal tradeInValue
) {}
