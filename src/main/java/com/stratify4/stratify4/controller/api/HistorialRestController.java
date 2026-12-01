package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.HistorialAdmin;
import com.stratify4.stratify4.entity.HistorialCambios;
import com.stratify4.stratify4.service.HistorialAdminService;
import com.stratify4.stratify4.service.HistorialCambiosService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/historial")
public class HistorialRestController {

    @Autowired
    private HistorialAdminService historialAdminService;

    @Autowired
    private HistorialCambiosService historialCambiosService;

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN', 'ADMINISTRADOR', 'Administrador')")
    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<List<HistorialAdmin>>> listarAdmin() {
        return ResponseEntity.ok(ApiResponse.ok(historialAdminService.listarTodos()));
    }

    @GetMapping("/cambios")
    public ResponseEntity<ApiResponse<List<HistorialCambios>>> listarCambios() {
        return ResponseEntity.ok(ApiResponse.ok(historialCambiosService.listarTodos()));
    }
}
