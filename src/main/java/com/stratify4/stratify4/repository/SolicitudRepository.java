package com.stratify4.stratify4.repository;

import com.stratify4.stratify4.entity.Solicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitudRepository extends JpaRepository<Solicitud, Integer> {
    List<Solicitud> findByUsuario_EmailOrderByFechaSolicitudDesc(String email);
    List<Solicitud> findByProveedor_CorreoProveedorOrderByFechaSolicitudDesc(String email);
    List<Solicitud> findByEstadoOrderByFechaSolicitudDesc(String estado);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select s from Solicitud s where s.idSolicitud = :id")
    java.util.Optional<Solicitud> bloquearPorId(@org.springframework.data.repository.query.Param("id") Integer id);
    long countByEstado(String estado);
}
