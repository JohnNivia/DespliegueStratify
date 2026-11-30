package com.stratify4.stratify4.service;


import com.stratify4.stratify4.entity.HistorialCambios;
import com.stratify4.stratify4.repository.HistorialCambiosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HistorialCambiosService {

    @Autowired
    private HistorialCambiosRepository historialCambiosRepository;

    public List<HistorialCambios> listarTodos() { return historialCambiosRepository.findAll(); }
    public Optional<HistorialCambios> buscarPorId(Integer id) { return historialCambiosRepository.findById(id); }
    public HistorialCambios guardar(HistorialCambios historial) { return historialCambiosRepository.save(historial); }
    public void eliminar(Integer id) { historialCambiosRepository.deleteById(id); }
}
