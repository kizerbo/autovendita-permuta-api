package io.github.kizerbo.autovenditapermutaapi.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "optional_items")
public class OptionalItem {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	
	@Column(length = 100)
	private String description;
	private double price;
	
	/**
	* cascade = CascadeType.ALL per propagare tutte le operazioni (persist, merge, remove, refresh) cioè
    * se elimino un TradeInVehicle elimino anche tutte le immagini associate,
    * se salvo un TradeInVehicle salvo anche tutte le immagini associate, ecc.
    
    * orphanRemoval = true per eliminare automaticamente le immagini che non 
    * sono più associate a nessun TradeInVehicle,
    
    * mappedBy = "OptionalItem" per indicare che la relazione è gestita dalla proprietà "OptionalItem" 
    * nella classe OptionalImage
	
	* OneToMany LAZY di default quindi non serve specificarlo, ma lo metto per chiarezza
	*/
	@OneToMany(mappedBy = "optionalItem", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OptionalImage> optionalImages = new ArrayList<>();
	

	public Long getId() { return id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public List<OptionalImage> getImages() {return optionalImages;}
    
    public void addImage(OptionalImage img) {
		optionalImages.add(img);
		img.setOptionalItem(this);
	}
    
}

