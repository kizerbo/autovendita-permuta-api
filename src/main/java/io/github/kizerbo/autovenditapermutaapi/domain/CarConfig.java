package io.github.kizerbo.autovenditapermutaapi.domain;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "car_config")
public class CarConfig {
	
	@Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	//fetch lazy per evitare di caricare tutto l'utente e 
	//la macchina se non necessario, perché potrebbero essere entità pesanti
	@ManyToOne(optional = false , fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id",nullable = false)
	private User user;
	
	@ManyToOne(optional = false , fetch = FetchType.LAZY)
	@JoinColumn(name = "car_id",nullable = false)
	private Car car;
	
	@Enumerated(EnumType.STRING)
	private Color color;
	
	@ManyToMany
	@JoinTable(
		name = "car_config_optionals",
		joinColumns = @JoinColumn(name = "car_config_id"),
		inverseJoinColumns = @JoinColumn(name = "optional_item_id")
		)
	private List<OptionalItem> optionals;
	
	@Column(nullable=false)
	private double totalPrice;
	
	
	private LocalDateTime createdAt = LocalDateTime.now();

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }

	public User getUser() { return user; }
	public void setUser(User user) { this.user = user; }

	public Car getCar() { return car; }
	public void setCar(Car car) { this.car = car; }

	public Color getColor() { return color; }
	public void setColor(Color color) { this.color = color; }

	public List<OptionalItem> getOptionals() { return optionals; }
	public void setOptionals(List<OptionalItem> optionals) { this.optionals = optionals; }

	public double getTotalPrice() { return totalPrice; }
	public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
	
	public LocalDateTime getCreatedAt() { return createdAt; }
	

}















