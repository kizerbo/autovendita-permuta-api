package io.github.kizerbo.autovenditapermutaapi.dto;

public record PickupLocationListItemDto(
	Long PickupLocationId,
	String city,
	String address
	) {}
