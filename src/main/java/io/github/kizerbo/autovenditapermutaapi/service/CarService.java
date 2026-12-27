package io.github.kizerbo.autovenditapermutaapi.service;


import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.CarImage;
import io.github.kizerbo.autovenditapermutaapi.domain.Color;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCardDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigDataResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigDataResponse.OptionalSummary;
import io.github.kizerbo.autovenditapermutaapi.dto.CarListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalConfigDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OptionalRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.StoragePort;

@Service
public class CarService {
	
	// I campi repository nel service sono final per garantire l'immutabilità
	// delle dipendenze. Un service viene creato con i repository iniettati
	// una sola volta da Spring all'avvio e deve usare sempre le stesse istanze.
	// Il final impedisce riassegnazioni, migliora la sicurezza nei service
	// singleton e rende esplicito il design.
	
    private final CarRepository carRepository;
    public final OptionalRepository optionalRepository;
    private final StoragePort storagePort;
    



	public CarService(
			
			CarRepository carRepository,
			StoragePort storagePort,
			OptionalRepository optionalRepository
			)	
			 
	{
		this.carRepository = carRepository;
		this.storagePort = storagePort;
		this.optionalRepository = optionalRepository;
	}

    // Ordina le marche e unisce le varianti con maiuscole diverse.
    public List<String> listBrands() {
        var brands = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        brands.addAll(carRepository.findDistinctBrands());
        return List.copyOf(brands);
    }

    public List<CarListItemDto> listCars() {
    	Stream <Car> carStream = carRepository.findAll().stream();
        return carStream.map(this::toListItem) 
				.toList();
    }

    public CarCardDto getById(Long id) {
    	
    	Car carById = carRepository.findById(id)
    			.orElseThrow(() -> new IllegalArgumentException("Car not found: " + id));;
    	
    	// Se la macchina non ha immagini, restituisco un flusso vuoto per evitare NullPointerException
    	Stream <CarImage> images = carById.getCarImages() == null ? Stream.empty() : carById.getCarImages().stream();
    	
    	// Per ogni immagine, genero l'URL pubblico usando lo storagePort e raccolgo i risultati in una lista
    	List <String> carImagesUrls = images.map(i -> storagePort.publicUrl(i.getStoragekey())).toList();
    	
    	String label = carById.getBrand() + " "
                 + carById.getModel() + " "
                 + carById.getYear() + " "
                 + carById.getFuel();
    	
        return new CarCardDto(carById.getId(),label,carById.getBasePrice(), carImagesUrls);
    }
    
    // Search cars by optional criteria: brand, category, fuel, gearbox
    // If a criterion is null or blank, it is ignored
    public List<CarListItemDto> search(String brand, String category, String fuel, String gearbox) {
		
    	// Start with all cars
    	// stream permette di applicare filtri in modo fluido e leggibile, senza dover scrivere molte if annidate
    	// e nel mio caso usato perche il filtro toList() alla fine è più efficiente di una raccolta intermedia 
    	// in una lista, e permette di applicare i filtri in modo dinamico
		Stream <Car> carStream = carRepository.findAll().stream();
		
		
		if(isProvider(brand)) {
			String  b = brand.trim().toLowerCase(Locale.ROOT);
			carStream = carStream.filter(c -> safeLower(c.getBrand()).equals(b));
		}
		
		if(isProvider(category)) {
			String  cat = category.trim().toLowerCase(Locale.ROOT);
			carStream = carStream.filter(c -> safeLower(c.getCategory()).equals(cat));
		}
		
		if(isProvider(fuel)) {
			String  f = fuel.trim().toLowerCase(Locale.ROOT);
			carStream = carStream.filter(c -> safeLower(c.getFuel()).equals(f));
		}
		
		if(isProvider(gearbox)) {
			String  g = gearbox.trim().toLowerCase(Locale.ROOT);
			carStream = carStream.filter(c -> safeLower(c.getGearbox()).equals(g));
		}
		
		return carStream.map(this::toListItem) 
				.toList();	
		
	}
    
    public Page<CarListItemDto> searchCars(String search, String brand, String category, String fuel, String gearbox, int page) {
    	
    	if(page < 0) throw new IllegalArgumentException("La pagina deve essere maggiore o uguale a zero.");
    	
    	Page<Car> cars = carRepository.searchCars(
    			normalizeFilter(search),
                normalizeFilter(brand),
                normalizeFilter(category),
                normalizeFilter(fuel),
                normalizeFilter(gearbox),
                page,
                4);
    	
    	//(>=) perché le pagine valide iniziano da 0 non da 1
    	if(page > 0 && page >= cars.getTotalPages()) throw new IllegalArgumentException("Pagina inesistente");
    	
    	return cars.map((car) -> toListItem(car));
    }
    
    
    //metodo per recuperare i dati di configurazione di una macchina
  	public CarConfigDataResponse getcarConfigData(long carId) {
  	
  		Car car = carRepository.findById(carId)
  				  .orElseThrow(() -> new IllegalArgumentException("Car not found with id: " + carId));
  	
  		List<CarImage> carImages = car.getCarImages() == null ? List.of() : car.getCarImages();
  		
  		
  		List<String> carImagesUrls = carImages.stream()
  				.map(i -> storagePort.publicUrl(i.getStoragekey()))
  				.toList();
  		
  		//se è vuoto il repository ritorna una lista vuota
  		List<Color> colors = car.getColors() == null ? List.of() : car.getColors();
  		
  		//se è vuoto il repository ritorna un set vuoto
		Set<OptionalItem> optionals = car.getOptionals() == null ? Set.of() : car.getOptionals();
	   
		
		List<OptionalSummary> optionalsIdAndNamesUrl = optionals.stream()
				 .map(o -> new OptionalSummary(
					        o.getId(),
					        o.getName(),
					        o.getImages().stream()
					            .map(i -> storagePort.publicUrl(i.getStoragekey()))
					            .toList()
					    ))
					    .toList();
		
  		return new CarConfigDataResponse(
  				car.getModel(),
  				car.getInfo(),
  				car.getGearbox(),
  				car.getFuel(),
  				car.getPowerCv(),
  				car.getExpectedConsumption(),
  				car.getTrunkLiters(),
  				car.getTankLiters(),
  				car.getBasePrice(),
  				colors,
  				optionalsIdAndNamesUrl,
  				carImagesUrls
  				
  	);
  	
  	}
  	
  	
  	//metodo per recuperare i dati di configurazione di un optional, con descrizione, prezzo e immagini
  	public OptionalConfigDto getOptionalConfigDataByOptionalId(long optionalId) {
  		
  		OptionalItem optional = optionalRepository.findById(optionalId)
  				  .orElseThrow(() -> new IllegalArgumentException("Optional not found with id: " + optionalId));
  		
  		List<String> optionalImagesUrls = optional.getImages() == null ? List.of() : optional.getImages().stream()
  				.map(i -> storagePort.publicUrl(i.getStoragekey()))
  				.toList();
  		
  		return new OptionalConfigDto(
  		
  				optional.getDescription(),
  				optional.getPrice(),
  				optionalImagesUrls
  		);
  	}
  	
  	
    
									    /**********************
									     	Utility methods
									  	***********************/
  	
  	
  	
    // Check if a string is non-null and non-blank
    private boolean isProvider(String s) {
    	return (s !=null && !s.isBlank());
    }
    
    // Safely convert a string to lowercase, returning empty string if null
    private String safeLower(String s) {
    	return(s== null)?"" : s.trim().toLowerCase(Locale.ROOT); 
    }
    
    private CarListItemDto toListItem(Car car) {
        String label = car.getBrand() + " "
                + car.getModel() + " "
                + car.getYear() + " "
                + car.getFuel();

        return new CarListItemDto(car.getId(), label);
    }
    
    private String normalizeFilter(String value) {
    	return value == null ? "" : value.trim();
    }
} 

  