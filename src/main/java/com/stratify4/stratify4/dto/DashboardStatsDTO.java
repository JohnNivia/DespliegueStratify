package com.stratify4.stratify4.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private long totalProductos;
    private long totalUsuarios;
    private long totalProveedores;
    private long totalSolicitudes;
    private long solicitudesPendientes;
    private long stockTotal;
}
