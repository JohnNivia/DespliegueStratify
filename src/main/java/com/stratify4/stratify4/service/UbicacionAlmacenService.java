package com.stratify4.stratify4.service;

import com.stratify4.stratify4.entity.UbicacionAlmacen;
import com.stratify4.stratify4.repository.UbicacionAlmacenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UbicacionAlmacenService {

    @Autowired
    private UbicacionAlmacenRepository ubicacionAlmacenRepository;

    public List<UbicacionAlmacen> listarTodos() { return ubicacionAlmacenRepository.findAll(); }
    public Optional<UbicacionAlmacen> buscarPorId(Integer id) { return ubicacionAlmacenRepository.findById(id); }
    public UbicacionAlmacen guardar(UbicacionAlmacen ubicacion) { return ubicacionAlmacenRepository.save(ubicacion); }
    public void eliminar(Integer id) { ubicacionAlmacenRepository.deleteById(id); }
}