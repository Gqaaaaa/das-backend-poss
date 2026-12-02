package com.chilis.service;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.chilis.dto.PrediccionRequestDTO;
import com.chilis.dto.PrediccionResponseDTO;

@Service
public class PrediccionService {

    private final RestTemplate restTemplate;
    private final String mlServiceUrl;

    public PrediccionService(@Value("${ml.service.url}") String mlServiceUrl) {
        this.restTemplate = new RestTemplate();
        this.mlServiceUrl = mlServiceUrl;
    }

    public PrediccionResponseDTO predecirProducto(PrediccionRequestDTO request) {
        try {
            return restTemplate.postForObject(
                mlServiceUrl + "/predecir",
                request,
                PrediccionResponseDTO.class
            );
        } catch (RestClientException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo conectar con el servicio de IA: " + e.getMessage()
            );
        }
    }

    public List<PrediccionResponseDTO> predecirTodaLaCarta(PrediccionRequestDTO request) {
        try {
            PrediccionResponseDTO[] respuesta = restTemplate.postForObject(
                mlServiceUrl + "/predecir-dia",
                request,
                PrediccionResponseDTO[].class
            );
            return respuesta != null ? Arrays.asList(respuesta) : List.of();
        } catch (RestClientException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "No se pudo conectar con el servicio de IA: " + e.getMessage()
            );
        }
    }
}