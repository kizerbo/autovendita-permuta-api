package io.github.kizerbo.autovenditapermutaapi.importer.csv;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class CsvCarRowReader {

    private static final String CSV_SEPARATOR = ";";
    private static final String LIST_SEPARATOR = "\\|";

    public List<CsvCarRow> read(Resource csv) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(csv.getInputStream(), StandardCharsets.UTF_8))) {

            // Salta header
            if (br.readLine() == null) {
                return List.of();
            }

            List<CsvCarRow> rows = new ArrayList<>();
            String line;

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = line.split(CSV_SEPARATOR, -1);

                String id = get(p, 0).trim();
                String brand = get(p, 1).trim();
                String model = get(p, 2).trim();
                int year = parseInt(get(p, 3));
                double basePrice = parseDouble(get(p, 4));
                String category = get(p, 5).trim();
                String fuel = get(p, 6).trim();
                String gearbox = get(p, 7).trim();
                String imageUrl = get(p, 8).trim();
                List<String> colors = parseStringList(get(p, 9));
                List<String> optionalids = parseStringList(get(p, 10));

                rows.add(new CsvCarRow(id, brand, model, year, basePrice, category, fuel, gearbox, imageUrl, colors, optionalids));
            }

            return rows;

        } catch (Exception e) {
            throw new RuntimeException("Errore lettura CSV: " + e.getMessage(), e);
        }
    }

    private static String get(String[] arr, int idx) {
        return idx < arr.length ? arr[idx] : "";
    }

    private static int parseInt(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return 0;
        return Integer.parseInt(s);
    }

    private static double parseDouble(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return 0.0;
        return Double.parseDouble(s);
    }

    private static List<String> parseStringList(String raw) {
        if (raw == null || raw.isBlank()) return List.of();

        return Arrays.stream(raw.split(LIST_SEPARATOR))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
    }

    
}

