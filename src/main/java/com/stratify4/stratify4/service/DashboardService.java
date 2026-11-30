package com.stratify4.stratify4.service;

import com.stratify4.stratify4.dto.DashboardStatsDTO;
import com.stratify4.stratify4.repository.InventarioRepository;
import com.stratify4.stratify4.repository.ProductoRepository;
import com.stratify4.stratify4.repository.ProveedorRepository;
import com.stratify4.stratify4.repository.SolicitudRepository;
import com.stratify4.stratify4.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Autowired
    private SolicitudRepository solicitudRepository;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Transactional(readOnly = true)
    public DashboardStatsDTO obtenerEstadisticas() {
        long totalProductos = productoRepository.count();
        long totalUsuarios = usuarioRepository.count();
        long totalProveedores = proveedorRepository.count();
        long totalSolicitudes = solicitudRepository.count();
        long solicitudesPendientes = solicitudRepository.countByEstado("PENDIENTE");
        Long stockSum = inventarioRepository.sumTotalStock();
        long stockTotal = stockSum != null ? stockSum : 0;

        return DashboardStatsDTO.builder()
                .totalProductos(totalProductos)
                .totalUsuarios(totalUsuarios)
                .totalProveedores(totalProveedores)
                .totalSolicitudes(totalSolicitudes)
                .solicitudesPendientes(solicitudesPendientes)
                .stockTotal(stockTotal)
                .build();
    }
}
