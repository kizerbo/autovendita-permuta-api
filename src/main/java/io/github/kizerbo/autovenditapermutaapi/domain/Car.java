package io.github.kizerbo.autovenditapermutaapi.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;




@Entity
@Table(name = "cars")
public class Car {
  
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String brand;
  private String model;
  private String info;
  
  // Year of the vehicle (e.g. 2022). 0 means unknown.
  private int year;

  // ex enum -> stringhe per MVP
  private String engine;    // termico, ibrido, elettrico
  private String fuel;      // benzina, diesel, gpl...
  private String gearbox;   // manuale, automatico
  private String traction;  // anteriore, posteriore, 4x4
  private String category;  // premium, km0, base

  private double powerCv;
  private double powerKwh;

  private double maxSpeed;
  private double expectedConsumption; // km/l o l/100km (decidi una)

  private double height; //Altezza
  
  private double width; //Larghezza
  private double length; 

  private double weightKg; // Peso
  private double trunkLiters; // Capacità bagagliaio in litri
  private double tankLiters; // Capacità serbatoio in litri
  private double wheelInches; // Dimensione cerchi in pollici

  private double basePrice;

 
  @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("createdAt ASC") // ordina le immagini per data di creazione, dalla più vecchia alla più recente (oppure DESC per ordine inverso) set non ordinato
  private List<CarImage> carImages = new ArrayList<>();
  
  @ElementCollection
  @CollectionTable(name = "car_colors", joinColumns = @JoinColumn(name = "car_id"))
  @Column(name = "color")
  private List<Color> colors = new ArrayList<>();

  // unidirezionale: da Car a OptionalItem, non serve mappare l'associazione inversa in OptionalItem
  @ManyToMany(fetch = FetchType.LAZY)
  @JoinTable(
      name = "car_optionals",
      joinColumns = @JoinColumn(name = "car_id"),
      inverseJoinColumns = @JoinColumn(name = "optional_id")
  )
  private Set<OptionalItem> optionals = new HashSet<>();

  public Long getId() {return id;}

  public String getBrand() { return brand; }
  public void setBrand(String brand) { this.brand = brand; }

  public String getModel() { return model; }
  public void setModel(String model) { this.model = model; }

  public int getYear() { return year; }
  public void setYear(int year) { this.year = year; }

  public String getInfo() { return info; }
  public void setInfo(String info) { this.info = info; }

  public String getEngine() { return engine; }
  public void setEngine(String engine) { this.engine = engine; }

  public String getFuel() { return fuel; }
  public void setFuel(String fuel) { this.fuel = fuel; }

  public String getGearbox() { return gearbox; }
  public void setGearbox(String gearbox) { this.gearbox = gearbox; }

  public String getTraction() { return traction; }
  public void setTraction(String traction) { this.traction = traction; }

  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }

  public double getPowerCv() { return powerCv; }
  public void setPowerCv(double powerCv) { this.powerCv = powerCv; }

  public double getPowerKwh() { return powerKwh; }
  public void setPowerKwh(double powerKwh) { this.powerKwh = powerKwh; }

  public double getMaxSpeed() { return maxSpeed; }
  public void setMaxSpeed(double maxSpeed) { this.maxSpeed = maxSpeed; }

  public double getExpectedConsumption() { return expectedConsumption; }
  public void setExpectedConsumption(double expectedConsumption) { this.expectedConsumption = expectedConsumption; }

  public double getHeight() { return height; }
  public void setHeight(double height) { this.height = height; }

  public double getWidth() { return width; }
  public void setWidth(double width) { this.width = width; }

  public double getLength() { return length; }
  public void setLength(double length) { this.length = length; }

  public double getWeightKg() { return weightKg; }
  public void setWeightKg(double weightKg) { this.weightKg = weightKg; }

  public double getTrunkLiters() { return trunkLiters; }
  public void setTrunkLiters(double trunkLiters) { this.trunkLiters = trunkLiters; }

  public double getTankLiters() { return tankLiters; }
  public void setTankLiters(double tankLiters) { this.tankLiters = tankLiters; }

  public double getWheelInches() { return wheelInches; }
  public void setWheelInches(double wheelInches) { this.wheelInches = wheelInches; }

  public double getBasePrice() { return basePrice; }
  public void setBasePrice(double basePrice) { this.basePrice = basePrice; }


  public List<Color> getColors() { return colors; }
  public void setAllColors(List<Color> colors) { this.colors = colors; }
  
  public List<CarImage> getCarImages() { return carImages; }
 
  public void addCarImage(CarImage carImage) {
	  carImage.setCar(this); // imposta la relazione bidirezionale
	  carImages.add(carImage);
	  }

  public Set<OptionalItem> getOptionals() { return optionals; }
  public void addOptional(OptionalItem optional) { optionals.add(optional);}



}

