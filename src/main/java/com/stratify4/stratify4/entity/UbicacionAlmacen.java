package com.stratify4.stratify4.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ubicacion_almacen")
@Getter
@Setter
public class UbicacionAlmacen {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ubicacion")
    private Integer idUbicacion;

    @Column(name = "lugar_venta", nullable = false, length = 100)
    private String lugarVenta;

    @Column(name = "direccion", nullable = false, length = 100)
    private String direccion;

    @Column(name = "local", nullable = false, length = 100)
    private String local;

    @Column(name = "estado", nullable = false, length = 100)
    private String estado;
}