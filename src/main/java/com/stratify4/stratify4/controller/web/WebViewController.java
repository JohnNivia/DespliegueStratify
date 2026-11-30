package com.stratify4.stratify4.controller.web;

import com.stratify4.stratify4.dto.DashboardStatsDTO;
import com.stratify4.stratify4.dto.UsuarioRegistroDTO;
import com.stratify4.stratify4.entity.Usuario;
import com.stratify4.stratify4.service.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WebViewController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ProductoService productoService;

    @Autowired
    private SolicitudService solicitudService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private TipoDocumentoService tipoDocumentoService;

    @Autowired
    private RolService rolService;

    @Autowired
    private UnidadMedidaService unidadMedidaService;

    @Autowired
    private UbicacionAlmacenService ubicacionAlmacenService;

    @Autowired
    private ProveedorService proveedorService;

    @Autowired
    private EmailService emailService;

    /**
     * VISTA: Página Principal / Iniciar Sesión (index.html)
     */
    @GetMapping({"/", "/index"})
    public String index(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            for (GrantedAuthority authority : auth.getAuthorities()) {
                String role = authority.getAuthority().toUpperCase();
                if (role.contains("ADMIN")) {
                    return "redirect:/admin";
                } else if (role.contains("PROVEEDOR")) {
                    return "redirect:/proveedor";
                }
            }
            return "redirect:/usuario";
        }

        model.addAttribute("tiposDocumento", tipoDocumentoService.listarTodos());
        model.addAttribute("roles", rolService.listarTodos());
        if (!model.containsAttribute("registroDTO")) {
            model.addAttribute("registroDTO", new UsuarioRegistroDTO());
        }
        return "index";
    }

    /**
     * VISTA: Panel de Administración (admin.html)
     */
    @GetMapping("/admin")
    public String adminPanel(Model model, Authentication authentication) {
        DashboardStatsDTO stats = dashboardService.obtenerEstadisticas();
        model.addAttribute("stats", stats);
        model.addAttribute("totalProductos", stats.getTotalProductos());
        model.addAttribute("totalUsuarios", stats.getTotalUsuarios());
        model.addAttribute("totalProveedores", stats.getTotalProveedores());
        model.addAttribute("totalSolicitudes", stats.getTotalSolicitudes());
        model.addAttribute("stockTotal", stats.getStockTotal());

        model.addAttribute("productos", productoService.listarTodosDTO());
        model.addAttribute("usuarios", usuarioService.listarTodosDTO());
        model.addAttribute("proveedores", proveedorService.listarTodos());
        model.addAttribute("solicitudes", solicitudService.listarTodosDTO());
        model.addAttribute("tiposDocumento", tipoDocumentoService.listarTodos());
        model.addAttribute("roles", rolService.listarTodos());
        model.addAttribute("unidadesMedida", unidadMedidaService.listarTodos());
        model.addAttribute("ubicaciones", ubicacionAlmacenService.listarTodos());
        model.addAttribute("usuarioActual", authentication != null ? authentication.getName() : "Admin");

        return "admin";
    }

    /**
     * VISTA: Panel de Proveedores (proveedor.html)
     */
    @GetMapping("/proveedor")
    public String proveedorPanel(Model model, Authentication authentication) {
        String email = (authentication != null) ? authentication.getName() : "";
        model.addAttribute("productosProveedor", productoService.listarPorProveedor(email));
        model.addAttribute("solicitudes", solicitudService.listarPorProveedorDTO(email));
        model.addAttribute("unidadesMedida", unidadMedidaService.listarTodos());
        model.addAttribute("ubicaciones", ubicacionAlmacenService.listarTodos());
        model.addAttribute("proveedorEmail", email);

        return "proveedor";
    }

    /**
     * VISTA: Portal de Usuario (usuario.html)
     */
    @GetMapping("/usuario")
    public String usuarioPanel(Model model, Authentication authentication) {
        String email = (authentication != null) ? authentication.getName() : "";
        model.addAttribute("productos", productoService.listarPorEstado(true));
        model.addAttribute("misSolicitudes", solicitudService.listarPorUsuarioDTO(email));
        model.addAttribute("usuarioEmail", email);

        return "usuario";
    }

    /**
     * VISTA: Restablecer Contraseña (restablecerClave.html)
     */
    @GetMapping({"/restablecerClave", "/recuperar-clave"})
    public String restablecerClaveView(@RequestParam(value = "token", required = false) String token, Model model) {
        model.addAttribute("token", token);
        return "restablecerClave";
    }

    /**
     * ACCIÓN MVC: Procesar Registro de Usuario
     */
    @PostMapping("/registro")
    public String procesarRegistro(@Valid @ModelAttribute("registroDTO") UsuarioRegistroDTO dto,
                                   BindingResult result,
                                   RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            String errorMsg = result.getAllErrors().get(0).getDefaultMessage();
            redirectAttributes.addFlashAttribute("errorRegistro", errorMsg);
            return "redirect:/?errorRegistro=true";
        }

        try {
            usuarioService.registrar(dto);
            redirectAttributes.addFlashAttribute("registroExitoso", "¡Cuenta creada exitosamente! Ya puedes iniciar sesión.");
            return "redirect:/?registroExitoso=true";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorRegistro", e.getMessage());
            return "redirect:/?errorRegistro=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorRegistro", "Ocurrió un error inesperado al registrar el usuario: " + e.getMessage());
            return "redirect:/?errorRegistro=true";
        }
    }

    /**
     * ACCIÓN MVC: Procesar Solicitud de Recuperación de Clave
     */
    @PostMapping("/recuperar-clave")
    public String procesarRecuperacionClave(@RequestParam("email") String email,
                                           RedirectAttributes redirectAttributes) {
        if (email == null || email.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Por favor ingresa un correo electrónico válido.");
            return "redirect:/restablecerClave?error=true";
        }

        EmailService.ResultadoRecuperacion resultado = emailService.enviarRecuperacionClave(email);
        if (!resultado.exito()) {
            redirectAttributes.addFlashAttribute("error", resultado.mensaje());
            return "redirect:/restablecerClave?error=true";
        }

        redirectAttributes.addFlashAttribute("mensajeExito", resultado.mensaje());
        redirectAttributes.addFlashAttribute("enlaceDirecto", resultado.enlace());
        redirectAttributes.addFlashAttribute("enviadoSmtp", resultado.enviadoSmtp());
        return "redirect:/restablecerClave?enviado=true";
    }

    /**
     * ACCIÓN MVC: Procesar Nueva Contraseña con Token
     */
    @PostMapping("/actualizar-clave")
    public String procesarActualizacionClave(@RequestParam("token") String token,
                                             @RequestParam("password") String password,
                                             @RequestParam("confirmPassword") String confirmPassword,
                                             RedirectAttributes redirectAttributes) {
        if (token == null || token.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "Token de recuperación no válido o ausente.");
            return "redirect:/restablecerClave?error=true";
        }
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden.");
            return "redirect:/restablecerClave?token=" + token + "&error=true";
        }
        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            return "redirect:/restablecerClave?token=" + token + "&error=true";
        }

        try {
            emailService.actualizarPasswordConToken(token, password);
            redirectAttributes.addFlashAttribute("claveActualizada", "¡Tu contraseña ha sido restablecida exitosamente! Ya puedes iniciar sesión con tu nueva clave.");
            return "redirect:/?claveActualizada=true";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/restablecerClave?token=" + token + "&error=true";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado al restablecer contraseña: " + e.getMessage());
            return "redirect:/restablecerClave?token=" + token + "&error=true";
        }
    }
}
