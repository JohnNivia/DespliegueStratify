package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.dto.SolicitudDTO;
import com.stratify4.stratify4.service.SolicitudService;
import org.springframework.beans.factory.annotation.Autowired;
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

    @PostMapping
    public ResponseEntity<ApiResponse<SolicitudDTO>> crear(@RequestBody Map<String, Object> payload,
                                                           Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer productoId = Integer.valueOf(payload.get("productoId").toString());
        Integer cantidad = Integer.valueOf(payload.get("cantidad").toString());

        SolicitudDTO dto = solicitudService.crearSolicitud(productoId, cantidad, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Solicitud de reabastecimiento creada exitosamente", dto));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<SolicitudDTO>> actualizarEstado(@PathVariable Integer id,
                                                                      @RequestParam String estado,
                                                                      Authentication authentication) {
        String email = (authentication != null) ? authentication.getName() : "Sistema";
        SolicitudDTO actualizada = solicitudService.actualizarEstado(id, estado, email);
        return ResponseEntity.ok(ApiResponse.ok("Solicitud actualizada a: " + estado, actualizada));
    }
}
