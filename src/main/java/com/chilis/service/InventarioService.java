package com.chilis.service;

import com.chilis.dto.MovimientoInventarioDTO;
import com.chilis.model.Insumo;
import com.chilis.model.MovimientoInventario;
import com.chilis.model.Receta;
import com.chilis.model.RecetaDetalle;
import com.chilis.model.Usuario;
import com.chilis.repository.InsumoRepository;
import com.chilis.repository.MovimientoInventarioRepository;
import com.chilis.repository.RecetaDetalleRepository;
import com.chilis.repository.RecetaRepository;
import com.chilis.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventarioService {

        private final InsumoRepository insumoRepository;
        private final RecetaRepository recetaRepository;
        private final RecetaDetalleRepository recetaDetalleRepository;
        private final MovimientoInventarioRepository movimientoInventarioRepository;
        private final UsuarioRepository usuarioRepository;

        public InventarioService(
                        InsumoRepository insumoRepository,
                        RecetaRepository recetaRepository,
                        RecetaDetalleRepository recetaDetalleRepository,
                        MovimientoInventarioRepository movimientoInventarioRepository,
                        UsuarioRepository usuarioRepository) {
                this.insumoRepository = insumoRepository;
                this.recetaRepository = recetaRepository;
                this.recetaDetalleRepository = recetaDetalleRepository;
                this.movimientoInventarioRepository = movimientoInventarioRepository;
                this.usuarioRepository = usuarioRepository;
        }

        @Transactional
        public void descontarStockPorPreparacion(Long idProducto, int cantidadPedida, String usernameCocinero) {
                if (cantidadPedida <= 0) {
                        throw new IllegalArgumentException("La cantidad pedida debe ser mayor a cero.");
                }

                Receta receta = recetaRepository.findByProducto_IdProducto(idProducto)
                                .orElseThrow(() -> new IllegalStateException(
                                                "El producto con ID " + idProducto
                                                                + " no tiene una receta configurada."));

                List<RecetaDetalle> detallesReceta = recetaDetalleRepository
                                .findByReceta_IdReceta(receta.getIdReceta());
                if (detallesReceta.isEmpty()) {
                        throw new IllegalStateException(
                                        "La receta del producto con ID " + idProducto + " no tiene insumos asignados.");
                }

                Usuario usuario = usuarioRepository.findByUsuario(usernameCocinero)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Usuario cocinero no encontrado: " + usernameCocinero));

                for (RecetaDetalle detalle : detallesReceta) {
                        Insumo insumo = insumoRepository.findByIdForUpdate(detalle.getInsumo().getIdInsumo())
                                        .orElseThrow(() -> new IllegalArgumentException(
                                                        "Insumo no encontrado con ID: "
                                                                        + detalle.getInsumo().getIdInsumo()));

                        BigDecimal cantidadPorUnidad = detalle.getCantidad() != null ? detalle.getCantidad()
                                        : BigDecimal.ZERO;
                        BigDecimal cantidadADescontar = cantidadPorUnidad.multiply(BigDecimal.valueOf(cantidadPedida));

                        BigDecimal stockAnterior = insumo.getStockActual() != null ? insumo.getStockActual()
                                        : BigDecimal.ZERO;
                        BigDecimal stockNuevo = stockAnterior.subtract(cantidadADescontar);

                        if (stockNuevo.compareTo(BigDecimal.ZERO) < 0) {
                                throw new IllegalStateException(
                                                "Stock insuficiente para el insumo '" + insumo.getNombre()
                                                                + "'. Disponible: " + stockAnterior + " "
                                                                + insumo.getUnidadMedida()
                                                                + ", requerido: " + cantidadADescontar + " "
                                                                + insumo.getUnidadMedida() + ".");
                        }

                        insumo.setStockActual(stockNuevo);
                        insumoRepository.save(insumo);

                        MovimientoInventario movimiento = new MovimientoInventario();
                        movimiento.setInsumo(insumo);
                        movimiento.setUsuario(usuario);
                        movimiento.setTipoMovimiento("SALIDA");
                        movimiento.setCantidad(cantidadADescontar);
                        movimiento.setStockAnterior(stockAnterior);
                        movimiento.setStockNuevo(stockNuevo);
                        movimiento.setMotivo(
                                        "Descuento automático al cocinar producto ID " + idProducto + " (cantidad: "
                                                        + cantidadPedida + ")");
                        movimiento.setFechaMovimiento(LocalDateTime.now());
                        movimientoInventarioRepository.save(movimiento);
                }
        }

        @Transactional
        public Insumo registrarEntradaStock(Long idInsumo, BigDecimal cantidadEntrada, String motivo, String username) {
                if (cantidadEntrada == null || cantidadEntrada.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException("La cantidad de entrada debe ser mayor a cero.");
                }

                Insumo insumo = insumoRepository.findByIdForUpdate(idInsumo)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Insumo no encontrado con ID: " + idInsumo));

                Usuario usuario = usuarioRepository.findByUsuario(username)
                                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));

                BigDecimal stockAnterior = insumo.getStockActual() != null ? insumo.getStockActual() : BigDecimal.ZERO;
                BigDecimal stockNuevo = stockAnterior.add(cantidadEntrada);

                insumo.setStockActual(stockNuevo);
                insumoRepository.save(insumo);

                MovimientoInventario movimiento = new MovimientoInventario();
                movimiento.setInsumo(insumo);
                movimiento.setUsuario(usuario);
                movimiento.setTipoMovimiento("ENTRADA");
                movimiento.setCantidad(cantidadEntrada);
                movimiento.setStockAnterior(stockAnterior);
                movimiento.setStockNuevo(stockNuevo);
                movimiento.setMotivo(
                                (motivo != null && !motivo.isBlank())
                                                ? motivo.trim()
                                                : "Reposición de stock desde módulo de inventario");
                movimiento.setFechaMovimiento(LocalDateTime.now());
                movimientoInventarioRepository.save(movimiento);

                return insumo;
        }

        @Transactional
        public Insumo registrarMermaStock(Long idInsumo, BigDecimal cantidadMerma, String motivo, String username) {
                if (cantidadMerma == null || cantidadMerma.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException("La cantidad de merma debe ser mayor a cero.");
                }

                Insumo insumo = insumoRepository.findByIdForUpdate(idInsumo)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Insumo no encontrado con ID: " + idInsumo));

                Usuario usuario = usuarioRepository.findByUsuario(username)
                                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + username));

                BigDecimal stockAnterior = insumo.getStockActual() != null ? insumo.getStockActual() : BigDecimal.ZERO;
                BigDecimal stockNuevo = stockAnterior.subtract(cantidadMerma);

                if (stockNuevo.compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalStateException(
                                        "Stock insuficiente para registrar la merma del insumo '" + insumo.getNombre()
                                                        + "'. Disponible: " + stockAnterior + " "
                                                        + insumo.getUnidadMedida()
                                                        + ", solicitado: " + cantidadMerma + " "
                                                        + insumo.getUnidadMedida() + ".");
                }

                insumo.setStockActual(stockNuevo);
                insumoRepository.save(insumo);

                MovimientoInventario movimiento = new MovimientoInventario();
                movimiento.setInsumo(insumo);
                movimiento.setUsuario(usuario);
                movimiento.setTipoMovimiento("MERMA");
                movimiento.setCantidad(cantidadMerma);
                movimiento.setStockAnterior(stockAnterior);
                movimiento.setStockNuevo(stockNuevo);
                movimiento.setMotivo(
                                (motivo != null && !motivo.isBlank())
                                                ? motivo.trim()
                                                : "Registro de merma / pérdida en cocina");
                movimiento.setFechaMovimiento(LocalDateTime.now());
                movimientoInventarioRepository.save(movimiento);

                return insumo;
        }

        @Transactional(readOnly = true)
        public List<Insumo> listarInsumosActivos() {
                return insumoRepository.findByActivoTrue();
        }

        @Transactional(readOnly = true)
        public List<MovimientoInventarioDTO> listarMovimientosPorInsumo(Long idInsumo) {
                return movimientoInventarioRepository.findByInsumo_IdInsumoOrderByFechaMovimientoDesc(idInsumo)
                                .stream()
                                .map(m -> new MovimientoInventarioDTO(
                                                m.getIdMovimiento(),
                                                m.getInsumo() != null ? m.getInsumo().getIdInsumo() : null,
                                                m.getInsumo() != null ? m.getInsumo().getNombre() : null,
                                                m.getUsuario() != null ? m.getUsuario().getUsuario() : null,
                                                m.getTipoMovimiento(),
                                                m.getCantidad(),
                                                m.getStockAnterior(),
                                                m.getStockNuevo(),
                                                m.getMotivo(),
                                                m.getFechaMovimiento()))
                                .collect(Collectors.toList());
        }
}