package com.stratify4.stratify4.service;

import com.stratify4.stratify4.dto.UsuarioDTO;
import com.stratify4.stratify4.dto.UsuarioRegistroDTO;
import com.stratify4.stratify4.entity.HistorialAdmin;
import com.stratify4.stratify4.entity.Rol;
import com.stratify4.stratify4.entity.TipoDocumento;
import com.stratify4.stratify4.entity.Usuario;
import com.stratify4.stratify4.repository.HistorialAdminRepository;
import com.stratify4.stratify4.repository.RolRepository;
import com.stratify4.stratify4.repository.TipoDocumentoRepository;
import com.stratify4.stratify4.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;

    @Autowired
    private HistorialAdminRepository historialAdminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listarTodosDTO() {
        return usuarioRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(Integer id) {
        return usuarioRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> buscarDTOPorId(Integer id) {
        return usuarioRepository.findById(id).map(this::convertirADTO);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .or(() -> usuarioRepository.findByEmail(email));
    }

    @Transactional(readOnly = true)
    public Optional<UsuarioDTO> buscarDTOPorEmail(String email) {
        return buscarPorEmail(email).map(this::convertirADTO);
    }

    @Transactional
    public Usuario registrar(UsuarioRegistroDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Los datos de registro no pueden estar vacíos.");
        }
        String claveRegistro = dto.getPassword();
        if (claveRegistro == null || claveRegistro.length() < 8 || claveRegistro.length() > 100
                || !claveRegistro.matches("(?s)(?=.*\\p{Lu})(?=.*[\\p{P}\\p{S}]).*") ) {
            throw new IllegalArgumentException("La contraseña debe tener mínimo 8 caracteres, una mayúscula y un carácter especial.");
        }
        if (claveRegistro.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña no puede superar 72 bytes en UTF-8.");
        }
        if (dto.getNombre() == null || !dto.getNombre().trim().matches("\\p{L}(?:[\\p{L} ]*\\p{L})") || dto.getNombre().trim().length() > 100) {
            throw new IllegalArgumentException("El nombre debe tener entre 2 y 100 caracteres, solo letras y espacios.");
        }
        if (dto.getApellido() == null || !dto.getApellido().trim().matches("\\p{L}(?:[\\p{L} ]*\\p{L})") || dto.getApellido().trim().length() > 100) {
            throw new IllegalArgumentException("El apellido debe tener entre 2 y 100 caracteres, solo letras y espacios.");
        }
        if (dto.getEmail() == null || !dto.getEmail().matches("[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?)*\\.[a-zA-Z]{2,}")) {
            throw new IllegalArgumentException("Introduce un correo electrónico válido, con dominio y extensión.");
        }
        if (dto.getNumeroDocumento() == null || !dto.getNumeroDocumento().matches("[0-9]{4,30}")) {
            throw new IllegalArgumentException("El documento debe tener entre 4 y 30 números.");
        }
        if (dto.getFechaNacimiento() == null || dto.getFechaNacimiento().isBlank()) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        LocalDate nacimiento;
        try {
            nacimiento = LocalDate.parse(dto.getFechaNacimiento(), DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La fecha de nacimiento no es válida.");
        }
        LocalDate hoy = LocalDate.now(ZoneId.of("America/Bogota"));
        if (nacimiento.isAfter(hoy.minusYears(18)) || !nacimiento.isAfter(hoy.minusYears(121))) {
            throw new IllegalArgumentException("Debes tener entre 18 y 120 años.");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(dto.getEmail().trim())) {
            throw new IllegalArgumentException("El correo electrónico ya se encuentra registrado.");
        }
        if (dto.getNumeroDocumento() == null || dto.getNumeroDocumento().isBlank()) {
            throw new IllegalArgumentException("El número de documento es obligatorio.");
        }
        if (usuarioRepository.existsByNumeroDocumento(dto.getNumeroDocumento().trim())) {
            throw new IllegalArgumentException("El número de documento ya se encuentra registrado.");
        }

        TipoDocumento tipoDoc = null;
        if (dto.getTipoDocumentoId() != null) {
            tipoDoc = tipoDocumentoRepository.findById(dto.getTipoDocumentoId()).orElse(null);
        }
        if (tipoDoc == null) {
            tipoDoc = tipoDocumentoRepository.findAll().stream().findFirst()
                    .orElseGet(() -> {
                        TipoDocumento td = new TipoDocumento();
                        td.setDescripcionTipo("Cédula de Ciudadanía");
                        return tipoDocumentoRepository.save(td);
                    });
        }

        Rol rol = null;
        if (dto.getRolId() != null) {
            rol = rolRepository.findById(dto.getRolId()).orElse(null);
        }
        if (rol == null) {
            rol = rolRepository.findAll().stream()
                    .filter(r -> r.getDescripcionRol() != null && r.getDescripcionRol().equalsIgnoreCase("Usuario"))
                    .findFirst()
                    .orElseGet(() -> rolRepository.findById(3)
                            .orElseGet(() -> rolRepository.findAll().stream().findFirst()
                                    .orElseGet(() -> {
                                        Rol r = new Rol();
                                        r.setDescripcionRol("Usuario");
                                        return rolRepository.save(r);
                                    })));
        }

        Usuario u = new Usuario();
        u.setNombre(dto.getNombre() != null ? dto.getNombre().trim() : "");
        u.setApellido(dto.getApellido() != null ? dto.getApellido().trim() : "");
        u.setEmail(dto.getEmail().trim().toLowerCase());
        u.setNumeroDocumento(dto.getNumeroDocumento().trim());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setTipoDocumento(tipoDoc);
        u.setRol(rol);
        u.setEstado(true);
        u.setAutorizacion("AUTORIZADO");
        u.setFechaVencimiento(LocalDateTime.now().plusYears(1));

        u.setFechaNacimiento(nacimiento.atStartOfDay());

        Usuario guardado = usuarioRepository.save(u);

        // Registrar en historial
        try {
            HistorialAdmin historial = new HistorialAdmin();
            historial.setAccion("REGISTRO_USUARIO");
            historial.setUsuario(guardado.getEmail());
            historial.setAfectado("Usuario ID: " + guardado.getIdUsuario() + " (" + guardado.getEmail() + ")");
            historial.setFechaHora(LocalDateTime.now());
            historialAdminRepository.save(historial);
        } catch (Exception ignored) {}

        return guardado;
    }

    @Transactional
    public UsuarioDTO crearUsuarioAdmin(UsuarioDTO dto, String password) {
        if (usuarioRepository.existsByEmailIgnoreCase(dto.getEmail())) {
            throw new IllegalArgumentException("El correo ya está registrado en el sistema");
        }

        TipoDocumento tipoDoc = tipoDocumentoRepository.findById(dto.getTipoDocumentoId() != null ? dto.getTipoDocumentoId() : 1)
                .orElse(null);
        Rol rol = rolRepository.findById(dto.getRolId() != null ? dto.getRolId() : 3)
                .orElse(null);

        Usuario u = new Usuario();
        u.setNombre(dto.getNombre().trim());
        u.setApellido(dto.getApellido().trim());
        u.setEmail(dto.getEmail().trim().toLowerCase());
        u.setNumeroDocumento(dto.getNumeroDocumento() != null ? dto.getNumeroDocumento().trim() : "000000");
        String pass = (password != null && !password.isBlank()) ? password : "usuario123";
        u.setPassword(passwordEncoder.encode(pass));
        u.setTipoDocumento(tipoDoc);
        u.setRol(rol);
        u.setEstado(dto.getEstado() != null ? dto.getEstado() : true);
        u.setAutorizacion("AUTORIZADO");
        u.setFechaNacimiento(LocalDateTime.now().minusYears(20));
        u.setFechaVencimiento(LocalDateTime.now().plusYears(5));

        Usuario guardado = usuarioRepository.save(u);
        return convertirADTO(guardado);
    }

    @Transactional
    public UsuarioDTO actualizarUsuarioAdmin(Integer id, UsuarioDTO dto, String nuevaPassword) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + id));

        if (dto.getNombre() != null) u.setNombre(dto.getNombre().trim());
        if (dto.getApellido() != null) u.setApellido(dto.getApellido().trim());
        if (dto.getNumeroDocumento() != null && !java.util.Objects.equals(dto.getNumeroDocumento().trim(), u.getNumeroDocumento()))
            throw new IllegalArgumentException("El número de documento no se puede modificar.");
        if (dto.getEstado() != null) u.setEstado(dto.getEstado());

        if (dto.getTipoDocumentoId() != null) {
            tipoDocumentoRepository.findById(dto.getTipoDocumentoId()).ifPresent(u::setTipoDocumento);
        }
        if (dto.getRolId() != null) {
            rolRepository.findById(dto.getRolId()).ifPresent(u::setRol);
        }
        if (nuevaPassword != null && !nuevaPassword.isBlank()) {
            throw new IllegalArgumentException("Cambia la contraseña desde tu perfil o mediante recuperación de clave.");
        }

        Usuario guardado = usuarioRepository.save(u);
        return convertirADTO(guardado);
    }

    @Transactional
    public UsuarioDTO actualizarPerfil(String email, String nombre, String apellido, String numeroDocumento, String nuevaPassword, String passwordActual, String confirmarPassword) {
        Usuario u = buscarPorEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + email));

        if (nombre != null && !nombre.isBlank()) u.setNombre(nombre.trim());
        if (apellido != null && !apellido.isBlank()) u.setApellido(apellido.trim());
        if (numeroDocumento != null && !java.util.Objects.equals(numeroDocumento.trim(), u.getNumeroDocumento()))
            throw new IllegalArgumentException("El número de documento no se puede modificar.");

        if ((nuevaPassword != null && !nuevaPassword.isEmpty()) || (passwordActual != null && !passwordActual.isEmpty()) || (confirmarPassword != null && !confirmarPassword.isEmpty())) {
            if (passwordActual == null || passwordActual.isEmpty() || !passwordEncoder.matches(passwordActual, u.getPassword()))
                throw new IllegalArgumentException("La contraseña actual es incorrecta o no fue ingresada.");
            if (nuevaPassword == null || nuevaPassword.length() < 8 || nuevaPassword.length() > 100
                    || !nuevaPassword.matches("(?s)(?=.*\\p{Lu})(?=.*[\\p{P}\\p{S}]).*")
                    || nuevaPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
                throw new IllegalArgumentException("La nueva contraseña debe tener mínimo 8 caracteres, una mayúscula, un carácter especial y máximo 72 bytes.");
            if (!nuevaPassword.equals(confirmarPassword))
                throw new IllegalArgumentException("Las contraseñas nuevas no coinciden.");
            u.setPassword(passwordEncoder.encode(nuevaPassword));
            u.setTokenRecuperacion(null);
            u.setFechaExpiracionToken(null);
        }

        Usuario guardado = usuarioRepository.save(u);
        return convertirADTO(guardado);
    }

    @Transactional
    public Usuario guardar(Usuario usuario) {
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$")) {
            usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        }
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public boolean cambiarEstado(Integer id, Boolean nuevoEstado) {
        Optional<Usuario> opt = usuarioRepository.findById(id);
        if (opt.isPresent()) {
            Usuario u = opt.get();
            u.setEstado(nuevoEstado);
            usuarioRepository.save(u);

            return true;
        }
        return false;
    }

    @Transactional
    public void eliminar(Integer id) {
        usuarioRepository.deleteById(id);
    }

    public UsuarioDTO convertirADTO(Usuario u) {
        if (u == null) return null;
        return UsuarioDTO.builder()
                .idUsuario(u.getIdUsuario())
                .nombre(u.getNombre())
                .apellido(u.getApellido())
                .email(u.getEmail())
                .numeroDocumento(u.getNumeroDocumento())
                .fechaNacimiento(u.getFechaNacimiento())
                .fechaVencimiento(u.getFechaVencimiento())
                .autorizacion(u.getAutorizacion())
                .estado(u.getEstado())
                .tipoDocumentoId(u.getTipoDocumento() != null ? u.getTipoDocumento().getIdTipoDocumento() : null)
                .tipoDocumentoNombre(u.getTipoDocumento() != null ? u.getTipoDocumento().getDescripcionTipo() : null)
                .rolId(u.getRol() != null ? u.getRol().getIdRol() : null)
                .rolNombre(u.getRol() != null ? u.getRol().getDescripcionRol() : null)
                .build();
    }
}
