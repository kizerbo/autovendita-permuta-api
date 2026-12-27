package io.github.kizerbo.autovenditapermutaapi.dto;

public record CarSummaryDto(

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
    double basePrice
   ) 
{}
