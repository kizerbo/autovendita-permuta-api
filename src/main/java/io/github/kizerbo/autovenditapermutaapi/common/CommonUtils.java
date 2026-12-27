package io.github.kizerbo.autovenditapermutaapi.common;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Component;

import io.github.kizerbo.autovenditapermutaapi.domain.Car;
import io.github.kizerbo.autovenditapermutaapi.domain.CarImage;
import io.github.kizerbo.autovenditapermutaapi.repository.port.StoragePort;

@Component
public class CommonUtils {
	
	private final StoragePort storage;
	
	public CommonUtils(StoragePort storage) {
		this.storage = storage;
	}
	
	//metodo per recuperare Url della prima immagine della macchina
	public String firstImage(Car car) {
	    if (car == null) return null;

	    List<CarImage> images = car.getCarImages();
	    if (images == null || images.isEmpty()) return null;

	    CarImage first = images.iterator().next(); // prende un elemento dal Set
	    if (first == null) return null;

	    String storageKey = first.getStoragekey();
	    if (storageKey == null || storageKey.isBlank()) return null;

	    return storage.publicUrl(storageKey);
	}
	
	

	//metodo per creare l'etichetta della macchina
	public String label(Car car) {
	    String year = car.getYear() == 0 ? "" : " " + car.getYear();
	    String fuel = (car.getFuel() == null || car.getFuel().isBlank())
	            ? ""
	            : " " + car.getFuel();

	    return car.getBrand() + " " + car.getModel() + year + fuel;
	}
	
	public BigDecimal calculateMinimumDeposit(BigDecimal finalPrice) {

	    if (finalPrice == null) {
	        throw new IllegalArgumentException(
	                "Prezzo finale mancante"
	        );
	    }

	    return finalPrice.multiply(
	            new BigDecimal("0.20")
	    );
	}
}
