package com.stratify4.stratify4.repository;

import com.stratify4.stratify4.entity.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Integer> {
    @Query("SELECT COALESCE(SUM(i.stock), 0) FROM Inventario i")
    Long sumTotalStock();
}
