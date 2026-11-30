package com.stratify4.stratify4.repository;
import com.stratify4.stratify4.entity.HistorialCambios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HistorialCambiosRepository extends JpaRepository<HistorialCambios, Integer> {
}