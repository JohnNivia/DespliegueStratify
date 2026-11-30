package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.entity.Rol;
import com.stratify4.stratify4.service.RolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolRestController {

    @Autowired
    private RolService service;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Rol>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok(service.listarTodos()));
    }
}
