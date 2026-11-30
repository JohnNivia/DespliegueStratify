package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.TipoDocumento;
import com.stratify4.stratify4.service.TipoDocumentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-documento")
public class TipoDocumentoRestController {

    @Autowired
    private TipoDocumentoService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TipoDocumento>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listarTodos()));
    }
}
