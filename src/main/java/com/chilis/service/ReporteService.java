package com.chilis.service;

import com.chilis.model.Comanda;
import com.chilis.model.DetalleComanda;
import com.chilis.repository.ComandaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReporteService {

    private final ComandaRepository comandaRepository;

    public ReporteService(ComandaRepository comandaRepository) {
        this.comandaRepository = comandaRepository;
    }

    public Map<String, Object> obtenerVentasPorFecha(String fechaStr) {
        LocalDate fecha = LocalDate.parse(fechaStr);

        List<Comanda> detalleVentas = comandaRepository.listarVentasPorFecha(fecha);

        BigDecimal totalRecaudado = BigDecimal.ZERO;

        for (Comanda comanda : detalleVentas) {
            BigDecimal totalCalculado = resolverTotalComanda(comanda);
            comanda.setTotalComanda(totalCalculado);

            String estado = comanda.getEstadoComanda() != null
                    ? comanda.getEstadoComanda().trim().toUpperCase()
                    : "";

            if ("PAGADO".equals(estado) || "PAGADA".equals(estado)) {
                totalRecaudado = totalRecaudado.add(totalCalculado);
            }
        }

        Map<String, Object> reporte = new HashMap<>();
        reporte.put("fecha", fecha);
        reporte.put("totalVentas", totalRecaudado);
        reporte.put("detalleComandas", detalleVentas);

        return reporte;
    }

    private BigDecimal resolverTotalComanda(Comanda comanda) {
        if (comanda.getTotalComanda() != null && comanda.getTotalComanda().compareTo(BigDecimal.ZERO) > 0) {
            return comanda.getTotalComanda();
        }

        List<DetalleComanda> detalles = comanda.getDetalles();
        if (detalles == null || detalles.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal suma = BigDecimal.ZERO;
        for (DetalleComanda det : detalles) {
            int cantidad = det.getCantidad() != null ? det.getCantidad() : 0;
            BigDecimal precio = obtenerPrecioUnitario(det);
            suma = suma.add(precio.multiply(BigDecimal.valueOf(cantidad)));
        }
        return suma;
    }

    private BigDecimal obtenerPrecioUnitario(DetalleComanda det) {
        if (det == null) {
            return BigDecimal.ZERO;
        }
        // Si DetalleComanda tiene precioUnitario o precio, úsalo; si no, toma el precio
        // del Producto
        try {
            var metodoPrecioUnitario = det.getClass().getMethod("getPrecioUnitario");
            Object val = metodoPrecioUnitario.invoke(det);
            if (val instanceof BigDecimal bd && bd.compareTo(BigDecimal.ZERO) > 0) {
                return bd;
            }
        } catch (Exception ignored) {
        }

        try {
            var metodoPrecio = det.getClass().getMethod("getPrecio");
            Object val = metodoPrecio.invoke(det);
            if (val instanceof BigDecimal bd && bd.compareTo(BigDecimal.ZERO) > 0) {
                return bd;
            }
        } catch (Exception ignored) {
        }

        try {
            var metodoProducto = det.getClass().getMethod("getProducto");
            Object producto = metodoProducto.invoke(det);
            if (producto != null) {
                var metodoPrecioProd = producto.getClass().getMethod("getPrecio");
                Object val = metodoPrecioProd.invoke(producto);
                if (val instanceof BigDecimal bd) {
                    return bd;
                }
            }
        } catch (Exception ignored) {
        }

        return BigDecimal.ZERO;
    }
}