package io.github.kizerbo.autovenditapermutaapi.importer;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;
import io.github.kizerbo.autovenditapermutaapi.importer.csv.CsvCarRow;
import io.github.kizerbo.autovenditapermutaapi.importer.csv.CsvCarRowReader;
import io.github.kizerbo.autovenditapermutaapi.importer.csv.CsvOptionalRow;
import io.github.kizerbo.autovenditapermutaapi.importer.csv.CsvOptionalRowReader;
import io.github.kizerbo.autovenditapermutaapi.repository.adapter.db.DbCarRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.adapter.db.DbOptionalRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class CsvToDbImporter {

    private final DbCarRepository carRepository;
    private final CsvCarRowReader carRowReader;
    private final CsvOptionalRowReader optionalRowReader;
    private final DbOptionalRepository optionalRepository;
    
    // permette di abilitare/disabilitare l'importazione da application.properties
    @Value("${app.import.enabled:false}")
    private boolean enabled;
    
    // permette di cancellare i dati esistenti prima di importare nuovi dati
    @Value("${app.import.clear-before:false}")
    private boolean clearBefore;
    
    // percorsi dei file CSV da application.properties
    @Value("${app.import.cars-csv}")
    private Resource carsCsv;
    
    // percorso del file CSV degli optional
    @Value("${app.import.optionals-csv}")
    private Resource optionalsCsv;

    public CsvToDbImporter(
            DbCarRepository carRepository,
            DbOptionalRepository optionalRepository,
            CsvCarRowReader rowReader,
            CsvOptionalRowReader optionalRowReader
    ) {
        this.carRepository = carRepository;
        this.carRowReader = rowReader;
        this.optionalRepository = optionalRepository;
        this.optionalRowReader = optionalRowReader;
    }

    public void importIfEnabled() {
        if (!enabled) return;

        if (clearBefore) {
        	    carRepository.deleteAll();       // pulisce cars + car_colors + car_images + car_optionals
        	    optionalRepository.deleteAll();  // pulisce optional_items
        }
        

        List<CsvCarRow> rowcars = carRowReader.read(carsCsv);
        List<CsvOptionalRow> rowoptionals = optionalRowReader.read(optionalsCsv);
        List<String> uniqueIds = new ArrayList<>();
        
        
        for (CsvOptionalRow o : rowoptionals) {
			// crea optional
			OptionalItem optionalItem = new OptionalItem();
			
			// setta campi
			optionalItem.setName(o.name());
			optionalItem.setDescription(o.description());
			optionalItem.setPrice(o.price());
			//optionalItem.setImageUrl(o.imageUrl());
			// salva optional
			optionalRepository.save(optionalItem);
		}
        
        
        
        for (CsvCarRow r : rowcars) {
        	// prendo gli id dal CSV (già splittati dal reader)
        	List<String> ids = (r.optionalIds() == null) ? List.of() : r.optionalIds();

        	// per evitare duplicati mantenendo l'ordine:
        	//uso temporeaneo -> LinkedHashSet<String> tmp = new LinkedHashSet<>(ids);
        	uniqueIds = new ArrayList<>(new LinkedHashSet<>(ids));

            // 2) crea car
            Car car = new Car();
            //car.setId(r.id());
            car.setBrand(r.brand());
            car.setModel(r.model());
            car.setYear(r.year());
            car.setBasePrice(r.basePrice());
            car.setCategory(r.category());
            car.setFuel(r.fuel());
            car.setGearbox(r.gearbox());
            // imageUrls (null-safe)	
            //car.setImageUrls(r.imageUrl() == null ? List.of() : List.of(r.imageUrl()));

            // colors (null-safe)
            //car.setColors(r.colors() == null ? List.of() : r.colors());
            
            //car.setOptionalIds(uniqueIds);
            
            // 3) salva car
            carRepository.save(car);
        }
           
    }
}