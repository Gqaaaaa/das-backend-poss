package com.chilis.controller;

import com.chilis.dto.MovimientoInventarioDTO;
import com.chilis.model.Insumo;
import com.chilis.service.InventarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventario")
@CrossOrigin(origins = "http://localhost:4200")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @GetMapping("/insumos")
    @PreAuthorize("hasAnyRole('ADMIN', 'COCINA')")
    public ResponseEntity<List<Insumo>> listarInsumos() {
        return ResponseEntity.ok(inventarioService.listarInsumosActivos());
    }

    @PostMapping("/insumos/{idInsumo}/entrada")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registrarEntrada(
            @PathVariable Long idInsumo,
            @RequestBody Map<String, Object> body) {
        try {
            if (body.get("cantidad") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "La cantidad es obligatoria."));
            }
            BigDecimal cantidad = new BigDecimal(body.get("cantidad").toString());
            String motivo = body.get("motivo") != null ? body.get("motivo").toString() : null;

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = (auth != null && auth.isAuthenticated()) ? auth.getName() : "admin";

            Insumo actualizado = inventarioService.registrarEntradaStock(idInsumo, cantidad, motivo, username);
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/insumos/{idInsumo}/merma")
    @PreAuthorize("hasAnyRole('ADMIN', 'COCINA')")
    public ResponseEntity<?> registrarMerma(
            @PathVariable Long idInsumo,
            @RequestBody Map<String, Object> body) {
        try {
            if (body.get("cantidad") == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "La cantidad es obligatoria."));
            }
            BigDecimal cantidad = new BigDecimal(body.get("cantidad").toString());
            String motivo = body.get("motivo") != null ? body.get("motivo").toString() : null;

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = (auth != null && auth.isAuthenticated()) ? auth.getName() : "cocina";

            Insumo actualizado = inventarioService.registrarMermaStock(idInsumo, cantidad, motivo, username);
            return ResponseEntity.ok(actualizado);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/insumos/{idInsumo}/movimientos")
    @PreAuthorize("hasAnyRole('ADMIN', 'COCINA')")
    public ResponseEntity<List<MovimientoInventarioDTO>> listarMovimientos(@PathVariable Long idInsumo) {
        return ResponseEntity.ok(inventarioService.listarMovimientosPorInsumo(idInsumo));
    }
}