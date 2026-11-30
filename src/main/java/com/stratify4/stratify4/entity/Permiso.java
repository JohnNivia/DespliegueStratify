package com.stratify4.stratify4.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.Set;

@Entity
@Table(name = "permiso")
@Getter
@Setter
public class Permiso {
    @Id
    @Column(name = "id_permiso", length = 45)
    private String idPermiso;

    @Column(name = "descripcion_permiso", nullable = false, length = 45)
    private String descripcionPermiso;

    @ManyToMany(mappedBy = "permisos")
    private Set<Rol> roles;
}