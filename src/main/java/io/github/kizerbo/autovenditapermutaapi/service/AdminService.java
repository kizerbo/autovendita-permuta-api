package io.github.kizerbo.autovenditapermutaapi.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.CarImage;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalImage;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;
import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.CarCreatedResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalCreatedResponse;
import io.github.kizerbo.autovenditapermutaapi.dto.OptionalItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.PickupLocationCreateRequest;
import io.github.kizerbo.autovenditapermutaapi.dto.UserListItemDto;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OptionalRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.PickupLocationRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.StoragePort;
import io.github.kizerbo.autovenditapermutaapi.repository.port.UserRepository;
import jakarta.transaction.Transactional;



@Service
public class AdminService {
	
	private static final Logger log = LoggerFactory.getLogger(QuoteService.class);
	
	private final CarRepository carRepository;
	private final OptionalRepository optionalRepository;
	private final StoragePort storage;
	private final PickupLocationRepository pickupLocationRepository;
	private final UserRepository userRepo;
	
	public AdminService(OptionalRepository optionalRepository, StoragePort storage, CarRepository carRepository, PickupLocationRepository pickupLocationRepository, UserRepository userRepo) {
		this.optionalRepository = optionalRepository;
		this.storage = storage;
		this.carRepository = carRepository;
		this.pickupLocationRepository = pickupLocationRepository;
		this.userRepo = userRepo;
	}
	
	
	
	
	// metodo per creare un nuovo optional con immagine
	
	@PreAuthorize("hasRole('ADMIN')")
	@Transactional
	public OptionalCreatedResponse createOptional(OptionalCreateRequest data, MultipartFile photo) {
		
		//validazione
		if(data.name() == null || data.name().isBlank()) {
			throw new IllegalArgumentException("Name is required");
		}
		
		// controllo se esiste già un optional con lo stesso nome e descrizione
		if(optionalRepository.existsByNameAndDescription(data.name(), data.description())) {
			throw new IllegalArgumentException("An optional with the same name and description already exists");
		}
		
		if (photo == null || photo.isEmpty()) {
	        throw new IllegalArgumentException("Photo is required");
	    }
		
		// save opt senza immagine per ora, poi aggiorno con URL
		OptionalItem opt = new OptionalItem();
		opt.setName(data.name());
		opt.setDescription(data.description());
		opt.setPrice(data.price());
		
		// salvo l'optional per generare l'id necessario per il nome dell'immagine
		opt = optionalRepository.save(opt);
		
		if(photo != null && !photo.isEmpty()) {
			var upload = storage.uploadCatalogImage("Optionals", opt.getId(), photo);
			
			OptionalImage img = new OptionalImage();
			
			log.info("Uploaded optional image: original filename={}, storage key={}, content type={}, size={}", 
					upload.originalFilename(), upload.storageKey(), upload.contentType(), upload.size());
			
			/**
			 * importante : img.setOptionalItem(opt); non viene piu fatta perché nel metodo addImage 
			 * di optionalItem c'é img.setOptionalItem(this);
			*/
			
			img.setStoragekey(upload.storageKey());
			img.setOriginalFilename(upload.originalFilename());
			img.setContentType(upload.contentType());
			img.setSize(upload.size());
			
			opt.addImage(img);
			
		}
		
		return new OptionalCreatedResponse(
				opt.getId(),
				opt.getName(),
				opt.getDescription(),
				opt.getPrice(),
				opt.getImages().stream().map(i -> storage.publicUrl(i.getStoragekey())).toList()
		);
	}
	
	
	
	
	// metodo per creare una nuova macchina con immagini e optional associati
	
	@PreAuthorize("hasRole('ADMIN')")
	@Transactional
	public CarCreatedResponse createCar( CarCreateRequest data, List<MultipartFile> photos) {
		
		
		// validazione
		if(data.brand() == null || data.brand().isBlank()) {
			throw new IllegalArgumentException("Brand is required");
		}
		
		if (data.model() == null || data.model().isBlank()) {
	        throw new IllegalArgumentException("model required");
	    }

	    if (data.info() == null || data.info().isBlank()) {
	        throw new IllegalArgumentException("info required");
	    }
	    
	    if (photos == null || photos.isEmpty()) {
	        throw new IllegalArgumentException("Photo is required");
	    }
	    
	    if(carRepository.existsByBrandAndModel(data.brand(), data.model())) {
	    	throw new IllegalArgumentException("A car with the same brand and model already exists");
	    }
	    
	    
	    Car car = new Car();
	    
	    
	    car.setBrand(data.brand());
	    car.setModel(data.model());
	    car.setInfo(data.info());
	    car.setYear(data.year());
	    
	    car.setEngine(data.engine());
	    car.setFuel(data.fuel());
	    car.setGearbox(data.gearbox());
	    car.setTraction(data.traction()); 
	    car.setCategory(data.category());

	    car.setPowerCv(data.powerCv());
	    car.setPowerKwh(data.powerKwh());

	    car.setMaxSpeed(data.maxSpeed());
	    car.setExpectedConsumption(data.expectedConsumption());

	    car.setHeight(data.height());
	    car.setWidth(data.width());
	    car.setLength(data.length());

	    car.setWeightKg(data.weightKg());
	    car.setTrunkLiters(data.trunkLiters());
	    car.setTankLiters(data.tankLiters());
	    car.setWheelInches(data.wheelInches());
	    car.setBasePrice(data.basePrice());
	    
	    // colors
	    if (data.colors() != null && !data.colors().isEmpty()) {
	    	car.setAllColors(data.colors());
	    }
	    	
	    // optionals
	    if(data.optionalIds() != null && !data.optionalIds().isEmpty()) {
	    	List <OptionalItem> optionals = optionalRepository.findByIds(data.optionalIds());
	    	
	    	if(optionals.size() != data.optionalIds().size()) {
	    		throw new IllegalArgumentException("One or more optional items not found");
	    	}
	    	
	    	//associo gli optional alla macchina
	    	optionals.forEach(car::addOptional);
	    }
	    
	    //prima salvo per ottenere l'id
	    car = carRepository.save(car);
	    
	    // upload di tutte le immagini 
	    if(photos != null && !photos.isEmpty()) {
	    	for(MultipartFile photo : photos) {
	    		if(photo == null || photo.isEmpty()) {
	    			continue;
	    		}
	    		
	    		var upload = storage.uploadCatalogImage("Cars", car.getId(), photo);
	    		
	    		CarImage img = new CarImage();
	    		
	    		img.setStoragekey(upload.storageKey());
	    		img.setOriginalFilename(upload.originalFilename());
	    		img.setContentType(upload.contentType());
	    		img.setSize(upload.size());
	    		
	    		car.addCarImage(img);
	 	    		
	    	}
	    	
	    	car = carRepository.save(car); // salvo di nuovo per aggiornare le immagini
	    	
	    }
	    
	    return new CarCreatedResponse(
				car.getId(),
				car.getBrand(),
				car.getModel(),
				car.getOptionals().stream().map(o -> new OptionalCreatedResponse(
						o.getId(),
						o.getName(),
						o.getDescription(),
						o.getPrice(),
						o.getImages().stream().map(i -> storage.publicUrl(i.getStoragekey())).toList()
				)).toList(),
				car.getCarImages().stream().map(i -> storage.publicUrl(i.getStoragekey())).toList()
		);
		
	}
	
	
	@PreAuthorize("hasRole('ADMIN')")
	public Long createPickupLocation(PickupLocationCreateRequest data) {
		// validazione
		if(data.city() == null || data.city().isBlank()) {
			throw new IllegalArgumentException("Name is required");
		}
		
		if (data.address() == null || data.address().isBlank()) {
	        throw new IllegalArgumentException("Address is required");
	    }
		
		PickupLocation loc = new PickupLocation();
		loc.setCity(data.city());
		loc.setAddress(data.address());
		
		return pickupLocationRepository.save(loc).getId();
		
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	public List<OptionalItemDto> listOptionals() {
		return optionalRepository.findAll().stream()
				.map(optional -> new OptionalItemDto(
						optional.getId(),
						optional.getName(),
						optional.getPrice()))
				.toList();
	}
	
	// Ricerca gli optional per nome con paginazione (20 elementi per pagina),
	// valida l'indice della pagina, normalizza il testo di ricerca
	// e converte le entità in DTO mantenendo le informazioni di paginazione.
	@PreAuthorize("hasRole('ADMIN')")
	public Page<OptionalItemDto> searchOptionals(String search, int page){
		
		if(page < 0) {
			throw new IllegalArgumentException("La pagina deve essere maggiore o uguale a zero.");
		}
		
		String searchText = search == null ? "" : search.trim();
		
		return optionalRepository.searchOptionalByName(searchText, page, 5)
				.map((optional) -> new OptionalItemDto(
						optional.getId(),
						optional.getName(),
						optional.getPrice()
					)
				);
		
	}

	@PreAuthorize("hasRole('ADMIN')")
	public List<UserListItemDto> listUsers(){
		
		return userRepo.findAll().stream()
				.map(user -> new UserListItemDto(user.getId(), user.getUsername(),user.getRole()))
				.toList();
	}
	
	
	
	
}
