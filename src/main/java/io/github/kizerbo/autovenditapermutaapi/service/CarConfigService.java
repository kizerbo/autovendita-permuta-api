package io.github.kizerbo.autovenditapermutaapi.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.kizerbo.autovenditapermutaapi.common.CommonUtils;
import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.CarConfig;
import io.github.kizerbo.autovenditapermutaapi.domain.CarImage;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;
import io.github.kizerbo.autovenditapermutaapi.domain.User;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarConfigSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CarSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.CreateCarConfigRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.PickupLocationListItemDto;
import io.github.kizerbo.autovenditapermutaapi.exception.ResourceNotFoundException;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarConfigRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OptionalRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.PickupLocationRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.QuoteRequestRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.StoragePort;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;


@Service
public class CarConfigService {

	private final CarConfigRepository carConfigRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final OptionalRepository optionalRepository;
    private final QuoteRequestRepository quoteRepo;
    private final PickupLocationRepository pickupLocationRepository;
    private final StoragePort storage; // per generare URL immagini
    private final CommonUtils commonUtils;
	
	public CarConfigService(CarConfigRepository carConfigRepository,
							UserRepository userRepository,CarRepository carRepository,
							OptionalRepository optionalRepository, StoragePort storage,
							QuoteRequestRepository quoteRepo,
							PickupLocationRepository pickupLocationRepository , CommonUtils commonUtils) {
		this.carConfigRepository = carConfigRepository;
		this.userRepository = userRepository;
		this.carRepository = carRepository;
		this.optionalRepository = optionalRepository;
		this.pickupLocationRepository = pickupLocationRepository;
		this.storage = storage;
		this.commonUtils = commonUtils;
		this.quoteRepo = quoteRepo;
		
	}
	
	
	
	public List<CarConfigListItemDto> list(String username) {
		
		return carConfigRepository.findAllByUsername(username).stream()
				
				//trasforma ogni CarConfig in un CarConfigListItemDto
				.map(config -> new CarConfigListItemDto(
						config.getId(),
                        label(config.getCar()),
                        config.getTotalPrice(),
                        config.getCreatedAt()
		        ))
				.toList();
						
	}
	
	
	public CarConfigDetailsDto details(long configId, String username) {
		
		CarConfig config = carConfigRepository.findByIdAndUsername(configId, username)
			
			// exception personalizzata in caso di non trovato
			.orElseThrow(() -> new ResourceNotFoundException("Configuration not found"));
		
		return new CarConfigDetailsDto(
				config.getId(),
				label(config.getCar()),
				config.getTotalPrice(),
				commonUtils.firstImage(config.getCar()),
				quoteRepo.existsByCarConfigId(config.getId())
		);
	}
	
	
	/**
	 * @Transactional(readOnly = true)
	 *
	 * Questo metodo è annotato come transazionale in sola lettura perché:
	 *
	 * 1) Il repository usa EntityGraph per caricare relazioni LAZY (car, optionals, ecc.).
	 *    Hibernate ha bisogno di una sessione aperta per inizializzare correttamente
	 *    queste relazioni durante l’accesso e il mapping verso i DTO.
	 *
	 * 2) Senza una transazione attiva potremmo ottenere LazyInitializationException
	 *    quando accediamo a cfg.getCar(), cfg.getOptionals() o altre relazioni JPA.
	 *
	 * 3) readOnly = true indica a Spring/Hibernate che il metodo esegue solo operazioni
	 *    di lettura:
	 *      - evita il dirty checking cioè il controllo delle entità modificate
	 *      - migliora leggermente le performance
	 *      - previene flush non necessari verso il database.cioè operazioni di scrittura
	 *
	 * 4) La transazione viene definita nel Service (non nel Repository) perché la
	 *    transazione rappresenta il confine del caso d’uso applicativo e non del
	 *    singolo accesso ai dati.
	 */
	@Transactional(readOnly = true)
	public CarConfigSummaryDto summary(long configId, String username) {
		
		//recupero la configurazione dal repository
		CarConfig config = carConfigRepository.findSummaryByIdAndUsername(configId, username)
			.orElseThrow(() -> new ResourceNotFoundException("Configuration not found"));
		
		return toSummary(config);
		
	}
	
	CarConfigSummaryDto toSummary(CarConfig config) {
		
		Car car = config.getCar();

	    CarSummaryDto carSummary = new CarSummaryDto(
	            car.getId(),
	            car.getBrand(),
	            car.getModel(),
	            car.getInfo(),
	            car.getYear(),
	            car.getEngine(),
	            car.getFuel(),
	            car.getGearbox(),
	            car.getTraction(),
	            car.getCategory(),
	            car.getPowerCv(),
	            car.getPowerKwh(),
	            car.getMaxSpeed(),
	            car.getExpectedConsumption(),
	            car.getHeight(),
	            car.getWidth(),
	            car.getLength(),
	            car.getWeightKg(),
	            car.getTrunkLiters(),
	            car.getTankLiters(),
	            car.getWheelInches(),
	            car.getBasePrice()
	    );

	    var optionals = (config.getOptionals() == null
	            ? List.<OptionalItem>of()
	            : config.getOptionals())
	            .stream()
	            .map(optional -> new OptionalItemDto(
	                    optional.getId(),
	                    optional.getName(),
	                    optional.getPrice()
	            ))
	            .toList();

	    return new CarConfigSummaryDto(
	            config.getId(),
	            label(car),
	            config.getColor(),
	            config.getTotalPrice(),
	            config.getCreatedAt(),
	            carSummary,
	            optionals
	    );
		
	}
	
	
	@Transactional
	//metodo per creare una nuova configurazione
	public Long create(CreateCarConfigRequest req, String username) {
		
		//recupero l'utente dal repository
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		
		//recupero la macchina dal repository
		Car car = carRepository.findById(req.carId())
				.orElseThrow(() -> new ResourceNotFoundException("Car not found"));
		
		//recupero gli id opzionali dalla richiesta
		List<Long> optionalIds = (req.optionalIds() == null ? List.<Long>of() : req.optionalIds());
		
		//recupero gli oggetti optionalItem dal repository
		List<OptionalItem> optionalItems = optionalIds.isEmpty()? List.<OptionalItem>of() : 
			optionalRepository.findByIds(Set.copyOf(optionalIds));
		
		//controllo che tutti gli optional richiesti esistano
		if(optionalItems.size() != optionalIds.size()) {
			throw new ResourceNotFoundException("One or more optional items not found");
		}
		
		CarConfig config = new CarConfig();
		
		//popolo la configurazione
		config.setUser(user);
		config.setCar(car);
		config.setColor(req.color());
		config.setOptionals(optionalItems);
		config.setTotalPrice(calculateTotalPrice(car, optionalItems));
		        
		
		//salvo la configurazione nel repository
		CarConfig savedConfig = carConfigRepository.save(config);
		
		return savedConfig.getId();
		
	}
	
	
	@Transactional
	public void delete(Long id, String username) {

	    CarConfig config = carConfigRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Config not found: " + id));

	    // sicurezza: controlliamo che appartenga all'utente loggato
	    if (config.getUser() == null ||
	        config.getUser().getUsername() == null ||
	        !config.getUser().getUsername().equals(username)) {

	        // uso 404 invece di 403 per non rivelare che esiste
	        throw new ResourceNotFoundException("Config not found: " + id);
	    }

	    carConfigRepository.deleteByIdAndUsername(id, username);
	}
	
	
	public List<PickupLocationListItemDto> listPickupLocations() {
	    return pickupLocationRepository.findAll().stream()
	            .map(loc -> new PickupLocationListItemDto(
	                    loc.getId(),
	                    loc.getCity(),
	                    loc.getAddress()
	            ))
	            .toList();
	}
	
	
	
	//metodo per creare l'etichetta della macchina
	private String label(Car car) {
        String year = car.getYear() == 0 ? "" : " " + car.getYear();
        String fuel = (car.getFuel() == null || car.getFuel().isBlank()) ? "" : " " + car.getFuel();
        return car.getBrand() + " " + car.getModel() + year + fuel;
    }
	
	
	//metodo per calcolare il prezzo totale della configurazione
	private double calculateTotalPrice(Car car, List<OptionalItem> optionals) {
		
		double total = car.getBasePrice();
		for(OptionalItem o : optionals) {
			total += o.getPrice();
		}
		return total;
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
}



