package com.stratify4.stratify4.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioRegistroDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @Pattern(regexp = "\\p{L}(?:[\\p{L} ]*\\p{L})", message = "El nombre solo admite letras y espacios")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
    @Pattern(regexp = "\\p{L}(?:[\\p{L} ]*\\p{L})", message = "El apellido solo admite letras y espacios")
    private String apellido;

    private Integer tipoDocumentoId;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 4, max = 30, message = "El número de documento debe tener entre 4 y 30 caracteres")
    @Pattern(regexp = "[0-9]{4,30}", message = "El documento solo admite números")
    private String numeroDocumento;

    @NotBlank(message = "El correo electrónico es obligatorio")
    @Email(message = "Formato de correo electrónico inválido")
    @Pattern(regexp = "[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?)*\\.[a-zA-Z]{2,}", message = "Introduce un correo con dominio y extensión válidos")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 100, message = "La contraseña debe tener entre 8 y 100 caracteres")
    @Pattern(regexp = "(?s)(?=.*\\p{Lu})(?=.*[\\p{P}\\p{S}]).*", message = "La contraseña debe tener mínimo 8 caracteres, una mayúscula y un carácter especial.")
    private String password;

    @NotBlank(message = "La fecha de nacimiento es obligatoria")
    private String fechaNacimiento;

    // Asignado automáticamente por seguridad al rol "Usuario" (id = 3)
    @Builder.Default
    private Integer rolId = 3;

    private Boolean terminosAceptados;
}
