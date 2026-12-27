package io.github.kizerbo.autovenditapermutaapi.repository.adapter.csv;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarRepository;

@Repository
@Profile("csv") // attivo solo nel profilo "csv" -> applicazione.properties
public class CsvCarRepository implements CarRepository {
	
	
	
	@Override
	public Page<Car> searchCars(String search, String brand, String category, String fuel, String gearbox, int page,
			int size) {
		// TODO Auto-generated method stub
		return null;
	}

	private static final String SEP = ";";
	private static final String LIST_SEP = "\\|"; // regex per "|"
	
	// Resource for the CSV file
    private final Resource carsCsv;
    
    // Constructor injection of the CSV resource
    public CsvCarRepository(@Value("classpath:data/cars.csv") Resource carsCsv) {
        this.carsCsv = carsCsv;
    }

    @Override
    // Find all cars by reading and parsing the CSV file
    public List<Car> findAll() {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(carsCsv.getInputStream(), StandardCharsets.UTF_8))) {

            return br.lines()
                    .skip(1) // header
                    .filter(line -> !line.isBlank())
                    
                    // -> .map(line -> this.parseLine(line)) ma nel forma compatta 
                    // line viene passata automaticamente come argomento a parseLine
                    .map(this::parseLine) 
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("Errore lettura CSV: cars.csv", e);
        }
    }


  
  @Override
  // Find car by ID
  public Optional<Car> findById(Long id) {
    return findAll().stream().filter(c -> Objects.equals(c.getId(), id)).findFirst();
  }
  
  
  
  
  
  @Override
  public Boolean existsByBrandAndModel(String brand, String model) {
	return null;
}

  // Parse a line of CSV into a Car object
  // id;brand;model;year;price;category;fuel;gearbox;imageUrl
  // Example line:
  private Car parseLine(String line) {
	 
	// Split line by separator
    String[] p = line.split(SEP, -1);
    
    // Create Car object and set fields
    Car c = new Car();
    //c.setId(p[0].trim());
    c.setBrand(p[1].trim());
    c.setModel(p[2].trim());
    c.setYear(parseIntSafe(p[3]));
    c.setBasePrice(parseDoubleSafe(p[4]));
    c.setCategory(p[5].trim());
    c.setFuel(p[6].trim());
    c.setGearbox(p[7].trim());

    // Handle multiple image URLs separated by commas
	String[] urls = p[8].trim().split(",", -1);
	List<String> imageUrls = new ArrayList<>();
	for (String url : urls) {	
		imageUrls.add(url.trim());
	}
    
    //c.setImageUrls(imageUrls); 
    
 // colors: "#ffffff|#000000"
    List<String> colors = p[9].isBlank()
            ? List.of()
            : Arrays.stream(p[9].split(LIST_SEP))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
    //c.setColors(colors);

    // optionalIds: "opt-wheels-18|opt-wheels-20"
    List<String> optionalIds = p[10].isBlank()
            ? List.of()
            : Arrays.stream(p[10].split(LIST_SEP))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
    //c.setOptionalIds(optionalIds);
    return c;
    
  }
  
  
  // Generate safe parsing methods for int 
  private int parseIntSafe(String s) {
    try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
  }

  // Generate safe parsing methods for double
  private double parseDoubleSafe(String s) {
    try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
  }
  
  @Override
  public Car save(Car car) {

	    /*
	     * PERCHÉ QUESTO METODO ESISTE?
	     * --------------------------------
	     * CsvCarRepository implementa l'interfaccia CarRepository.
	     * L'interfaccia CarRepository dichiara anche il metodo save(Car).
	     *
	     * In Java, quando una classe implementa un'interfaccia,
	     * DEVE implementare TUTTI i metodi dichiarati in quell'interfaccia.
	     * Non è opzionale.
	     */

	    /*
	     * PERCHÉ QUI NON SALVIAMO DAVVERO?
	     * --------------------------------
	     * CsvCarRepository rappresenta un repository READ-ONLY basato su file CSV.
	     *
	     * - Il CSV è usato solo per LETTURA (demo / sviluppo / seed dati)
	     * - Non vogliamo modificare file CSV a runtime
	     * - Non esiste una semantica corretta di "salvataggio" su CSV
	     *
	     * Quindi questo repository NON supporta operazioni di scrittura.
	     */

	    /*
	     * PERCHÉ LANCIAMO UnsupportedOperationException?
	     * --------------------------------
	     * Questa eccezione indica chiaramente che:
	     * - il metodo ESISTE per contratto (interfaccia)
	     * - ma NON È SUPPORTATO da questa implementazione
	     *
	     * È meglio fallire SUBITO e in modo esplicito
	     * piuttosto che:
	     * - salvare finto
	     * - ignorare la chiamata
	     * - restituire l'oggetto senza persistere
	     *
	     * In questo modo, se qualcuno in futuro chiama save() su CsvCarRepository
	     * per errore, il problema è immediatamente evidente.
	     */

	    throw new UnsupportedOperationException(
	        "CsvCarRepository è read-only: save() non supportato"
	    );
	}

  @Override
  public void deleteAll() {
	  throw new UnsupportedOperationException(
		        "CsvCarRepository è read-only: deleteAll() non supportato"
		    );
	
  }
  
  
}




