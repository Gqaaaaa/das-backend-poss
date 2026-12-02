package com.chilis.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chilis.dto.PrediccionRequestDTO;
import com.chilis.dto.PrediccionResponseDTO;
import com.chilis.service.PrediccionService;

@RestController
@RequestMapping("/api/predicciones")
@PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR')")
@CrossOrigin(origins = "http://localhost:4200")
public class PrediccionController {

    private final PrediccionService prediccionService;

    public PrediccionController(PrediccionService prediccionService) {
        this.prediccionService = prediccionService;
    }

    @PostMapping
    public ResponseEntity<PrediccionResponseDTO> obtenerPrediccion(
            @RequestBody PrediccionRequestDTO request) {
        return ResponseEntity.ok(prediccionService.predecirProducto(request));
    }

    @PostMapping("/dia")
    public ResponseEntity<List<PrediccionResponseDTO>> obtenerPrediccionDia(
            @RequestBody PrediccionRequestDTO request) {
        return ResponseEntity.ok(prediccionService.predecirTodaLaCarta(request));
    }
}