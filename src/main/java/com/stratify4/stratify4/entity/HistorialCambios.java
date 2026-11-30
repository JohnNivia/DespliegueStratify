package com.stratify4.stratify4.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "historial_cambios")
@Getter
@Setter
public class HistorialCambios {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial")
    private Integer idHistorial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(name = "accion", nullable = false, length = 50)
    private String accion;

    @Column(name = "stock_anterior", nullable = false)
    private Integer stockAnterior = 0;

    @Column(name = "cantidad_modificada", nullable = false)
    private Integer cantidadModificada = 0;

    @Column(name = "stock_nuevo", nullable = false)
    private Integer stockNuevo = 0;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora = LocalDateTime.now();
}
