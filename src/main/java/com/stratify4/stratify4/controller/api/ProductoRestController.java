package com.stratify4.stratify4.controller.api;

import com.stratify4.stratify4.dto.ApiResponse;
import com.stratify4.stratify4.dto.ProductoDTO;
import com.stratify4.stratify4.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.stratify4.stratify4.service.AuditoriaAdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoRestController {
    @Autowired
    private AuditoriaAdminService auditoria;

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

    @Transactional
    @PostMapping
    public ResponseEntity<ApiResponse<ProductoDTO>> guardar(@RequestBody ProductoDTO dto,
                                                            Authentication authentication) {
        String username = (authentication != null) ? authentication.getName() : "Sistema";
        ProductoDTO guardado = productoService.guardarDTO(dto, username);
        auditoria.registrar("GUARDAR_PRODUCTO", "Producto #" + guardado.getIdProducto() + " " + guardado.getNombreProducto());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Producto guardado exitosamente", guardado));
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductoDTO>> actualizar(@PathVariable Integer id,
                                                               @RequestBody ProductoDTO dto,
                                                               Authentication authentication) {
        dto.setIdProducto(id);
        String username = (authentication != null) ? authentication.getName() : "Sistema";
        var anterior = productoService.buscarDTOPorId(id);
        if (anterior.isEmpty()) return ResponseEntity.notFound().build();
        ProductoDTO actualizado = productoService.guardarDTO(dto, username);
        auditoria.registrar("EDITAR_PRODUCTO", "Producto #" + id + " " + actualizado.getNombreProducto());
        if (!java.util.Objects.equals(anterior.get().getStock(), actualizado.getStock()))
            auditoria.registrar("CAMBIAR_STOCK", "Producto #" + id + ": " + anterior.get().getStock() + " -> " + actualizado.getStock());
        return ResponseEntity.ok(ApiResponse.ok("Producto actualizado exitosamente", actualizado));
    }

    @Transactional
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<String>> cambiarEstado(@PathVariable Integer id,
                                                             @RequestParam Boolean activo) {
        var anterior = productoService.buscarDTOPorId(id);
        boolean ok = productoService.cambiarEstado(id, activo);
        if (ok) {
            if (anterior.isPresent() && !java.util.Objects.equals(anterior.get().getEstado(), activo))
                auditoria.registrar(activo ? "ACTIVAR_PRODUCTO" : "DESACTIVAR_PRODUCTO", "Producto #" + id + " " + anterior.get().getNombreProducto());
            return ResponseEntity.ok(ApiResponse.ok("Estado del producto actualizado a: " + (activo ? "Activo" : "Inactivo"), null));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error("No se encontró el producto para actualizar su estado"));
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> eliminar(@PathVariable Integer id) {
        var anterior = productoService.buscarDTOPorId(id);
        if (anterior.isEmpty()) return ResponseEntity.notFound().build();
        productoService.eliminarFisico(id);
        auditoria.registrar("ELIMINAR_PRODUCTO", "Producto #" + id + " " + anterior.get().getNombreProducto());
        return ResponseEntity.ok(ApiResponse.ok("Producto eliminado correctamente", null));
    }
}
