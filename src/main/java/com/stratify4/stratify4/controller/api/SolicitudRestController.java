package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.dto.SolicitudDTO;
import com.stratify4.stratify4.service.SolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.stratify4.stratify4.service.AuditoriaAdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudRestController {
    @Autowired
    private AuditoriaAdminService auditoria;

    @Autowired
    private SolicitudService solicitudService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SolicitudDTO>>> listar(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        boolean esAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().toUpperCase().contains("ADMIN"));
        boolean esProveedor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().toUpperCase().contains("PROVEEDOR"));

        List<SolicitudDTO> lista;
        if (esAdmin) {
            lista = solicitudService.listarTodosDTO();
        } else if (esProveedor) {
            lista = solicitudService.listarPorProveedorDTO(authentication.getName());
        } else {
            lista = solicitudService.listarPorUsuarioDTO(authentication.getName());
        }

        return ResponseEntity.ok(ApiResponse.ok(lista));
    }

    @Transactional
    @PostMapping
    public ResponseEntity<ApiResponse<SolicitudDTO>> crear(@RequestBody Map<String, Object> payload,
                                                           Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer productoId = Integer.valueOf(payload.get("productoId").toString());
        Integer cantidad = Integer.valueOf(payload.get("cantidad").toString());

        SolicitudDTO dto = solicitudService.crearSolicitud(productoId, cantidad, authentication.getName());
        auditoria.registrar("CREAR_SOLICITUD", "Producto #" + productoId + ", cantidad: " + cantidad);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Solicitud de retiro registrada; pendiente de aprobación", dto));
    }

    @Transactional
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<SolicitudDTO>> actualizarEstado(@PathVariable Integer id,
                                                                      @RequestParam String estado,
                                                                      Authentication authentication) {
        if (authentication == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        boolean esAdmin = authentication.getAuthorities().stream().anyMatch(a -> java.util.Set.of("ROLE_ADMIN", "ROLE_ADMINISTRADOR").contains(a.getAuthority().toUpperCase(java.util.Locale.ROOT)));
        boolean esProveedor = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_PROVEEDOR".equalsIgnoreCase(a.getAuthority()));
        if (!esAdmin && !esProveedor) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        SolicitudDTO actualizada = solicitudService.actualizarEstado(id, estado, authentication.getName(), esAdmin);
        auditoria.registrar("CAMBIAR_ESTADO_SOLICITUD", "Solicitud #" + id + ": " + estado);
        return ResponseEntity.ok(ApiResponse.ok("Solicitud actualizada a: " + estado, actualizada));
    }
}
