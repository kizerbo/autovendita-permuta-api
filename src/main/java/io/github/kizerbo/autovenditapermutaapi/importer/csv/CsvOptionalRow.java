package io.github.kizerbo.autovenditapermutaapi.importer.csv;

public record CsvOptionalRow(
	    String id,
	    String name,
	    String description,
	    double price,
	    String imageUrl
	) {}