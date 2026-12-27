package io.github.kizerbo.autovenditapermutaapi.domain;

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
@Table(name = "optional_images")
public class OptionalImage {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	/**
	* L'immagine è associata a un solo optional, 
	* e l'optional ha una sola immagine
	* nullable = false perché ogni immagine deve essere associata a un optional
	*/
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "optional_item_id", nullable = false)
	private OptionalItem optionalItem;
	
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

	public Long getId() { return id; }
	

	public OptionalItem getOptionalItem() { return optionalItem; }
	public void setOptionalItem(OptionalItem optionalItem) { this.optionalItem = optionalItem; }

	public String getStoragekey() { return storagekey; }
	public void setStoragekey(String storagekey) { this.storagekey = storagekey; }

	public String getOriginalFilename() { return originalFilename; }
	public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

	public String getContentType() { return contentType; }
	public void setContentType(String contentType) { this.contentType = contentType; }

	public Long getSize() { return size; }
	public void setSize(Long size) { this.size = size; }

	
}
