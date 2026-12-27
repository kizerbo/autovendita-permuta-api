package io.github.kizerbo.autovenditapermutaapi.dto;

public record AccountStatsDto(
	    long configurationsCount,
	    long quotesCount,
	    long ordersCount
	) {}