package com.stratify4.stratify4.service;

import com.stratify4.stratify4.entity.HistorialAdmin;
import com.stratify4.stratify4.repository.HistorialAdminRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Set;

@Service
public class AuditoriaAdminService {
    private final HistorialAdminRepository repository;
    public AuditoriaAdminService(HistorialAdminRepository repository) { this.repository = repository; }
    @Transactional
    public void registrar(String accion, String afectado) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getAuthorities().stream().noneMatch(a ->
            Set.of("ROLE_ADMIN", "ROLE_ADMINISTRADOR", "ROLE_Administrador").contains(a.getAuthority()))) return;
        HistorialAdmin evento = new HistorialAdmin();
        evento.setAccion(limitar(accion));
        evento.setUsuario(limitar(auth.getName()));
        evento.setAfectado(limitar(afectado));
        evento.setFechaHora(LocalDateTime.now(ZoneId.of("America/Bogota")));
        repository.save(evento);
    }
    private String limitar(String valor) {
        return valor == null ? null : valor.substring(0, Math.min(100, valor.length()));
    }
}
