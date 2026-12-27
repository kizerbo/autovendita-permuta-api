package io.github.kizerbo.autovenditapermutaapi.domain;



import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "trade_in_images")
public class TradeInImage {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	/**
	 * L'immagine è associata a una sola richiesta di permuta, 
	 * e la richiesta di permuta ha una sola immagine
	 * nullable = false perché ogni immagine deve essere associata a una richiesta di permuta
	 */
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "trade_in_vehicle_id", nullable = false)
	private TradeInVehicle tradeInVehicle;
	
	//chiave per recuperare l'immagine dallo storage (su supabase)
	//la chiave deve essere unica per evitare conflitti nello storage
	
	

	@Column(nullable = false, unique = true)
	private String storagekey; 
	
	//metadati dell'immagine, utili per la gestione dello storage e 
	//per eventuali operazioni di visualizzazione o download
	@Column(nullable=false)
	private String originalFilename;
	
	//il content type (es. "image/jpeg") è utile per gestire correttamente 
	//l'immagine quando viene scaricata o visualizzata
	@Column(nullable=false)
	private String contentType;
	
	//la dimensione dell'immagine in byte, utile per la gestione dello storage
	//e per eventuali operazioni di visualizzazione o download
	@Column(nullable=false)
	private Long size;
	
	 // timestamp di creazione
    private Instant createdAt;

    // metodo eseguito automaticamente prima del persist
    //@PrePersist ->Questo metodo viene eseguito automaticamente prima che l’entità venga salvata nel database
    @PrePersist
    public void prePersist() {
        this.createdAt = Instant.now();
    }
	
	
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public TradeInVehicle getTradeInVehicle() { return tradeInVehicle; }
	public void setTradeInVehicle(TradeInVehicle tradeInVehicle) { this.tradeInVehicle = tradeInVehicle; }

	public String getStoragekey() { return storagekey; }
	public void setStoragekey(String storagekey) { this.storagekey = storagekey; }

	public String getOriginalFilename() { return originalFilename; }
	public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

	public String getContentType() { return contentType; }
	public void setContentType(String contentType) { this.contentType = contentType; }

	public Long getSize() { return size; }
	public void setSize(Long size) { this.size = size; }
	
	public Instant getCreatedAt() { return createdAt; }

}
