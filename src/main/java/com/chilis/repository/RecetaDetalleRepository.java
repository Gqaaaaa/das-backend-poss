package com.chilis.repository;

import com.chilis.model.RecetaDetalle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecetaDetalleRepository extends JpaRepository<RecetaDetalle, Long> {

    List<RecetaDetalle> findByReceta_IdReceta(Long idReceta);
}