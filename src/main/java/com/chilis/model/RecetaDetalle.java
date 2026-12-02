package com.chilis.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "receta_detalle")
public class RecetaDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_receta_detalle")
    private Long idRecetaDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_receta", nullable = false)
    private Receta receta;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_insumo", nullable = false)
    private Insumo insumo;

    @Column(name = "cantidad", precision = 12, scale = 2, nullable = false)
    private BigDecimal cantidad;

    public RecetaDetalle() {
    }

    public RecetaDetalle(
            Long idRecetaDetalle,
            Receta receta,
            Insumo insumo,
            BigDecimal cantidad) {
        this.idRecetaDetalle = idRecetaDetalle;
        this.receta = receta;
        this.insumo = insumo;
        this.cantidad = cantidad;
    }

    public Long getIdRecetaDetalle() {
        return idRecetaDetalle;
    }

    public void setIdRecetaDetalle(Long idRecetaDetalle) {
        this.idRecetaDetalle = idRecetaDetalle;
    }

    public Receta getReceta() {
        return receta;
    }

    public void setReceta(Receta receta) {
        this.receta = receta;
    }

    public Insumo getInsumo() {
        return insumo;
    }

    public void setInsumo(Insumo insumo) {
        this.insumo = insumo;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }
}