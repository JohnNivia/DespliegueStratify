package com.stratify4.stratify4.service;
import com.stratify4.stratify4.entity.Permiso;
import com.stratify4.stratify4.repository.PermisoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PermisoService {

    @Autowired
    private PermisoRepository permisoRepository;

    public List<Permiso> listarTodos() { return permisoRepository.findAll(); }
    public Optional<Permiso> buscarPorId(String id) { return permisoRepository.findById(id); }
    public Permiso guardar(Permiso permiso) { return permisoRepository.save(permiso); }
    public void eliminar(String id) { permisoRepository.deleteById(id); }
}