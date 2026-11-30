package com.stratify4.stratify4.service;

import com.stratify4.stratify4.entity.Usuario;
import com.stratify4.stratify4.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        if (email == null || email.trim().isEmpty()) {
            throw new UsernameNotFoundException("Correo electrónico vacío");
        }
        String cleanEmail = email.trim();

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(cleanEmail)
                .or(() -> usuarioRepository.findByEmail(cleanEmail))
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado con email: " + cleanEmail));

        // Por defecto, si el estado es null o true, está habilitado
        boolean estaHabilitado = (usuario.getEstado() == null || Boolean.TRUE.equals(usuario.getEstado()));

        if (!estaHabilitado) {
            throw new DisabledException("La cuenta de usuario se encuentra inactiva");
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (usuario.getRol() != null && usuario.getRol().getDescripcionRol() != null) {
            String roleName = usuario.getRol().getDescripcionRol().trim().toUpperCase();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + roleName));
            authorities.add(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().getDescripcionRol().trim()));

            if (roleName.contains("ADMIN")) {
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                authorities.add(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR"));
                authorities.add(new SimpleGrantedAuthority("ROLE_Administrador"));
            } else if (roleName.contains("PROVEEDOR")) {
                authorities.add(new SimpleGrantedAuthority("ROLE_PROVEEDOR"));
                authorities.add(new SimpleGrantedAuthority("ROLE_Proveedor"));
            } else {
                authorities.add(new SimpleGrantedAuthority("ROLE_USUARIO"));
                authorities.add(new SimpleGrantedAuthority("ROLE_Usuario"));
            }
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_USUARIO"));
        }

        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getPassword())
                .authorities(authorities)
                .disabled(!estaHabilitado)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .build();
    }
}
