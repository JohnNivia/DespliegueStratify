package com.stratify4.stratify4.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial_admin")
@Getter
@Setter
public class HistorialAdmin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Integer idHistorial;

    @Column(name = "accion", nullable = false, length = 100)
    private String accion;

    @Column(name = "usuario", nullable = false, length = 100)
    private String usuario = "Admin";

    @Column(name = "afectado", length = 100)
    private String afectado;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();
}