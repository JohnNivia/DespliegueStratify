package com.stratify4.stratify4.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Entity
@Table(name = "unidad_medida")
@Getter
@Setter
public class UnidadMedida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unidad_medida")
    private Integer idUnidadMedida;

    @Column(name = "descripcion_unidad_medida", nullable = false, length = 245)
    private String descripcionUnidadMedida;
}