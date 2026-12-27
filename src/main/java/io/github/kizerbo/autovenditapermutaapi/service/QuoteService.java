package io.github.kizerbo.autovenditapermutaapi.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import io.github.kizerbo.autovenditapermutaapi.common.CommonUtils;
import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.CarConfig;
import io.github.kizerbo.autovenditapermutaapi.domain.PickupLocation;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteRequest;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteStatus;
import io.github.kizerbo.autovenditapermutaapi.domain.QuoteType;
import io.github.kizerbo.autovenditapermutaapi.domain.TradeInImage;
import io.github.kizerbo.autovenditapermutaapi.domain.TradeInVehicle;
import io.github.kizerbo.autovenditapermutaapi.dto.AdminQuoteSummaryDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteBackOfficeDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteCreateDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteDetailsDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteListItemDto;
import io.github.kizerbo.autovenditapermutaapi.dto.QuoteResponseDto;
import io.github.kizerbo.autovenditapermutaapi.dto.StorageUploadResult;
import io.github.kizerbo.autovenditapermutaapi.dto.TradeInBackOfficeDto;
import io.github.kizerbo.autovenditapermutaapi.dto.TradeInResponseDto;
import io.github.kizerbo.autovenditapermutaapi.exception.ResourceNotFoundException;
import io.github.kizerbo.autovenditapermutaapi.repository.port.CarConfigRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.OrderRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.PickupLocationRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.QuoteRequestRepository;
import io.github.kizerbo.autovenditapermutaapi.repository.port.StoragePort;


@Service
public class QuoteService {
	
	// logger per tracciare il flusso di esecuzione e eventuali errori durante la creazione del preventivo, soprattutto durante l'upload delle immagini
	private static final Logger log = LoggerFactory.getLogger(QuoteService.class);
	
	private final CarConfigRepository CarConfigRepo;
	private final PickupLocationRepository pickupLocationRepo;
	private final QuoteRequestRepository quoteRepo;
	private final OrderRepository orderRepo;
	private final StoragePort storage;
	private final CommonUtils commonUtils;
	private final CarConfigService carConfigService;
	
	// costante per la percentuale massima di sconto sul valore di acquisto del veicolo di permuta, ad esempio 30%
	//static -> perché è una costante condivisa da tutte le istanze del servizio
	private static final BigDecimal MAX_TRADEIN_PERCENT = new BigDecimal("0.30"); // 30%
	
	public QuoteService(CarConfigRepository carConfigRepo, PickupLocationRepository pickupLocationRepo,
						QuoteRequestRepository quoteRepo, StoragePort storage, CommonUtils commonUtils,
						OrderRepository orderRepo, CarConfigService carConfigService) {
		this.CarConfigRepo = carConfigRepo;
		this.orderRepo = orderRepo;
		this.pickupLocationRepo = pickupLocationRepo;
		this.quoteRepo = quoteRepo;
		this.storage = storage;
		this.commonUtils = commonUtils;
		this.carConfigService = carConfigService;
	}
	
	// Il metodo createQuote è il metodo principale del servizio QuoteService, responsabile della creazione di una 
	// nuova richiesta di preventivo (QuoteRequest) sulla base dei dati forniti dall'utente attraverso un oggetto QuoteCreateDto,
	@Transactional
	public QuoteResponseDto createQuote(QuoteCreateDto dto, List<MultipartFile> images, Long userId) {
		
		// Validazione input:
		
		if(dto == null) throw new IllegalArgumentException("data mancante");
		if(dto.carConfigId() == null) throw new IllegalArgumentException("carConfigId obligatorio");
		if(dto.pickupLocationId() == null) throw new IllegalArgumentException("pickupLocation obligatorio");
		if(dto.quoteType() == null) throw new IllegalArgumentException("quoteType obligatorio");
		
		// a parte la validazione  di nullita, recuperiamo anche l'entita CarConfig perche ci serve creare la QuoteRequest
		CarConfig cfg = CarConfigRepo.findById(dto.carConfigId())
				.orElseThrow(() -> new IllegalArgumentException("carConfigId non valido"));
		
		// sicurezza : validazione che il carConfigId appartenga all'utente corrente, altrimenti potrebbe essere 
		// un tentativo di accesso a dati di altri utentikiz
		if(cfg.getUser().getId() != userId) throw new IllegalArgumentException("carConfigId non appartiene all'utente corrente");
		
		// validazione che la pickupLocationId esista nel database, altrimenti potrebbe essere un tentativo
		// di accesso a dati di altri utenti o a dati non validi
		PickupLocation location = pickupLocationRepo.findById(dto.pickupLocationId())
				.orElseThrow(() -> new IllegalArgumentException("pickupLocationId non trovata"));
		
		// validazione che non esista già una richiesta di preventivo per la stessa configurazione auto,
		//altrimenti potrebbe essere un tentativo di creare richieste duplicate o di accedere a dati di altri utenti
		if(quoteRepo.existsByCarConfigId(dto.carConfigId()))
			throw new IllegalArgumentException("Esiste già una richiesta di preventivo per questa configurazione auto");
		
		
		// VALIDAZIONE QUOTE TYPE E TRADE-IN:
		
		if (dto.quoteType() == QuoteType.WITHOUT_TRADEIN) {
			if (dto.tradeIn() != null) {
				throw new IllegalArgumentException("tradeIn deve essere null se quoteType è WITHOUT_TRADEIN");
			}
			if (images != null && !images.isEmpty()) {
				throw new IllegalArgumentException("Non è possibile caricare immagini se quoteType è WITHOUT_TRADEIN");
			}
		} else if(dto.quoteType() == QuoteType.WITH_TRADEIN) {
			if (dto.tradeIn() == null) 
				throw new IllegalArgumentException("tradeIn è obbligatorio se quoteType è WITH_TRADEIN");
		} else {
		    throw new IllegalArgumentException("quoteType non valido");
		}
		
		// Se tutte le validazioni passano, possiamo procedere con la creazione della QuoteRequest
		// tranne 
		QuoteRequest qr = new QuoteRequest();
		qr.setCarConfig(cfg);
		qr.setPickupLocation(location);
		qr.setQuoteType(dto.quoteType());
		qr.setStatus(QuoteStatus.PENDING);// lo stato iniziale della richiesta di preventivo è PENDING, poi se quoteType è QuoteType.WITH_TRADEIN modifichiamo
		
		// Se il tipo di preventivo è WITH_TRADEIN, creiamo anche il TradeInVehicle associato alla QuoteRequest 
		// e salviamo la QuoteRequest con il TradeInVehicle associato.
		// perche viene salvato anche senza immagini, che vengono gestite a parte, 
		// e perche il metodo upload delle immagini ha bisogno dell'id della Quoterequest e del TradeInVehicle,quindi si crea prima
		// e poi si salvano le immagini, altrimenti non avremmo l'id della QuoteRequest e del TradeInVehicle per associarle.
		
		if(dto.quoteType() == QuoteType.WITH_TRADEIN) {
			
			//fin qua il campo TradeInVehicle del qr è ancora null -> lo creaiamo
			TradeInVehicle tiv = new TradeInVehicle();
			
			tiv.setBrand(dto.tradeIn().brand());
			tiv.setModel(dto.tradeIn().model());
			tiv.setYear(dto.tradeIn().year());
			tiv.setKm(dto.tradeIn().km());
			tiv.setPurchaseValue(dto.tradeIn().purchaseValue());
			
			// stabilisce la relazione bidirezionale tra QuoteRequest e TradeInVehicle 
			//e garantisce che il veicolo di permuta sia correttamente associato alla richiesta di preventivo e viceversa.
			tiv.setQuoteRequest(qr);
			
			qr.setTradeInVehicle(tiv); 
			qr.setStatus(QuoteStatus.PENDING);
			qr.setExpiresAt(null); 
			
		}else {
			qr.markAsFinalized(); // setta a FINALIZED E setta expiresAt alla data di creazione + 15 giorni per confermare l'ordine

		}
		// ✅ QUI (prima del primo save) calcoli e setti i prezzi
		iniatializePrice(qr, cfg, dto);
		
		quoteRepo.save(qr);
		
		if (dto.quoteType() == QuoteType.WITH_TRADEIN && images != null && !images.isEmpty()) {
			
			TradeInVehicle tiv = qr.getTradeInVehicle();
			
			for (MultipartFile file : images) {

			    log.info("IMG start name={} size={} ct={}",
			            file.getOriginalFilename(), file.getSize(), file.getContentType());

			    validateImage(file);
			    log.info("IMG validated OK");

			    StorageUploadResult up;
			    up = storage.uploadTradeInImage(qr.getId(), tiv.getId(), file);
			   
			    TradeInImage img = new TradeInImage();
			    img.setStoragekey(up.storageKey());
			    img.setOriginalFilename(up.originalFilename());
			    img.setContentType(up.contentType());
			    img.setSize(up.size());
			    
			    /**
			     * stabilisce la relazione bidirezionale tra TradeInVehicle e TradeInImage
			     * e nel metodo addImage, oltre ad aggiungere l'immagine alla lista delle immagini del veicolo di permuta,
			     * set anche il TradeInVehicle sull'immagine.
			     */
			    tiv.addImage(img);
			}
			
			qr.setStatus(QuoteStatus.PENDING);
			qr = quoteRepo.save(qr);//salva la QuoteRequest con il TradeInVehicle associato e le immagini associate al TradeInVehicle
			
		}
		
		// restituisce la QuoteResponseDto con i dettagli della QuoteRequest appena creata, 
		// con URL firmati per le immagini che scadono dopo 15 minuti perche potrebbero contenere 
		// informazioni sensibili e non vogliamo che siano accessibili per sempre, ma solo per un periodo di tempo limitato,
		// in modo da garantire una maggiore sicurezza e protezione dei dati degli utenti.
		return toDo(qr, 60 * 15);
		
		
	}
	
	// Il metodo details è un metodo di servizio che recupera i dettagli di una specifica richiesta di preventivo (QuoteRequest)
	
	/**
	 * Metodo di sola lettura.
	 *
	 * Usiamo @Transactional(readOnly = true) perché questo metodo:
	 * - Recupera un'entità JPA dal database
	 * - Accede a relazioni LAZY (es. carConfig, tradeInVehicle, images)
	 * - Mappa l'entità in un DTO
	 *
	 * Senza una transazione attiva, Hibernate chiuderebbe la sessione
	 * dopo la findById(), e l'accesso a proprietà LAZY genererebbe
	 * una LazyInitializationException.
	 *
	 * readOnly = true:
	 * - Mantiene aperta la sessione per tutta la durata del metodo
	 * - Evita flush inutili
	 * - Migliora le performance
	 * - Indica semanticamente che non vengono fatte modifiche al database
	 *
	 * Regola: ogni metodo di "dettaglio" o "lettura con relazioni LAZY"
	 * nel service layer dovrebbe essere annotato come readOnly.
	 */
	@Transactional(readOnly = true)
	@PreAuthorize("hasAnyRole('ADMIN', 'SEGRETARY')")
	public QuoteBackOfficeDetailsDto details(
	        Long quoteId) {

	    QuoteRequest quote = quoteRepo.findByIdAndStatusAndQuoteType(quoteId, QuoteStatus.PENDING, QuoteType.WITH_TRADEIN)
	            .orElseThrow(() ->new ResourceNotFoundException("Preventivo con permuta in attesa non trovato") );

	    TradeInVehicle vehicle = quote.getTradeInVehicle();

	    if (vehicle == null) {
	        throw new IllegalStateException("I dati dell'auto usata sono mancanti");
	    }

	    List<String> signedImageUrls = vehicle.getImages().stream().map(image -> storage.createSignedUrl(image.getStoragekey(), 60 * 15)).toList();

	    TradeInBackOfficeDto tradeIn =
	            new TradeInBackOfficeDto(
	                    vehicle.getBrand(),
	                    vehicle.getModel(),
	                    vehicle.getYear(),
	                    vehicle.getKm(),
	                    vehicle.getPurchaseValue(),
	                    signedImageUrls
	            );

	    return new QuoteBackOfficeDetailsDto(
	            quote.getCarConfig()
	                    .getUser()
	                    .getUsername(),

	            quote.getFinalPrice(),
	            quote.getQuoteType(),
	            quote.getStatus(),
	            tradeIn
	    );
	}
	
	// Il metodo validateImage è un metodo di utilità che esegue alcune validazioni di base su un file immagine caricato,
	private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File vuoto");
        String ct = file.getContentType();
        if (ct == null || !ct.startsWith("image/")) throw new IllegalArgumentException("Solo immagini");
        long max = 5L * 1024 * 1024;
        if (file.getSize() > max) throw new IllegalArgumentException("Immagine troppo grande (max 5MB)");
    }
	
	
	// Il metodo toDo è un metodo di utilità che converte una QuoteRequest in una QuoteResponseDto,
	private QuoteResponseDto toDo(QuoteRequest qr, int expiresSec) {
		
		if(qr.getQuoteType() != QuoteType.WITHOUT_TRADEIN) {
			TradeInResponseDto tradeInDto = null;
			
			if (qr.getTradeInVehicle() != null) {
					
				TradeInVehicle tiv = qr.getTradeInVehicle();
				
				tradeInDto = new TradeInResponseDto(
						tiv.getId(),
						tiv.getBrand(),
						tiv.getYear(),
						tiv.getKm(),
						tiv.getPurchaseValue(),
						
						tiv.getImages().stream()
							.map(img -> storage.createSignedUrl(img.getStoragekey(), expiresSec))
			                .toList()
		
						);
			}
			
			return new QuoteResponseDto(
					qr.getId(),
					qr.getCarConfig().getId(),
					qr.getPickupLocation().getId(),
					qr.getQuoteType(),
					qr.getFinalPrice(),
					qr.getCreatedAt(),
					qr.getStatus(),
					tradeInDto
					);
		}
		
		return new QuoteResponseDto(
				qr.getId(),
				qr.getCarConfig().getId(),
				qr.getPickupLocation().getId(),
				qr.getQuoteType(),
				qr.getFinalPrice(),
				qr.getCreatedAt(),
				qr.getStatus(),
				null 
				
				);
		
		
	}
	
	/** Il metodo listQuotesForUser è un metodo di servizio che recupera tutte 
	* le richieste di preventivo (QuoteRequest) associate a un determinato utente 
	* (userId) e le trasforma in una lista di QuoteResponseDto, con URL firmati 
	* per le immagini che scadono dopo 15 minuti se presenti, altrimenti null.
	*/
	public List<QuoteResponseDto> listQuotesForUser(Long userId) {
		return quoteRepo.findByCarConfigUserId(userId).stream()
				.map(qr -> toDo(qr, 60 * 15))
				.toList();
	}
	
	public List<QuoteListItemDto> listQuotes(String username) {

	    return quoteRepo.findAllByUsername(username)
	            .stream()
	            .map(qr -> new QuoteListItemDto(
	                    qr.getId(),
	                    commonUtils.label(qr.getCarConfig().getCar())
	            ))
	            .toList();
	}
	
	public QuoteDetailsDto quoteDetails (Long id, String username) {
		QuoteRequest quote = quoteRepo.findDetailsByIdAndUsername(id, username)
				.orElseThrow(() -> new IllegalArgumentException("Preventivo non trovato"));
		
		boolean orderCreated =
		        orderRepo.existsByQuoteRequest_Id(quote.getId());
		
		
		System.out.println(
			    "QUOTE " + quote.getId()
			    + " - ORDER CREATED: " + orderCreated
			);
		Car car = quote.getCarConfig().getCar();
		String imageUrl = commonUtils.firstImage(car);
		BigDecimal finalPrice = quote.getFinalPrice();
		
		return new QuoteDetailsDto(
				id,
				quote.getCarConfig().getId(),
				imageUrl,
				finalPrice,
				commonUtils.calculateMinimumDeposit(finalPrice),
				quote.getStatus(),
				quote.getExpiresAt(),
				orderCreated
		);
		
	}
	
	@Transactional
	@PreAuthorize("hasAnyRole('ADMIN', 'SEGRETARY')")
	public void finalizeQuote (Long quoteId, BigDecimal tradeInValue) {
		
		QuoteRequest quote = quoteRepo.findByIdAndStatusAndQuoteType(quoteId, QuoteStatus.PENDING, QuoteType.WITH_TRADEIN)
		        .orElseThrow(() ->new ResourceNotFoundException("Preventivo con permuta in attesa non trovato"));
		
		if (tradeInValue == null || tradeInValue.compareTo(BigDecimal.ZERO) < 0) {
			throw new IllegalArgumentException( "La valutazione non può essere negativa");           
		}
		
		if (tradeInValue.compareTo(quote.getBasePrice()) > 0) {
	        throw new IllegalArgumentException("La valutazione non può superare il prezzo dell'auto" );
	    }
		
		BigDecimal appliedValue = tradeInValue.setScale(2, RoundingMode.HALF_UP);
		BigDecimal finalPrice = quote.getBasePrice().subtract(appliedValue).setScale(2, RoundingMode.HALF_UP);
               
	    quote.setTradeInAppliedValue(appliedValue);
	    quote.setFinalPrice(finalPrice);
	    quote.markAsFinalized();
	
		quoteRepo.save(quote);
	}
	
	@Transactional(readOnly =true)
	@PreAuthorize("hasAnyRole('ADMIN', 'SEGRETARY')")
	public Page <QuoteListItemDto>  getQuoteByFilters(QuoteStatus status, QuoteType quoteType, Long userId, String brand, Long pickupLocationId, String search, int page) {
		
		if(page < 0) {
			throw new IllegalArgumentException("La pagina deve essere maggiore o uguale a zero.");
		}
		Page<QuoteRequest> quotes =  quoteRepo.findQuoteByFilters(status, quoteType, userId, normalizeFilter(brand), pickupLocationId, normalizeFilter(search), page, 5);
		
		if( page<0 && page >= quotes.getTotalPages()) {
			throw new IllegalArgumentException("inesistente");
		}
		return quotes.map((quote) -> new QuoteListItemDto(quote.getId(), commonUtils.label(quote.getCarConfig().getCar())));	
	}
	
	@Transactional(readOnly = true)
	@PreAuthorize("hasRole('ADMIN')")
	public AdminQuoteSummaryDto getAdminQuoteSummary(Long quoteId) {
	    QuoteRequest quote = quoteRepo.findById(quoteId)
	            .orElseThrow(() -> new ResourceNotFoundException("Preventivo non trovato"));

	    CarConfig configuration = quote.getCarConfig();
	    PickupLocation pickupLocation = quote.getPickupLocation();

	    return new AdminQuoteSummaryDto(
	            quote.getId(),
	            configuration.getUser().getUsername(),
	            quote.getStatus(),
	            quote.getQuoteType(),
	            quote.getCreatedAt(),
	            pickupLocation.getCity(),
	            pickupLocation.getAddress(),
	            quote.getBasePrice(),
	            quote.getTradeInAppliedValue(),
	            quote.getFinalPrice(),
	            carConfigService.toSummary(configuration)
	    );
	}
	
	
	/**
	 * Calcola e salva nello snapshot del preventivo:
	 * - basePrice: prezzo configurazione al momento della richiesta (snapshot)
	 * - tradeInRequestedValue: valore inserito dall’utente (0 se senza permuta)
	 * - tradeInAppliedValue: Valutazione ufficiale dell’impiegato: inizialmente non esiste.
	 *
	 * Importante: va chiamato PRIMA del primo save(qr), perché i campi sono nullable=false.
	 */
	private void iniatializePrice(QuoteRequest qr, CarConfig cfg, QuoteCreateDto dto) {

//	    // 1) basePrice: snapshot del prezzo della configurazione
//	    //    Se cfg.getTotalPrice() è double:
//	    BigDecimal basePrice = money(cfg.getTotalPrice());
//
//	    // Se invece totalPrice fosse già BigDecimal:
//	    // BigDecimal basePrice = money(cfg.getTotalPrice());
//
//	    // 2) requested: valore inserito dall’utente (0 se WITHOUT_TRADEIN)
//	    BigDecimal requested = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
//
//	    if (dto.quoteType() == QuoteType.WITH_TRADEIN) {
//	        // dto.tradeIn() è obbligatorio (lo hai già validato prima)
//	        // purchaseValue è il valore che l’utente dichiara
//	        requested = money(dto.tradeIn().purchaseValue());
//
//	        // Non accettiamo valori negativi
//	        if (requested.compareTo(BigDecimal.ZERO) < 0) {
//	            throw new IllegalArgumentException("purchaseValue non può essere negativo");
//	        }
//	    }
//
//	    // 3) maxAllowed: tetto massimo di permuta applicabile (es. 30% del basePrice)
//	    //    Esempio: base=50.000 -> maxAllowed=15.000
//	    BigDecimal maxAllowed = basePrice.multiply(MAX_TRADEIN_PERCENT)
//	            .setScale(2, RoundingMode.HALF_UP);
//
//	    // In ogni caso, non ha senso applicare più del prezzo base
//	    maxAllowed = min(maxAllowed, basePrice);
//
//	    // 4) applied: quanto applichi davvero (min tra requested e maxAllowed)
//	    BigDecimal applied = min(requested, maxAllowed);
//
//	    // 5) finalPrice: base - applied
//	    BigDecimal finalPrice = basePrice.subtract(applied)
//	            .setScale(2, RoundingMode.HALF_UP);
//
//	    // 6) Salvo lo snapshot economico nel QuoteRequest (tutti nullable=false)
//	    qr.setBasePrice(basePrice);
//	    qr.setTradeInRequestedValue(requested);
//	    qr.setTradeInAppliedValue(applied);
//	    qr.setFinalPrice(finalPrice);
		
		
		// 1) basePrice: snapshot del prezzo della configurazione
	    //    Se cfg.getTotalPrice() è double:
	    BigDecimal basePrice = money(cfg.getTotalPrice());
		
	    // Se invece totalPrice fosse già BigDecimal:
	    // BigDecimal basePrice = money(cfg.getTotalPrice());
	    
	    // 2) requested: valore inserito dall’utente (0 se WITHOUT_TRADEIN)
	    BigDecimal requested = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
	    
	    if (dto.quoteType() == QuoteType.WITH_TRADEIN) {
	        // dto.tradeIn() è obbligatorio (già validato prima)
	        // purchaseValue è il valore che l’utente dichiara
	        requested = money(dto.tradeIn().purchaseValue());

	        // Non accettiamo valori negativi
	        if (requested.compareTo(BigDecimal.ZERO) < 0) {
	            throw new IllegalArgumentException("purchaseValue non può essere negativo");
	        }
	    }
	    
	    // 6) Salvo lo snapshot economico nel QuoteRequest (tutti nullable=false)
	    qr.setBasePrice(basePrice);
	    qr.setTradeInRequestedValue(requested);
	    qr.setTradeInAppliedValue(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
	    
	    // Finché l’impiegato non valuta la permuta,
	    // il prezzo rimane quello della configurazione.
	    qr.setFinalPrice(basePrice);
		
	}
	
	// Il metodo money è un metodo di utilità che converte un valore double in un BigDecimal con 2 cifre decimali,
	// static perché è un metodo di utilità che non dipende dallo stato dell'istanza del servizio,
	// e può essere usato senza creare un'istanza di QuoteService,
	private static BigDecimal money(double val) {
		return BigDecimal.valueOf(val).setScale(2, RoundingMode.HALF_UP);
	}
	
	// Il metodo money è un metodo di utilità che converte un valore BigDecimal in un BigDecimal con 2 cifre decimali,
	// se il valore è null, restituisce BigDecimal.ZERO con 2 cifre decimali, altrimenti restituisce il valore con 2 cifre decimali.
	private static BigDecimal money(BigDecimal val) {
		if(val == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		return val.setScale(2, RoundingMode.HALF_UP);
	}
	
	
	private String normalizeFilter(String value) {
    	return value == null ? "" : value.trim();
    }
	

	
}




