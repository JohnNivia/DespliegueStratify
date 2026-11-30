package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.dto.UsuarioDTO;
import com.stratify4.stratify4.dto.UsuarioRegistroDTO;
import com.stratify4.stratify4.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioRestController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<List<UsuarioDTO>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(usuarioService.listarTodosDTO()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<UsuarioDTO>> buscarPorId(@PathVariable Integer id) {
        return usuarioService.buscarDTOPorId(id)
                .map(u -> ResponseEntity.ok(ApiResponse.ok(u)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Usuario no encontrado con ID: " + id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<UsuarioDTO>> crearUsuarioAdmin(@RequestBody Map<String, Object> payload) {
        String nombre = (String) payload.get("nombre");
        String apellido = (String) payload.get("apellido");
        String email = (String) payload.get("email");
        String numeroDoc = (String) payload.get("numeroDocumento");
        Integer tipoDocId = payload.get("tipoDocumentoId") != null ? Integer.valueOf(payload.get("tipoDocumentoId").toString()) : 1;
        Integer rolId = payload.get("rolId") != null ? Integer.valueOf(payload.get("rolId").toString()) : 3;
        String password = (String) payload.get("password");

        UsuarioDTO dto = UsuarioDTO.builder()
                .nombre(nombre)
                .apellido(apellido)
                .email(email)
                .numeroDocumento(numeroDoc)
                .tipoDocumentoId(tipoDocId)
                .rolId(rolId)
                .estado(true)
                .build();

        UsuarioDTO creado = usuarioService.crearUsuarioAdmin(dto, password);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Usuario creado exitosamente", creado));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<UsuarioDTO>> actualizarUsuarioAdmin(@PathVariable Integer id,
                                                                         @RequestBody Map<String, Object> payload) {
        String nombre = (String) payload.get("nombre");
        String apellido = (String) payload.get("apellido");
        String numeroDoc = (String) payload.get("numeroDocumento");
        Integer tipoDocId = payload.get("tipoDocumentoId") != null ? Integer.valueOf(payload.get("tipoDocumentoId").toString()) : null;
        Integer rolId = payload.get("rolId") != null ? Integer.valueOf(payload.get("rolId").toString()) : null;
        Boolean estado = payload.get("estado") != null ? Boolean.valueOf(payload.get("estado").toString()) : null;
        String password = (String) payload.get("password");

        UsuarioDTO dto = UsuarioDTO.builder()
                .nombre(nombre)
                .apellido(apellido)
                .numeroDocumento(numeroDoc)
                .tipoDocumentoId(tipoDocId)
                .rolId(rolId)
                .estado(estado)
                .build();

        UsuarioDTO actualizado = usuarioService.actualizarUsuarioAdmin(id, dto, password);
        return ResponseEntity.ok(ApiResponse.ok("Usuario actualizado exitosamente", actualizado));
    }

    @PostMapping("/registro")
    public ResponseEntity<ApiResponse<UsuarioDTO>> registrar(@Valid @RequestBody UsuarioRegistroDTO dto) {
        var usuario = usuarioService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Usuario registrado exitosamente", usuarioService.convertirADTO(usuario)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<String>> cambiarEstado(@PathVariable Integer id,
                                                             @RequestParam Boolean activo) {
        boolean ok = usuarioService.cambiarEstado(id, activo);
        if (ok) {
            return ResponseEntity.ok(ApiResponse.ok("Estado de usuario actualizado a: " + (activo ? "Activo" : "Inactivo"), null));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Usuario no encontrado"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Integer id) {
        usuarioService.eliminar(id);
        return ResponseEntity.ok(ApiResponse.ok("Usuario eliminado exitosamente", null));
    }

    // =========================================================================
    // ENDPOINTS DE PERFIL PERSONAL (ADMIN, PROVEEDOR, USUARIO)
    // =========================================================================

    @GetMapping("/perfil")
    public ResponseEntity<ApiResponse<UsuarioDTO>> obtenerMiPerfil(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return usuarioService.buscarDTOPorEmail(authentication.getName())
                .map(dto -> ResponseEntity.ok(ApiResponse.ok(dto)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error("Perfil no encontrado")));
    }

    @PutMapping("/perfil")
    public ResponseEntity<ApiResponse<UsuarioDTO>> actualizarMiPerfil(@RequestBody Map<String, Object> payload,
                                                                      Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String nombre = (String) payload.get("nombre");
        String apellido = (String) payload.get("apellido");
        String numeroDoc = (String) payload.get("numeroDocumento");
        String password = (String) payload.get("password");

        UsuarioDTO actualizado = usuarioService.actualizarPerfil(authentication.getName(), nombre, apellido, numeroDoc, password);
        return ResponseEntity.ok(ApiResponse.ok("Perfil actualizado correctamente", actualizado));
    }
}
