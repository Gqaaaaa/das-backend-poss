package com.chilis.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PrediccionResponseDTO(
    String producto,
    LocalDate fecha,
    @JsonProperty("dia_semana") int diaSemana,
    @JsonProperty("cantidad_estimada") int cantidadEstimada
) {}