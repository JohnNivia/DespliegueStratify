package com.stratify4.stratify4.service;

import com.stratify4.stratify4.dto.ProductoDTO;
import com.stratify4.stratify4.entity.*;
import com.stratify4.stratify4.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UnidadMedidaRepository unidadMedidaRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private UbicacionAlmacenRepository ubicacionAlmacenRepository;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private HistorialCambiosRepository historialCambiosRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> listarTodosDTO() {
        return productoRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorId(Integer id) {
        return productoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<ProductoDTO> buscarDTOPorId(Integer id) {
        return productoRepository.findById(id).map(this::convertirADTO);
    }

    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorCodigo(String codigo) {
        return productoRepository.findByCodigoProducto(codigo);
    }

    @Transactional(readOnly = true)
    public Optional<ProductoDTO> buscarDTOPorCodigo(String codigo) {
        return productoRepository.findByCodigoProducto(codigo).map(this::convertirADTO);
    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> listarPorEstado(Boolean estado) {
        return productoRepository.findByEstado(estado).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> buscarPorNombreYEstado(String nombre, Boolean estado) {
        return productoRepository.buscarPorNombreYEstado(nombre, estado).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductoDTO> listarPorProveedor(String correoProveedor) {
        return productoRepository.findByProveedor_CorreoProveedor(correoProveedor).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductoDTO guardarDTO(ProductoDTO dto, String usernameEjecutor) {
        Producto p;
        int stockAnterior = 0;
        boolean esNuevo = (dto.getIdProducto() == null);

        if (!esNuevo) {
            p = productoRepository.findById(dto.getIdProducto())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + dto.getIdProducto()));
            if (p.getInventario() != null && p.getInventario().getStock() != null) {
                stockAnterior = p.getInventario().getStock();
            }
        } else {
            p = new Producto();
            p.setFechaIngreso(dto.getFechaIngreso() != null ? dto.getFechaIngreso() : LocalDate.now());
        }

        p.setCodigoProducto(dto.getCodigoProducto().trim().toUpperCase());
        p.setNombreProducto(dto.getNombreProducto().trim());
        p.setCostoUnitario(dto.getCostoUnitario() != null ? dto.getCostoUnitario() : 0.0);
        p.setFechaVencimiento(dto.getFechaVencimiento());
        p.setFechaRetiro(dto.getFechaRetiro());
        p.setEstado(dto.getEstado() != null ? dto.getEstado() : true);

        // Relaciones
        if (dto.getUnidadMedidaId() != null) {
            unidadMedidaRepository.findById(dto.getUnidadMedidaId()).ifPresent(p::setUnidadMedida);
        }
        if (dto.getProveedorId() != null) {
            proveedorRepository.findById(dto.getProveedorId()).ifPresent(p::setProveedor);
        }
        if (dto.getUbicacionAlmacenId() != null) {
            ubicacionAlmacenRepository.findById(dto.getUbicacionAlmacenId()).ifPresent(p::setUbicacionAlmacen);
        }

        // Gestión de Inventario
        Inventario inv = p.getInventario();
        if (inv == null) {
            inv = new Inventario();
            inv.setStock(dto.getStock() != null ? dto.getStock() : 0);
            inv.setFechaActualizacion(LocalDateTime.now());
            inv = inventarioRepository.save(inv);
            p.setInventario(inv);
        } else {
            if (dto.getStock() != null) {
                inv.setStock(dto.getStock());
                inv.setFechaActualizacion(LocalDateTime.now());
                inventarioRepository.save(inv);
            }
        }

        Producto guardado = productoRepository.save(p);

        // Registro de auditoría
        try {
            HistorialCambios hist = new HistorialCambios();
            hist.setProducto(guardado);
            Usuario user = usuarioRepository.findByEmail(usernameEjecutor).orElse(null);
            if (user != null) {
                hist.setUsuario(user);
            }
            hist.setAccion(esNuevo ? "CREAR_PRODUCTO" : "ACTUALIZAR_PRODUCTO");
            hist.setStockAnterior(stockAnterior);
            int stockNuevo = guardado.getInventario() != null ? guardado.getInventario().getStock() : 0;
            hist.setStockNuevo(stockNuevo);
            hist.setCantidadModificada(stockNuevo - stockAnterior);
            hist.setDescripcion("Operación sobre producto: " + guardado.getCodigoProducto() + " - " + guardado.getNombreProducto());
            hist.setFechaHora(LocalDateTime.now());
            if (user != null) {
                historialCambiosRepository.save(hist);
            }
        } catch (Exception ignored) {}

        return convertirADTO(guardado);
    }

    @Transactional
    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    @Transactional
    public boolean cambiarEstado(Integer id, Boolean estado) {
        int filasAfectadas = productoRepository.cambiarEstadoProducto(id, estado);
        return filasAfectadas > 0;
    }

    @Transactional
    public void eliminarFisico(Integer id) {
        productoRepository.deleteById(id);
    }

    public ProductoDTO convertirADTO(Producto p) {
        if (p == null) return null;
        Integer stock = (p.getInventario() != null && p.getInventario().getStock() != null)
                ? p.getInventario().getStock() : 0;

        return ProductoDTO.builder()
                .idProducto(p.getIdProducto())
                .codigoProducto(p.getCodigoProducto())
                .nombreProducto(p.getNombreProducto())
                .costoUnitario(p.getCostoUnitario())
                .fechaIngreso(p.getFechaIngreso())
                .fechaVencimiento(p.getFechaVencimiento())
                .fechaRetiro(p.getFechaRetiro())
                .estado(p.getEstado())
                .unidadMedidaId(p.getUnidadMedida() != null ? p.getUnidadMedida().getIdUnidadMedida() : null)
                .unidadMedidaNombre(p.getUnidadMedida() != null ? p.getUnidadMedida().getDescripcionUnidadMedida() : "N/A")
                .proveedorId(p.getProveedor() != null ? p.getProveedor().getIdProveedor() : null)
                .proveedorNombre(p.getProveedor() != null ? p.getProveedor().getNombreProveedor() : "N/A")
                .ubicacionAlmacenId(p.getUbicacionAlmacen() != null ? p.getUbicacionAlmacen().getIdUbicacion() : null)
                .ubicacionAlmacenNombre(p.getUbicacionAlmacen() != null ? p.getUbicacionAlmacen().getLugarVenta() : "N/A")
                .inventarioId(p.getInventario() != null ? p.getInventario().getIdInventario() : null)
                .stock(stock)
                .build();
    }
}
