package io.github.kizerbo.autovenditapermutaapi.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Id;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity

// Questa classe rappresenta un veicolo di permuta associato a una richiesta di preventivo.
@Table(
	name = "trade_in_vehicles",
	
	//in questo caso specifico serve proprio a garantire che ogni quote_request_id 
	//compaia una sola volta, quindi che: una richiesta di preventivo abbia al massimo un TradeInVehicle.
	uniqueConstraints = @UniqueConstraint(columnNames = {" quote_request_id"})	
)
public class TradeInVehicle {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private  Long id;
	
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "quote_request_id", nullable = false)
	private QuoteRequest quoteRequest;
	
	private String brand;
	private String model;
	private Integer year;
    private Integer km;
    private BigDecimal purchaseValue;
    
    /**
     * cascade = CascadeType.ALL per propagare tutte le operazioni (persist, merge, remove, refresh) cioè
     * se elimino un TradeInVehicle elimino anche tutte le immagini associate,
     * se salvo un TradeInVehicle salvo anche tutte le immagini associate, ecc.
    
     * orphanRemoval = true per eliminare automaticamente le immagini che non 
     * sono più associate a nessun TradeInVehicle,
    
     * mappedBy = "tradeInVehicle" per indicare che la relazione è gestita dalla proprietà "tradeInVehicle" 
     * nella classe TradeInImage,
     */
    @OneToMany(mappedBy = "tradeInVehicle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TradeInImage> images = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public QuoteRequest getQuoteRequest() { return quoteRequest; }
    public void setQuoteRequest(QuoteRequest quoteRequest) { this.quoteRequest = quoteRequest; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public Integer getKm() { return km; }
    public void setKm(Integer km) { this.km = km; }

    public BigDecimal getPurchaseValue() { return purchaseValue; }
    public void setPurchaseValue(BigDecimal purchaseValue) { this.purchaseValue = purchaseValue; }

    public List<TradeInImage> getImages() { return images; }
    
    /**
     * Nel metodo addImage, oltre ad aggiungere l'immagine alla lista delle immagini del veicolo di permuta,
     * è importante anche impostare il veicolo di permuta sull'immagine, cioè
     * assicurarsi che la relazione bidirezionale tra TradeInVehicle e TradeInImage sia mantenuta correttamente.
     * non faciamo setter per le immagini perché vogliamo gestire l'aggiunta e la rimozione delle immagini 
     * solo attraverso i metodi addImage e removeImage,
     * in questo modo possiamo garantire che la relazione bidirezionale sia sempre mantenuta 
     * correttamente e evitare problemi di inconsistenza dei dati.
     */
    
    public void addImage(TradeInImage img) {
        images.add(img);
        img.setTradeInVehicle(this);
    }

	
	

}
 