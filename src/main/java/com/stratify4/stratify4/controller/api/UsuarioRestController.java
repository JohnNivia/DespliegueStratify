package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.dto.UsuarioDTO;
import com.stratify4.stratify4.dto.UsuarioRegistroDTO;
import com.stratify4.stratify4.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.stratify4.stratify4.service.AuditoriaAdminService;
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
    private AuditoriaAdminService auditoria;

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

    @Transactional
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
        auditoria.registrar("CREAR_USUARIO", "Usuario #" + creado.getIdUsuario() + " " + creado.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Usuario creado exitosamente", creado));
    }

    @Transactional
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

        UsuarioDTO anterior = usuarioService.buscarDTOPorId(id).orElseThrow();
        UsuarioDTO actualizado = usuarioService.actualizarUsuarioAdmin(id, dto, password);
        String objetivo = "Usuario #" + id + " " + actualizado.getEmail();
        auditoria.registrar("EDITAR_USUARIO", objetivo);
        if (!java.util.Objects.equals(anterior.getRolId(), actualizado.getRolId()))
            auditoria.registrar("CAMBIAR_ROL", "Usuario #" + id + ": " + anterior.getRolNombre() + " -> " + actualizado.getRolNombre());
        if (!java.util.Objects.equals(anterior.getEstado(), actualizado.getEstado()))
            auditoria.registrar(Boolean.TRUE.equals(actualizado.getEstado()) ? "ACTIVAR_USUARIO" : "DESACTIVAR_USUARIO", objetivo);
        return ResponseEntity.ok(ApiResponse.ok("Usuario actualizado exitosamente", actualizado));
    }

    @Transactional
    @PostMapping("/registro")
    public ResponseEntity<ApiResponse<UsuarioDTO>> registrar(@Valid @RequestBody UsuarioRegistroDTO dto) {
        var usuario = usuarioService.registrar(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Usuario registrado exitosamente", usuarioService.convertirADTO(usuario)));
    }

    @Transactional
    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<String>> cambiarEstado(@PathVariable Integer id,
                                                             @RequestParam Boolean activo) {
        var anterior = usuarioService.buscarDTOPorId(id);
        boolean ok = usuarioService.cambiarEstado(id, activo);
        if (ok) {
            if (anterior.isPresent() && !java.util.Objects.equals(anterior.get().getEstado(), activo))
                auditoria.registrar(activo ? "ACTIVAR_USUARIO" : "DESACTIVAR_USUARIO", "Usuario #" + id + " " + anterior.get().getEmail());
            return ResponseEntity.ok(ApiResponse.ok("Estado de usuario actualizado a: " + (activo ? "Activo" : "Inactivo"), null));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("Usuario no encontrado"));
    }

    @Transactional
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Integer id) {
        var anterior = usuarioService.buscarDTOPorId(id);
        if (anterior.isEmpty()) return ResponseEntity.notFound().build();
        usuarioService.eliminar(id);
        auditoria.registrar("ELIMINAR_USUARIO", "Usuario #" + id + " " + anterior.get().getEmail());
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

    @Transactional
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

        UsuarioDTO actualizado = usuarioService.actualizarPerfil(authentication.getName(), nombre, apellido, numeroDoc, password,
                (String) payload.get("passwordActual"), (String) payload.get("confirmarPassword"));
        auditoria.registrar("EDITAR_PERFIL", "Usuario #" + actualizado.getIdUsuario());
        return ResponseEntity.ok(ApiResponse.ok("Perfil actualizado correctamente", actualizado));
    }
}
