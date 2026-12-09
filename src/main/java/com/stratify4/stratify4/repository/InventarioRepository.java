package com.stratify4.stratify4.repository;

import com.stratify4.stratify4.entity.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Integer> {
    @org.springframework.data.jpa.repository.Modifying
    @Query("update Inventario i set i.stock = i.stock - :cantidad, i.fechaActualizacion = :fecha where i.idInventario = :id and i.stock >= :cantidad")
    int descontarSiDisponible(@org.springframework.data.repository.query.Param("id") Integer id,
                             @org.springframework.data.repository.query.Param("cantidad") Integer cantidad,
                             @org.springframework.data.repository.query.Param("fecha") java.time.LocalDateTime fecha);
    @Query("SELECT COALESCE(SUM(i.stock), 0) FROM Inventario i")
    Long sumTotalStock();
}
