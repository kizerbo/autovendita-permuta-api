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
import jakarta.persistence.Table;

@Entity
@Table(name = "Car_images")
public class CarImage {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	/**
	* L'immagine è associata a un solo optional, 
	* e l'optional ha una sola immagine
	* nullable = false perché ogni immagine deve essere associata a un optional
	*/
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "car_id", nullable = false)
	private Car car;
	
	@Column(nullable = false, unique = true)
	private String storagekey;
	
	//metadati dell'immagine, utili per la gestione dello storage e 
	//per eventuali operazioni di visualizzazione o download
	@Column(nullable=false)
	String originalFilename;
	
	@Column(nullable=false)
	private String contentType;
	
	@Column(nullable=false)
	private Long size;
	
	private Instant createdAt= Instant.now();

	
	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public Car getCar() { return car; }
	public void setCar(Car car) { this.car = car; }

	public String getStoragekey() { return storagekey; }
	public void setStoragekey(String storagekey) { this.storagekey = storagekey; }

	public String getOriginalFilename() { return originalFilename; }
	public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

	public String getContentType() { return contentType; }
	public void setContentType(String contentType) { this.contentType = contentType; }

	public Long getSize() { return size; }
	public void setSize(Long size) { this.size = size; }
	
	public Instant getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
	
}
