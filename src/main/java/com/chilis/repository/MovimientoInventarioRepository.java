package com.chilis.repository;

import com.chilis.model.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findByInsumo_IdInsumoOrderByFechaMovimientoDesc(Long idInsumo);
}