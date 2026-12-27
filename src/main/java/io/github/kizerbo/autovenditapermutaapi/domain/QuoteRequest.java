package io.github.kizerbo.autovenditapermutaapi.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;


@Entity
@Table(	name = "quote_requests")

public class QuoteRequest {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "car_config_id", nullable = false , unique = true)
	private CarConfig carConfig;
	
	@OneToOne(mappedBy = "quoteRequest", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private Order order;
	
	//non avendo messo qua optional = false, è possibile che una richiesta di 
	//preventivo non abbia un veicolo di permuta associato,
	
	@OneToOne(mappedBy = "quoteRequest", cascade = CascadeType.ALL, orphanRemoval = true)
	private TradeInVehicle tradeInVehicle;
	
	
	//fetch lazy per evitare di caricare la location se non necessario, 
	//perché potrebbe essere un'entità pesante
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "pickup_location_id", nullable = false)
	private PickupLocation pickupLocation;
	
	//il tipo di preventivo (ad esempio, "WITH_TRADEIN" o "WITHOUT_TRADEIN") è 
	//importante per distinguere le diverse logiche di calcolo del preventivo
	//e per gestire correttamente le richieste di preventivo in base alla presenza o meno di un veicolo di permuta.
	
	@Enumerated(EnumType.STRING)
	@Column(name = "quote_type", nullable = false)
	private QuoteType quoteType;
	
	private LocalDateTime createdAt = LocalDateTime.now();
	
	private LocalDateTime expiresAt;
	
	// Prezzo configurazione al momento del preventivo
	// precision -> 12 cifre totali, scale -> 2 cifre decimali, per gestire prezzi fino a 999.999.999,99
	
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal basePrice;
	
	//Valore inserito dall’utente
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal tradeInRequestedValue;
	
	//Valore realmente applicato (dopo cap 30%)
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal tradeInAppliedValue;
	
	
	//Prezzo finale da pagare
	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal finalPrice;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private QuoteStatus status;
	

	
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public CarConfig getCarConfig() { return carConfig; }
	public void setCarConfig(CarConfig carConfig) { this.carConfig = carConfig; }

	public TradeInVehicle getTradeInVehicle() { return tradeInVehicle; }
	
	/**
	 * Nel setter di tradeInVehicle, oltre a impostare il veicolo di permuta sulla richiesta di preventivo,
	 * è importante anche impostare la richiesta di preventivo sul veicolo di permuta,cioè
	 * stabilire la relazione bidirezionale tra le due entità.
	 * In questo modo, quando si imposta un veicolo di permuta su una richiesta di preventivo, 
	 * si garantisce che il veicolo di permuta sia correttamente associato alla richiesta di preventivo e viceversa.
	*/
	public void setTradeInVehicle(TradeInVehicle tradeInVehicle) { 
		this.tradeInVehicle = tradeInVehicle; 
		 if (tradeInVehicle != null) {tradeInVehicle.setQuoteRequest(this);}
	}

	public LocalDateTime getCreatedAt() { return createdAt; }
	public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
	
	public LocalDateTime getExpiresAt() {return expiresAt;}
	public void setExpiresAt(LocalDateTime expiresAt) {this.expiresAt = expiresAt;}

	public PickupLocation getPickupLocation() { return pickupLocation; }
	public void setPickupLocation(PickupLocation pickupLocation) { this.pickupLocation = pickupLocation; }
	
	public QuoteType getQuoteType() { return quoteType; }
	public void setQuoteType(QuoteType quoteType) { this.quoteType = quoteType;}

	public BigDecimal getBasePrice() {return basePrice;}
	public void setBasePrice(BigDecimal basePrice) {this.basePrice = basePrice;}
	
	public BigDecimal getTradeInRequestedValue() {return tradeInRequestedValue;}
	public void setTradeInRequestedValue(BigDecimal tradeInRequestedValue) {this.tradeInRequestedValue = tradeInRequestedValue;}
	
	public BigDecimal getTradeInAppliedValue() {return tradeInAppliedValue;}
	public void setTradeInAppliedValue(BigDecimal tradeInAppliedValue) {this.tradeInAppliedValue = tradeInAppliedValue;}
	
	public BigDecimal getFinalPrice() {return finalPrice;}
	public void setFinalPrice(BigDecimal finalPrice) {this.finalPrice = finalPrice;}
	
	public QuoteStatus getStatus() {return status;}
	public void setStatus(QuoteStatus status) {this.status = status;}
	
	public void markAsFinalized(){
		this.setStatus(QuoteStatus.FINALIZED);
		this.setExpiresAt(LocalDateTime.now().plusDays(15));
	}
	
	
}
