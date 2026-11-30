package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.UbicacionAlmacen;
import com.stratify4.stratify4.service.UbicacionAlmacenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ubicaciones-almacen")
public class UbicacionAlmacenRestController {

    @Autowired
    private UbicacionAlmacenService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UbicacionAlmacen>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listarTodos()));
    }
}
