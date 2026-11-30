package com.stratify4.stratify4.repository;

import com.stratify4.stratify4.entity.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProveedorRepository extends JpaRepository<Proveedor, Integer> {
    Optional<Proveedor> findByCorreoProveedor(String correoProveedor);
}
