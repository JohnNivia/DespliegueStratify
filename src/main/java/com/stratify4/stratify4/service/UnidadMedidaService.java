package com.stratify4.stratify4.service;
import com.stratify4.stratify4.entity.UnidadMedida;
import com.stratify4.stratify4.repository.UnidadMedidaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UnidadMedidaService {

    @Autowired
    private UnidadMedidaRepository unidadMedidaRepository;

    public List<UnidadMedida> listarTodos() { return unidadMedidaRepository.findAll(); }
    public Optional<UnidadMedida> buscarPorId(Integer id) { return unidadMedidaRepository.findById(id); }
    public UnidadMedida guardar(UnidadMedida unidadMedida) { return unidadMedidaRepository.save(unidadMedida); }
    public void eliminar(Integer id) { unidadMedidaRepository.deleteById(id); }
}