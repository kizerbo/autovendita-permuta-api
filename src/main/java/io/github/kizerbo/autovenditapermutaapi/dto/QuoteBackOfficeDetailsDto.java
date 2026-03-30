package io.github.kizerbo.autovenditapermutaapi.dto;

import java.math.BigDecimal;

import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;

// DTO per rappresentare i dettagli di una quotazione nel back office
public record QuoteBackOfficeDetailsDto(
		
		String username, // username dell'utente che ha richiesto la quotazione
		BigDecimal finalPrice,// prezzo finale della quotazione
		QuoteType quoteType, //usato da frontend per distinguere tra quotazione di vendita e quotazione di permuta
		QuoteStatus status, // stato della quotazione
		TradeInBackOfficeDto tradeIn // dettagli della permuta, se presente
		
) {}
