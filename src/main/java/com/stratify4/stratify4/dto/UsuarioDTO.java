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
public class UsuarioDTO {
    private Integer idUsuario;
    private String nombre;
    private String apellido;
    private String email;
    private String numeroDocumento;
    private LocalDateTime fechaNacimiento;
    private LocalDateTime fechaVencimiento;
    private String autorizacion;
    private Boolean estado;

    private Integer tipoDocumentoId;
    private String tipoDocumentoNombre;

    private Integer rolId;
    private String rolNombre;
}
