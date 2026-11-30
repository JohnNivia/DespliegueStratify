package com.stratify4.stratify4.entity;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "proveedor")
@Getter
@Setter
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_proveedor")
    private Integer idProveedor;

    @Column(name = "nit_proveedor", length = 30)
    private String nitProveedor;

    @Column(name = "nombre_proveedor", nullable = false, length = 45)
    private String nombreProveedor;

    @Column(name = "direccion", nullable = false, length = 45)
    private String direccion;

    @Column(name = "correo_proveedor", nullable = false, length = 100)
    private String correoProveedor;

    @Column(name = "telefono", nullable = false, length = 20)
    private String telefono;
}