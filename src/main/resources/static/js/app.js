/**
 * STRATIFY - Client JavaScript Application Core
 * Professional Standard: Interacting with Spring MVC views & REST APIs
 */

'use strict';

document.addEventListener('DOMContentLoaded', function () {

    // 1. Password visibility toggle
    const togglePasswordBtn = document.getElementById('togglePassword');
    const passwordInput = document.getElementById('password');
    const eyeIcon = document.getElementById('eyeIcon');

    if (togglePasswordBtn && passwordInput && eyeIcon) {
        togglePasswordBtn.addEventListener('click', function () {
            const isPassword = passwordInput.getAttribute('type') === 'password';
            passwordInput.setAttribute('type', isPassword ? 'text' : 'password');
            eyeIcon.classList.toggle('bi-eye', !isPassword);
            eyeIcon.classList.toggle('bi-eye-slash', isPassword);
        });
    }
    // Mostrar y ocultar contraseñas del registro

    function configurarVisibilidadPassword(
        inputId, buttonId, iconId
    ) {
        const input = document.getElementById(inputId);
        const button = document.getElementById(buttonId);
        const icon = document.getElementById(iconId);

        if (input && button && icon) {
            button.addEventListener('click', function () {

                const mostrar = input.type === 'password';

                input.type = mostrar ? 'text' : 'password';

                icon.classList.toggle('bi-eye', !mostrar);
                icon.classList.toggle('bi-eye-slash', mostrar);

                button.setAttribute(
                    'aria-label',
                    mostrar
                        ? 'Ocultar contraseña'
                        : 'Mostrar contraseña'
                );
            });
        }
    }

// Contraseña del registro
    configurarVisibilidadPassword(
        'reg-password',
        'toggleRegPassword',
        'regEyeIcon'
    );

// Confirmación de contraseña
    configurarVisibilidadPassword(
        'reg-confirmPassword',
        'toggleRegConfirmPassword',
        'regConfirmEyeIcon'
    );

    // Validaciones exclusivas del registro público.
    const registro = document.getElementById('formRegistro');
    function validarRegistro() {
        if (!registro) return;
        const fecha = registro.querySelector('#reg-nacimiento');
        const hoy = new Date();
        function limite(anios) {
            const y = hoy.getFullYear() - anios;
            const m = hoy.getMonth();
            const d = Math.min(hoy.getDate(), new Date(y, m + 1, 0).getDate());
            return `${y}-${String(m + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
        }
        fecha.min = limite(120);
        fecha.max = limite(18);
        // Se admite la edad de 120 años hasta el día anterior a cumplir 121.
        const anterior = new Date(hoy.getFullYear() - 121, hoy.getMonth(), 1);
        anterior.setDate(Math.min(hoy.getDate(), new Date(anterior.getFullYear(), anterior.getMonth() + 1, 0).getDate()) + 1);
        fecha.min = `${anterior.getFullYear()}-${String(anterior.getMonth() + 1).padStart(2, '0')}-${String(anterior.getDate()).padStart(2, '0')}`;
        fecha.setCustomValidity(fecha.value && (fecha.value < fecha.min || fecha.value > fecha.max)
            ? 'Debes tener entre 18 y 120 años.' : '');
        const pass = registro.querySelector('#reg-password');
        const clave = pass.value;
        const cumple = clave.length >= 8 && /\p{Lu}/u.test(clave) && /[\p{P}\p{S}]/u.test(clave);
        const demasiadoLarga = new TextEncoder().encode(clave).length > 72;
        const mensaje = demasiadoLarga ? 'La contraseña no puede superar 72 bytes en UTF-8.'
            : 'La contraseña debe tener mínimo 8 caracteres, una mayúscula y un carácter especial.';
        pass.setCustomValidity(clave && (!cumple || demasiadoLarga) ? mensaje : '');
        const feedback = document.getElementById('regPasswordFeedback');
        if (feedback) feedback.textContent = mensaje;
        const confirm = registro.querySelector('#reg-confirmPassword');
        confirm.setCustomValidity(pass.value !== confirm.value ? 'Las contraseñas no coinciden' : '');
    }
    if (registro) {
        registro.querySelectorAll('#reg-nombre, #reg-apellido, #reg-numDoc').forEach(campo => {
            campo.addEventListener('input', () => {
                campo.value = campo.id === 'reg-numDoc'
                    ? campo.value.replace(/[^0-9]/g, '')
                    : campo.value.normalize('NFC').replace(/[^\p{L} ]/gu, '');
            });
        });
        registro.addEventListener('input', validarRegistro);
        registro.addEventListener('change', validarRegistro);
        document.getElementById('registerModal').addEventListener('show.bs.modal', validarRegistro);
        validarRegistro();
    }

    // 2. Bootstrap form validation
    const forms = document.querySelectorAll('.needs-validation');
    Array.from(forms).forEach(form => {
        form.addEventListener('submit', function (event) {
            if (form === registro) {
                form.querySelectorAll('#reg-nombre, #reg-apellido').forEach(campo => campo.value = campo.value.trim());
                validarRegistro();
            }
            // Check password confirmation if present
            const pass = form.querySelector('#reg-password');
            const confirm = form.querySelector('#reg-confirmPassword');
            if (pass && confirm) {
                if (pass.value !== confirm.value) {
                    confirm.setCustomValidity('Las contraseñas no coinciden');
                } else {
                    confirm.setCustomValidity('');
                }
            }

            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });

    // Notificaciones del portal de usuario. Evita superponer modales Bootstrap.
    const notificacionEl = document.getElementById('modalNotificacionUsuario');
    function cerrarModalUsuario(elemento) {
        if (!elemento || !elemento.classList.contains('show')) return Promise.resolve();
        return new Promise(resolve => {
            elemento.addEventListener('hidden.bs.modal', resolve, { once: true });
            bootstrap.Modal.getOrCreateInstance(elemento).hide();
        });
    }

    async function notificarUsuario(tipo, titulo, mensaje, origen, reabrir = false) {
        // No modifica otras vistas que compartan app.js.
        if (!notificacionEl || typeof bootstrap === 'undefined') {
            window.alert(mensaje);
            return;
        }
        const estabaAbierto = origen && origen.classList.contains('show');
        const focoAnterior = document.activeElement;
        await cerrarModalUsuario(origen);
        const icono = document.getElementById('notificacionUsuarioIcono');
        const iconos = { exito: 'bi-check-lg', error: 'bi-x-lg', aviso: 'bi-exclamation-lg' };
        icono.className = 'stf-notificacion-icono mx-auto mb-3 ' + tipo;
        icono.querySelector('i').className = 'bi ' + iconos[tipo];
        document.getElementById('notificacionUsuarioTitulo').textContent = titulo;
        document.getElementById('notificacionUsuarioMensaje').textContent = mensaje;
        const modal = bootstrap.Modal.getOrCreateInstance(notificacionEl);
        await new Promise(resolve => {
            notificacionEl.addEventListener('hidden.bs.modal', resolve, { once: true });
            notificacionEl.addEventListener('shown.bs.modal', () => {
                document.getElementById('notificacionUsuarioAceptar').focus();
            }, { once: true });
            modal.show();
        });
        if (reabrir && estabaAbierto) {
            // Evita volver a cargar el perfil y perder los datos ingresados.
            origen.dataset.stfReabriendo = 'true';
            origen.addEventListener('shown.bs.modal', () => {
                delete origen.dataset.stfReabriendo;
                if (focoAnterior && origen.contains(focoAnterior)) focoAnterior.focus();
            }, { once: true });
            bootstrap.Modal.getOrCreateInstance(origen).show();
        }
    }

    // 3. User Portal: Abrir modal de solicitud de stock
    const btnAbrirSolicitud = document.querySelectorAll('.btn-abrir-solicitud');
    const modalSolicitudEl = document.getElementById('modalSolicitarStock');
    let modalSolicitud = null;
    if (modalSolicitudEl && typeof bootstrap !== 'undefined') {
        modalSolicitud = new bootstrap.Modal(modalSolicitudEl);
    }

    btnAbrirSolicitud.forEach(btn => {
        btn.addEventListener('click', function () {
            const prodId = this.getAttribute('data-id');
            const prodCodigo = this.getAttribute('data-codigo');
            const prodNombre = this.getAttribute('data-nombre');
            const stockRaw = this.getAttribute('data-stock');
            const stock = stockRaw !== null && stockRaw.trim() !== '' ? Number(stockRaw) : NaN;
            const stockValido = Number.isSafeInteger(stock) && stock >= 0;

            const idInput = document.getElementById('sol-prod-id');
            const nombreInput = document.getElementById('sol-prod-nombre');
            const cantInput = document.getElementById('sol-cantidad');
            const stockInput = document.getElementById('sol-prod-stock-disp');
            const submitBtn = modalSolicitudEl?.querySelector('button[type=submit]');
            if (stockInput) stockInput.value = stockValido ? String(stock) : 'No disponible';
            if (submitBtn) submitBtn.disabled = !stockValido || stock === 0;

            if (idInput && nombreInput) {
                idInput.value = prodId;
                nombreInput.value = prodCodigo + ' - ' + prodNombre;
                if (cantInput) {
                    cantInput.disabled = !stockValido || stock === 0;
                    if (stockValido) cantInput.max = String(stock);
                    else cantInput.removeAttribute('max');
                    cantInput.value = stockValido && stock > 0 ? String(Math.min(10, stock)) : '';
                }
            }

            if (modalSolicitud) {
                modalSolicitud.show();
            }
        });
    });

    // 4. User Portal: Enviar formulario de solicitud via REST API
    const formSolicitar = document.getElementById('formSolicitarStock');
    if (formSolicitar) {
        formSolicitar.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (formSolicitar.dataset.stfEnviando === 'true') return;
            const cantidadInput = document.getElementById('sol-cantidad');
            if (cantidadInput.disabled || !cantidadInput.checkValidity()) {
                if (!cantidadInput.disabled) cantidadInput.reportValidity();
                return;
            }
            formSolicitar.dataset.stfEnviando = 'true';
            const prodId = document.getElementById('sol-prod-id').value;
            const cantidad = document.getElementById('sol-cantidad').value;

            try {
                const response = await fetch('/api/solicitudes', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    body: JSON.stringify({
                        productoId: parseInt(prodId),
                        cantidad: parseInt(cantidad)
                    })
                });

                const data = await response.json();
                if (response.ok && data.success) {
                    await notificarUsuario('exito', '¡Solicitud exitosa!', 'Tu solicitud está pendiente de aprobación. El stock se descontará únicamente al aprobarla.', modalSolicitudEl);
                    if (modalSolicitud) modalSolicitud.hide();
                    window.location.reload();
                } else {
                    await notificarUsuario('error', 'No se pudo realizar la solicitud', data.message || 'No se pudo radicar la solicitud.', modalSolicitudEl, true);
                }
            } catch (err) {
                console.error('Error al enviar solicitud:', err);
                await notificarUsuario('error', 'Error al procesar la solicitud', 'No se pudo completar la operación. Consulta Mis Solicitudes antes de volver a intentarlo.', modalSolicitudEl, true);
            } finally {
                delete formSolicitar.dataset.stfEnviando;
            }
        });
    }

    // 5. Filtro en vivo para el catálogo de usuario
    const filtroUserProds = document.getElementById('filtro-user-prods');
    const tablaUserProds = document.getElementById('tabla-user-prods');
    if (filtroUserProds && tablaUserProds) {
        filtroUserProds.addEventListener('keyup', function () {
            const query = this.value.toLowerCase().trim();
            const rows = tablaUserProds.querySelectorAll('tbody tr');
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? '' : 'none';
            });
        });
    }

    // 6. User Portal: Modal Editar Mi Perfil (Usuario Sincronizado con BD)
    const modalMiPerfilEl = document.getElementById('modalEditarMiPerfil');
    if (modalMiPerfilEl) {
        modalMiPerfilEl.addEventListener('show.bs.modal', async function () {
            if (modalMiPerfilEl.dataset.stfReabriendo === 'true') return;
            try {
                const res = await fetch('/api/usuarios/perfil');
                const json = await res.json();
                if (res.ok && json.success && json.data) {
                    const elEmail = document.getElementById('perfil-email');
                    const elNombre = document.getElementById('perfil-nombre');
                    const elApellido = document.getElementById('perfil-apellido');
                    const elNumDoc = document.getElementById('perfil-numdoc');
                    const elPass = document.getElementById('perfil-password');
                    if (elEmail) elEmail.value = json.data.email || '';
                    if (elNombre) elNombre.value = json.data.nombre || '';
                    if (elApellido) elApellido.value = json.data.apellido || '';
                    if (elNumDoc) elNumDoc.value = json.data.numeroDocumento || '';
                    if (elPass) elPass.value = '';
                    document.getElementById('perfil-password-actual').value = '';
                    document.getElementById('perfil-password-confirmar').value = '';
                }
            } catch (err) {
                console.error('Error cargando perfil:', err);
            }
        });

        const formMiPerfil = document.getElementById('formEditarMiPerfil');
        if (formMiPerfil) {
            formMiPerfil.addEventListener('submit', async function (e) {
                e.preventDefault();
                if (formMiPerfil.dataset.stfEnviando === 'true') return;
                formMiPerfil.dataset.stfEnviando = 'true';
                const payload = {
                    nombre: document.getElementById('perfil-nombre').value.trim(),
                    apellido: document.getElementById('perfil-apellido').value.trim(),
                    passwordActual: document.getElementById('perfil-password-actual').value,
                    confirmarPassword: document.getElementById('perfil-password-confirmar').value,
                    password: document.getElementById('perfil-password').value
                };

                try {
                    const res = await fetch('/api/usuarios/perfil', {
                        method: 'PUT',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(payload)
                    });
                    const data = await res.json();
                    if (res.ok && data.success) {
                        await notificarUsuario('exito', '¡Perfil actualizado!', 'Tus datos personales se han actualizado correctamente.', modalMiPerfilEl);
                        if (typeof bootstrap !== 'undefined') {
                            const modalInst = bootstrap.Modal.getInstance(modalMiPerfilEl);
                            if (modalInst) modalInst.hide();
                        }
                        window.location.reload();
                    } else {
                        await notificarUsuario('error', 'No se pudo actualizar el perfil', data.message || 'No se pudo actualizar el perfil.', modalMiPerfilEl, true);
                    }
                } catch (err) {
                    console.error(err);
                    await notificarUsuario('error', 'Error al actualizar el perfil', 'No se pudo confirmar la actualización. Inténtalo nuevamente.', modalMiPerfilEl, true);
                } finally {
                    delete formMiPerfil.dataset.stfEnviando;
                }
            });
        }
    }
});
