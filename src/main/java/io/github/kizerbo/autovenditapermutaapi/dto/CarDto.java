package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;
import java.util.Set;

import io.github.kizerbo.autovenditapermutaapi.domain.CarImage;
import io.github.kizerbo.autovenditapermutaapi.domain.Color;
import io.github.kizerbo.autovenditapermutaapi.domain.OptionalItem;


// Data Transfer Object (DTO) for Car entity
public record CarDto(
		
	Long id,
	String brand,
	String model,
	String info,
	int year,
	String engine,
	String fuel,
	String gearbox,
	String traction,
	String category,
	double powerCv,
	double powerKwh,
	double maxSpeed,
	double expectedConsumption,
	double height,
	double width,
	double length,
	double weightKg,
	double trunkLiters,
	double tankLiters,
	double wheelInches,
	double basePrice,
	List<CarImage> images,
	Color color,
	Set<OptionalItem> optionals
	        
) {}
