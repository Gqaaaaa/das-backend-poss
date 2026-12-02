package com.chilis.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PrediccionRequestDTO(
    String producto,
    LocalDate fecha,
    @JsonProperty("es_festivo") boolean esFestivo,
    @JsonProperty("evento_local") boolean eventoLocal,
    @JsonProperty("reservas_previas") int reservasPrevias
) {}