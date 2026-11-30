package com.stratify4.stratify4.service;

import com.stratify4.stratify4.dto.SolicitudDTO;
import com.stratify4.stratify4.entity.HistorialCambios;
import com.stratify4.stratify4.entity.Inventario;
import com.stratify4.stratify4.entity.Producto;
import com.stratify4.stratify4.entity.Solicitud;
import com.stratify4.stratify4.entity.Usuario;
import com.stratify4.stratify4.repository.HistorialCambiosRepository;
import com.stratify4.stratify4.repository.InventarioRepository;
import com.stratify4.stratify4.repository.ProductoRepository;
import com.stratify4.stratify4.repository.SolicitudRepository;
import com.stratify4.stratify4.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SolicitudService {

    @Autowired
    private SolicitudRepository solicitudRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private HistorialCambiosRepository historialCambiosRepository;

    @Transactional(readOnly = true)
    public List<Solicitud> listarTodos() {
        return solicitudRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<SolicitudDTO> listarTodosDTO() {
        return solicitudRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SolicitudDTO> listarPorUsuarioDTO(String email) {
        return solicitudRepository.findByUsuario_EmailOrderByFechaSolicitudDesc(email).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SolicitudDTO> listarPorProveedorDTO(String email) {
        return solicitudRepository.findByProveedor_CorreoProveedorOrderByFechaSolicitudDesc(email).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<Solicitud> buscarPorId(Integer id) {
        return solicitudRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<SolicitudDTO> buscarDTOPorId(Integer id) {
        return solicitudRepository.findById(id).map(this::convertirADTO);
    }

    @Transactional
    public SolicitudDTO crearSolicitud(Integer productoId, Integer cantidad, String emailUsuario) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a solicitar debe ser mayor a cero");
        }

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .or(() -> usuarioRepository.findByEmail(emailUsuario))
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con email: " + emailUsuario));

        Producto producto = productoRepository.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + productoId));

        Inventario inv = producto.getInventario();
        int stockActual = (inv != null && inv.getStock() != null) ? inv.getStock() : 0;

        if (stockActual < cantidad) {
            throw new IllegalArgumentException("No hay stock suficiente para realizar la solicitud. Stock disponible: " + stockActual);
        }

        // Descontar inmediatamente del stock del inventario
        int stockNuevo = stockActual - cantidad;
        inv.setStock(stockNuevo);
        inv.setFechaActualizacion(LocalDateTime.now());
        inventarioRepository.save(inv);

        // Crear la solicitud
        Solicitud sol = new Solicitud();
        sol.setUsuario(usuario);
        sol.setProducto(producto);
        sol.setProveedor(producto.getProveedor());
        sol.setCantidad(cantidad);
        sol.setEstado("PENDIENTE");
        sol.setFechaSolicitud(LocalDateTime.now());

        Solicitud guardada = solicitudRepository.save(sol);

        // Registro de auditoría
        try {
            HistorialCambios hist = new HistorialCambios();
            hist.setProducto(producto);
            hist.setUsuario(usuario);
            hist.setAccion("DESCUENTO_STOCK_SOLICITUD");
            hist.setStockAnterior(stockActual);
            hist.setStockNuevo(stockNuevo);
            hist.setCantidadModificada(-cantidad);
            hist.setDescripcion("Descuento de stock por Solicitud #" + guardada.getIdSolicitud() + " de " + usuario.getEmail());
            hist.setFechaHora(LocalDateTime.now());
            historialCambiosRepository.save(hist);
        } catch (Exception ignored) {}

        return convertirADTO(guardada);
    }

    @Transactional
    public SolicitudDTO actualizarEstado(Integer idSolicitud, String nuevoEstado, String emailEjecutor) {
        Solicitud sol = solicitudRepository.findById(idSolicitud)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud no encontrada con ID: " + idSolicitud));

        String estadoAnterior = sol.getEstado();
        String estadoUpper = nuevoEstado.toUpperCase();
        sol.setEstado(estadoUpper);

        // Si se rechaza una solicitud que estaba pendiente, devolvemos el stock al inventario
        if ("RECHAZADA".equals(estadoUpper) && "PENDIENTE".equals(estadoAnterior)) {
            Producto prod = sol.getProducto();
            if (prod != null && prod.getInventario() != null) {
                Inventario inv = prod.getInventario();
                int stockPrev = (inv.getStock() != null) ? inv.getStock() : 0;
                int nuevoStock = stockPrev + sol.getCantidad();
                inv.setStock(nuevoStock);
                inv.setFechaActualizacion(LocalDateTime.now());
                inventarioRepository.save(inv);

                // Auditoría de reintegro de stock
                try {
                    HistorialCambios hist = new HistorialCambios();
                    hist.setProducto(prod);
                    Usuario ejecutor = usuarioRepository.findByEmailIgnoreCase(emailEjecutor).orElse(sol.getUsuario());
                    hist.setUsuario(ejecutor);
                    hist.setAccion("REINTEGRO_STOCK_RECHAZO");
                    hist.setStockAnterior(stockPrev);
                    hist.setStockNuevo(nuevoStock);
                    hist.setCantidadModificada(sol.getCantidad());
                    hist.setDescripcion("Reintegro de stock por Rechazo de Solicitud #" + sol.getIdSolicitud());
                    hist.setFechaHora(LocalDateTime.now());
                    historialCambiosRepository.save(hist);
                } catch (Exception ignored) {}
            }
        }

        Solicitud guardada = solicitudRepository.save(sol);
        return convertirADTO(guardada);
    }

    @Transactional
    public Solicitud guardar(Solicitud solicitud) {
        return solicitudRepository.save(solicitud);
    }

    @Transactional
    public void eliminar(Integer id) {
        solicitudRepository.deleteById(id);
    }

    public SolicitudDTO convertirADTO(Solicitud s) {
        if (s == null) return null;
        return SolicitudDTO.builder()
                .idSolicitud(s.getIdSolicitud())
                .cantidad(s.getCantidad())
                .estado(s.getEstado())
                .fechaSolicitud(s.getFechaSolicitud())
                .usuarioId(s.getUsuario() != null ? s.getUsuario().getIdUsuario() : null)
                .usuarioNombre(s.getUsuario() != null ? (s.getUsuario().getNombre() + " " + s.getUsuario().getApellido()) : "N/A")
                .usuarioEmail(s.getUsuario() != null ? s.getUsuario().getEmail() : "N/A")
                .proveedorId(s.getProveedor() != null ? s.getProveedor().getIdProveedor() : null)
                .proveedorNombre(s.getProveedor() != null ? s.getProveedor().getNombreProveedor() : "N/A")
                .productoId(s.getProducto() != null ? s.getProducto().getIdProducto() : null)
                .productoCodigo(s.getProducto() != null ? s.getProducto().getCodigoProducto() : "N/A")
                .productoNombre(s.getProducto() != null ? s.getProducto().getNombreProducto() : "N/A")
                .build();
    }
}
