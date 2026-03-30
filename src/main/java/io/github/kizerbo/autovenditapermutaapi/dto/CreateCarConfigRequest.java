package io.github.kizerbo.autovenditapermutaapi.dto;

import java.util.List;

import io.github.kizerbo.autovenditapermutaapi.domain.Color;

//
public record CreateCarConfigRequest(
	
	Long carId,
    Color color,
    List<Long> optionalIds

    ){}
