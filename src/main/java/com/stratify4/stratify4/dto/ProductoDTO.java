package com.stratify4.stratify4.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDTO {
    private Integer idProducto;
    private String codigoProducto;
    private String nombreProducto;
    private Double costoUnitario;
    private LocalDate fechaIngreso;
    private LocalDate fechaVencimiento;
    private LocalDate fechaRetiro;
    private Boolean estado;

    // Relaciones descriptivas
    private Integer unidadMedidaId;
    private String unidadMedidaNombre;

    private Integer proveedorId;
    private String proveedorNombre;

    private Integer ubicacionAlmacenId;
    private String ubicacionAlmacenNombre;

    private Integer inventarioId;
    private Integer stock;
}
