package io.github.kizerbo.autovenditapermutaapi.importer.csv;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Legge optionals.csv e lo converte in una lista di CsvOptionalRow.
 *
 * Perché esiste questa classe?
 * - cars.csv contiene SOLO optionalIds (es: opt-wheels-18|opt-wheels-20)
 * - optionals.csv contiene i dettagli completi (name, description, price, imageUrl)
 * Quindi importiamo PRIMA optionals.csv, poi cars.csv.
 */
@Component
public class CsvOptionalRowReader {

    private static final String CSV_SEPARATOR = ";";

    public List<CsvOptionalRow> read(Resource csv) {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(csv.getInputStream(), StandardCharsets.UTF_8))) {

            // 1) Salta header (prima riga con i nomi colonne)
            if (br.readLine() == null) {
                return List.of();
            }

            List<CsvOptionalRow> rows = new ArrayList<>();
            String line;

            // 2) Leggi tutte le righe successive
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                // split con -1: mantiene anche le colonne vuote a fine riga
                String[] p = line.split(CSV_SEPARATOR, -1);

                String id = get(p, 0).trim();
                if (id.isBlank()) continue; // senza id non ha senso importare

                String name = get(p, 1).trim();
                String description = get(p, 2).trim();
                double price = parseDouble(get(p, 3));
                String imageUrl = get(p, 4).trim();

                // Fallback: se name manca, usiamo id (così almeno non è null/vuoto)
                if (name.isBlank()) name = id;

                rows.add(new CsvOptionalRow(id, name, description, price, imageUrl));
            }

            return rows;

        } catch (Exception e) {
            throw new RuntimeException("Errore lettura optionals.csv: " + e.getMessage(), e);
        }
    }

    /**
     * Legge in sicurezza un indice dall'array (se manca, ritorna stringa vuota).
     */
    private static String get(String[] arr, int idx) {
        return idx < arr.length ? arr[idx] : "";
    }

    /**
     * Converte stringhe tipo "500.0" o "1500" in double.
     * Se vuoto -> 0.0
     */
    private static double parseDouble(String raw) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return 0.0;
        return Double.parseDouble(s);
    }
}
