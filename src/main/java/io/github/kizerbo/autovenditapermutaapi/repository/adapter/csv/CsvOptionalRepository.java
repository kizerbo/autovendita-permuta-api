package io.github.kizerbo.autovenditapermutaapi.repository.adapter.csv;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Repository;

import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OptionalRepository;

@Repository
@Profile("csv") // attivo solo nel profilo "csv" -> applicazione.properties
public class CsvOptionalRepository implements OptionalRepository {
	
	

	private String SEP = ";";	
	// Resource for the CSV file
	private Resource optionalsCsv;
	
	// Constructor injection of the CSV resource
	public CsvOptionalRepository(@Value("classpath:data/optionals.csv") Resource optionalsCsv) {
		this.optionalsCsv = optionalsCsv;
		
	}

	@Override
	//
	public List<OptionalItem> findAll() {
		
		try(BufferedReader br = new BufferedReader(
				new InputStreamReader(optionalsCsv.getInputStream(), StandardCharsets.UTF_8))){
			
			return br.lines()
					.skip(1)
					.filter(line -> !line.isBlank())
					.map(line -> this.parseLine(line))
					.toList();
					
		
		}catch(Exception e) {
			throw new RuntimeException("Errore lettura CSV: optionals.csv", e);
		}
	}

	@Override
	// Find optional item by ID
	public Optional<OptionalItem> findById(Long id) {
		return findAll().stream()
				// objects.equals per evitare 
				//NullPointerException(caso mai id sia null)
			   .filter(op -> Objects.equals(op.getId(), id))
			   .findFirst();
		
	}

	@Override
	// Find optional items by a set of IDs
	public List<OptionalItem> findByIds(Set<Long> ids) {
		return findAll().stream()
				.filter(op -> ids.contains(op.getId()))
				.toList();
		
	}
	
	// Parse a line from the CSV file into an OptionalItem object
	private OptionalItem parseLine(String line) {
		
		String[] p = line.split(SEP,-1);
		
		OptionalItem o = new OptionalItem();
		
		//o.setId(p[0].trim());
		o.setName (p[1].trim());
		o.setDescription (p[2].trim());
		o.setPrice (Double.parseDouble(p[3].trim()));
		//o.setImageUrl (p[4].trim());
		
		return o;
		
	}

	 @Override
	  public OptionalItem save(OptionalItem optionalItem) {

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
	  
	  @Override
	public Page<OptionalItem> searchOptionalByName(String search, int page, int size) {
		// TODO Auto-generated method stub
		return null;
	}

	  @Override
		public Boolean existsByNameAndDescription(String Name, String description) {
			return null;
		}
	
	
}


