package com.stratify4.stratify4.repository;

import com.stratify4.stratify4.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    Optional<Producto> findByCodigoProducto(String codigoProducto);

    List<Producto> findByEstado(Boolean estado);

    List<Producto> findByProveedor_CorreoProveedor(String correoProveedor);

    List<Producto> findByProveedor_IdProveedor(Integer idProveedor);

    long countByEstado(Boolean estado);

    @Query("SELECT p FROM Producto p WHERE (LOWER(p.nombreProducto) LIKE LOWER(CONCAT('%', :nombre, '%')) OR LOWER(p.codigoProducto) LIKE LOWER(CONCAT('%', :nombre, '%'))) AND (:estado IS NULL OR p.estado = :estado)")
    List<Producto> buscarPorNombreYEstado(@Param("nombre") String nombre, @Param("estado") Boolean estado);

    @Modifying
    @Transactional
    @Query("UPDATE Producto p SET p.estado = :estado WHERE p.idProducto = :id")
    int cambiarEstadoProducto(@Param("id") Integer id, @Param("estado") Boolean estado);
}
