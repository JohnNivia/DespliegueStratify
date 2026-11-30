package com.stratify4.stratify4.config;

import com.stratify4.stratify4.entity.*;
import com.stratify4.stratify4.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;

    @Autowired
    private UnidadMedidaRepository unidadMedidaRepository;

    @Autowired
    private UbicacionAlmacenRepository ubicacionAlmacenRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email:}")
    private String adminEmail;

    @Value("${app.seed.admin-password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        inicializarRoles();
        inicializarTiposDocumento();
        inicializarUnidadesMedida();
        inicializarUbicaciones();
        inicializarUsuarios();
    }

    private void inicializarRoles() {
        if (rolRepository.count() == 0) {
            Rol admin = new Rol();
            admin.setDescripcionRol("Administrador");
            rolRepository.save(admin);

            Rol prov = new Rol();
            prov.setDescripcionRol("Proveedor");
            rolRepository.save(prov);

            Rol user = new Rol();
            user.setDescripcionRol("Usuario");
            rolRepository.save(user);
        }
    }

    private void inicializarTiposDocumento() {
        if (tipoDocumentoRepository.count() == 0) {
            crearTipoDoc("Cédula de Ciudadanía");
            crearTipoDoc("Cédula de Extranjería");
            crearTipoDoc("Pasaporte");
            crearTipoDoc("NIT");
        }
    }

    private void crearTipoDoc(String desc) {
        TipoDocumento td = new TipoDocumento();
        td.setDescripcionTipo(desc);
        tipoDocumentoRepository.save(td);
    }

    private void inicializarUnidadesMedida() {
        if (unidadMedidaRepository.count() == 0) {
            crearUnidad("Unidad (Botella/Lata 330ml)");
            crearUnidad("Six-Pack");
            crearUnidad("Caja x24 Unidades");
            crearUnidad("Barril 50 Litros");
        }
    }

    private void crearUnidad(String desc) {
        UnidadMedida u = new UnidadMedida();
        u.setDescripcionUnidadMedida(desc);
        unidadMedidaRepository.save(u);
    }

    private void inicializarUbicaciones() {
        if (ubicacionAlmacenRepository.count() == 0) {
            UbicacionAlmacen ub1 = new UbicacionAlmacen();
            ub1.setLugarVenta("Bodega Central A-1");
            ub1.setDireccion("Cra 68D # 19-45");
            ub1.setLocal("Bodega Principal");
            ub1.setEstado("ACTIVO");
            ubicacionAlmacenRepository.save(ub1);

            UbicacionAlmacen ub2 = new UbicacionAlmacen();
            ub2.setLugarVenta("Bodega Norte B-3");
            ub2.setDireccion("Autopista Norte # 185-20");
            ub2.setLocal("Centro de Acopio Norte");
            ub2.setEstado("ACTIVO");
            ubicacionAlmacenRepository.save(ub2);
        }
    }

    private void inicializarUsuarios() {
        // Solo crea la primera cuenta en una base sin usuarios.
        // Nunca cambia contraseñas ni estados de cuentas existentes.
        if (usuarioRepository.count() != 0) return;
        if (adminEmail.isBlank() && adminPassword.isBlank()) return;
        if (adminEmail.isBlank() || adminPassword.length() < 12
                || adminPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Configure INITIAL_ADMIN_EMAIL e INITIAL_ADMIN_PASSWORD (mínimo 12 caracteres y máximo 72 bytes).");
        }
        TipoDocumento cc = tipoDocumentoRepository.findAll().stream()
                .filter(t -> "Cédula de Ciudadanía".equalsIgnoreCase(t.getDescripcionTipo()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Falta el tipo de documento Cédula de Ciudadanía."));
        Rol rolAdmin = rolRepository.findAll().stream()
                .filter(r -> "Administrador".equalsIgnoreCase(r.getDescripcionRol()))
                .findFirst().orElseThrow(() -> new IllegalStateException("Falta el rol Administrador."));
        Usuario admin = new Usuario();
        admin.setNombre("Administrador");
        admin.setApellido("General");
        admin.setEmail(adminEmail.trim().toLowerCase(java.util.Locale.ROOT));
        admin.setNumeroDocumento("10000001");
        admin.setTipoDocumento(cc);
        admin.setRol(rolAdmin);
        admin.setAutorizacion("AUTORIZADO");
        admin.setFechaNacimiento(LocalDateTime.of(1990, 1, 1, 0, 0));
        admin.setFechaVencimiento(LocalDateTime.now().plusYears(5));
        admin.setEstado(true);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        usuarioRepository.save(admin);
    }
}
