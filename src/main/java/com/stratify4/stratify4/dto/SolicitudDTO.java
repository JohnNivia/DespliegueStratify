package com.stratify4.stratify4.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudDTO {
    private Integer idSolicitud;
    private Integer cantidad;
    private String estado;
    private LocalDateTime fechaSolicitud;

    private Integer usuarioId;
    private String usuarioNombre;
    private String usuarioEmail;

    private Integer proveedorId;
    private String proveedorNombre;

    private Integer productoId;
    private String productoCodigo;
    private String productoNombre;
}
