package io.github.kizerbo.autovenditapermutaapi.importer.csv;

import java.util.List;

public record CsvCarRow(
        String id,
        String brand,
        String model,
        int year,
        double basePrice,
        String category,
        String fuel,
        String gearbox,
        String imageUrl,
        List<String> colors,
        List<String> optionalIds
) {}