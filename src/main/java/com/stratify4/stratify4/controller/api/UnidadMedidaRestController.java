package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.UnidadMedida;
import com.stratify4.stratify4.service.UnidadMedidaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unidades-medida")
public class UnidadMedidaRestController {

    @Autowired
    private UnidadMedidaService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UnidadMedida>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listarTodos()));
    }
}
