package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.dto.ProductoDTO;
import com.stratify4.stratify4.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoRestController {

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductoDTO>>> listar(
            @RequestParam(required = false) String buscar,
            @RequestParam(required = false) Boolean activo) {
        List<ProductoDTO> productos;
        if (buscar != null && !buscar.isBlank()) {
            productos = productoService.buscarPorNombreYEstado(buscar, activo);
        } else if (activo != null) {
            productos = productoService.listarPorEstado(activo);
        } else {
            productos = productoService.listarTodosDTO();
        }
        return ResponseEntity.ok(ApiResponse.ok(productos));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDTO>> buscarPorId(@PathVariable Integer id) {
        return productoService.buscarDTOPorId(id)
                .map(p -> ResponseEntity.ok(ApiResponse.ok(p)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Producto no encontrado con ID: " + id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductoDTO>> guardar(@RequestBody ProductoDTO dto,
                                                            Authentication authentication) {
        String username = (authentication != null) ? authentication.getName() : "Sistema";
        ProductoDTO guardado = productoService.guardarDTO(dto, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Producto guardado exitosamente", guardado));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDTO>> actualizar(@PathVariable Integer id,
                                                               @RequestBody ProductoDTO dto,
                                                               Authentication authentication) {
        dto.setIdProducto(id);
        String username = (authentication != null) ? authentication.getName() : "Sistema";
        ProductoDTO actualizado = productoService.guardarDTO(dto, username);
        return ResponseEntity.ok(ApiResponse.ok("Producto actualizado exitosamente", actualizado));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<String>> cambiarEstado(@PathVariable Integer id,
                                                             @RequestParam Boolean activo) {
        boolean ok = productoService.cambiarEstado(id, activo);
        if (ok) {
            return ResponseEntity.ok(ApiResponse.ok("Estado del producto actualizado a: " + (activo ? "Activo" : "Inactivo"), null));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("No se encontró el producto para actualizar su estado"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Integer id) {
        productoService.eliminarFisico(id);
        return ResponseEntity.ok(ApiResponse.ok("Producto eliminado correctamente", null));
    }
}
