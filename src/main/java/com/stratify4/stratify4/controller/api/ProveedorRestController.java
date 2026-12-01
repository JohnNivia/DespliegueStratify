package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.Proveedor;
import com.stratify4.stratify4.service.ProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.stratify4.stratify4.service.AuditoriaAdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorRestController {
    @Autowired
    private AuditoriaAdminService auditoria;

    @Autowired
    private ProveedorService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Proveedor>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listarTodos()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Proveedor>> buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id)
                .map(p -> ResponseEntity.ok(ApiResponse.ok(p)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Transactional
    @PostMapping
    public ResponseEntity<ApiResponse<Proveedor>> guardar(@RequestBody Proveedor proveedor) {
        boolean nuevo = proveedor.getIdProveedor() == null;
        Proveedor guardado = service.guardar(proveedor);
        auditoria.registrar(nuevo ? "CREAR_PROVEEDOR" : "EDITAR_PROVEEDOR", "Proveedor #" + guardado.getIdProveedor() + " " + guardado.getNombreProveedor());
        return ResponseEntity.ok(ApiResponse.ok("Proveedor guardado exitosamente", guardado));
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Integer id) {
        var anterior = service.buscarPorId(id);
        if (anterior.isEmpty()) return ResponseEntity.notFound().build();
        service.eliminar(id);
        auditoria.registrar("ELIMINAR_PROVEEDOR", "Proveedor #" + id + " " + anterior.get().getNombreProveedor());
        return ResponseEntity.ok(ApiResponse.ok("Proveedor eliminado", null));
    }
}
