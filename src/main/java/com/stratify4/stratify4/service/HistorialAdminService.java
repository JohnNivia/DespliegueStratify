package com.stratify4.stratify4.service;


import com.stratify4.stratify4.entity.HistorialAdmin;
import com.stratify4.stratify4.repository.HistorialAdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialAdminService {

    @Autowired
    private HistorialAdminRepository historialAdminRepository;

    public List<HistorialAdmin> listarTodos() { return historialAdminRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Order.desc("fechaHora"), org.springframework.data.domain.Sort.Order.desc("idHistorial"))); }
    public Optional<HistorialAdmin> buscarPorId(Integer id) { return historialAdminRepository.findById(id); }
    public HistorialAdmin guardar(HistorialAdmin historial) { return historialAdminRepository.save(historial); }
    public void eliminar(Integer id) { historialAdminRepository.deleteById(id); }
}