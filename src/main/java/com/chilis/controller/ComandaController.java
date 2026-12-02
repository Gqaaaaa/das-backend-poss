package com.chilis.controller;

import com.chilis.dto.ComandaSeguimientoDTO;
import com.chilis.model.Comanda;
import com.chilis.service.ComandaService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comandas")
@CrossOrigin(origins = "http://localhost:4200")
public class ComandaController {

    private final ComandaService comandaService;
    private final SimpMessagingTemplate messagingTemplate;

    // Constructor para la inyección de dependencias de Spring (Servicio +
    // WebSocket)
    public ComandaController(ComandaService comandaService, SimpMessagingTemplate messagingTemplate) {
        this.comandaService = comandaService;
        this.messagingTemplate = messagingTemplate;
    }

    // 1. Endpoint para listar todas las comandas (para administración o reportes)
    @GetMapping
    public ResponseEntity<List<Comanda>> listarComandas() {
        List<Comanda> comandas = comandaService.listarTodas();
        return ResponseEntity.ok(comandas);
    }

    // 1.1. Endpoint exclusivo que devuelve solo las comandas activas (excluye
    // LISTO)
    @GetMapping("/cocina")
    public ResponseEntity<List<Comanda>> listarComandasCocina() {
        List<Comanda> comandasActivas = comandaService.listarComandasActivas();
        return ResponseEntity.ok(comandasActivas);
    }

    // Devuelve todas las comandas no pagadas de una mesa específica con su estado
    // de preparación
    @GetMapping("/mesa/{idMesa}/activas")
    public ResponseEntity<List<ComandaSeguimientoDTO>> obtenerComandasActivasPorMesa(@PathVariable Long idMesa) {
        List<ComandaSeguimientoDTO> comandas = comandaService.obtenerComandasActivasPorMesa(idMesa);
        return ResponseEntity.ok(comandas);
    }

    // 2. Endpoint para crear una comanda
    @PostMapping
    public ResponseEntity<Comanda> crearComanda(@RequestBody Comanda comanda) {
        Comanda nuevaComanda = comandaService.guardarComanda(comanda);

        // 🔔 NOTIFICAR EN TIEMPO REAL: Enviar nueva comanda al canal de cocina
        messagingTemplate.convertAndSend("/topic/cocina", nuevaComanda);

        return ResponseEntity.ok(nuevaComanda);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstadoComanda(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String nuevoEstado = body.get("estadoComanda");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usernameCocinero = (auth != null && auth.isAuthenticated())
                ? auth.getName()
                : "sistema_cocina";

        boolean actualizado = comandaService.actualizarEstado(id, nuevoEstado, usernameCocinero);

        if (actualizado) {
            // 🔔 NOTIFICAR EN TIEMPO REAL: Forzamos el tipo con (Object) para evitar la
            // ambigüedad
            messagingTemplate.convertAndSend("/topic/cocina",
                    (Object) Map.of("idComanda", id, "nuevoEstado", nuevoEstado));

            return ResponseEntity.ok(Map.of("mensaje", "Estado actualizado correctamente"));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}