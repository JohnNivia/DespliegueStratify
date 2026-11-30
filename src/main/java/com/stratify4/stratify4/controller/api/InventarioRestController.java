package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.Inventario;
import com.stratify4.stratify4.service.InventarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioRestController {

    @Autowired
    private InventarioService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Inventario>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listarTodos()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Inventario>> buscarPorId(@PathVariable Integer id) {
        return service.buscarPorId(id)
                .map(i -> ResponseEntity.ok(ApiResponse.ok(i)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Inventario>> guardar(@RequestBody Inventario inventario) {
        return ResponseEntity.ok(ApiResponse.ok("Inventario guardado", service.guardar(inventario)));
    }
}
