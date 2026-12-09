/**
 * STRATIFY - Portal Proveedores Client Script
 * REST API Client for supplier operations
 */

'use strict';

document.addEventListener('DOMContentLoaded', function () {

    // 1. Filtro en vivo de suministros
    const inputFiltro = document.getElementById('filtro-proveedor-prods');
    const tablaProds = document.getElementById('tabla-prods-proveedor');
    if (inputFiltro && tablaProds) {
        inputFiltro.addEventListener('keyup', function () {
            const query = this.value.toLowerCase().trim();
            const rows = tablaProds.querySelectorAll('tbody tr');
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? '' : 'none';
            });
        });
    }

    // 2. Notificaciones propias de Stratify, sin diálogos nativos.
    const avisoEl = document.getElementById('modalNotificacionProveedor');
    const aceptar = document.getElementById('notificacionProveedorAceptar');
    const cancelar = document.getElementById('notificacionProveedorCancelar');
    const perfilEl = document.getElementById('modalEditarMiPerfil');
    const formPerfil = document.getElementById('formEditarMiPerfil');
    let ocupado = false;
    let perfilCargado = false;
    let reabriendoPerfil = false;

    function cerrarModal(el) {
        if (!el || !el.classList.contains('show')) return Promise.resolve();
        return new Promise(resolve => {
            el.addEventListener('hidden.bs.modal', resolve, { once: true });
            bootstrap.Modal.getOrCreateInstance(el).hide();
        });
    }

    async function notificar(tipo, titulo, mensaje, confirmar = false, origen = null, reabrir = false) {
        const foco = document.activeElement;
        const abierto = origen && origen.classList.contains('show');
        await cerrarModal(origen);
        const icono = document.getElementById('notificacionProveedorIcono');
        icono.className = 'stf-notificacion-icono mx-auto mb-3 ' + tipo;
        icono.querySelector('i').className = 'bi ' + ({ exito: 'bi-check-lg', error: 'bi-x-lg', aviso: 'bi-exclamation-lg' }[tipo]);
        document.getElementById('notificacionProveedorTitulo').textContent = titulo;
        document.getElementById('notificacionProveedorMensaje').textContent = mensaje;
        cancelar.hidden = !confirmar;
        const modal = bootstrap.Modal.getOrCreateInstance(avisoEl);
        const respuesta = await new Promise(resolve => {
            let decision = false;
            const finalizar = valor => {
                decision = valor;
                aceptar.disabled = cancelar.disabled = true;
                modal.hide();
            };
            aceptar.onclick = () => finalizar(true);
            cancelar.onclick = () => finalizar(false);
            aceptar.disabled = cancelar.disabled = true;
            avisoEl.addEventListener('shown.bs.modal', () => {
                aceptar.disabled = cancelar.disabled = false;
                (confirmar ? cancelar : aceptar).focus();
            }, { once: true });
            avisoEl.addEventListener('hidden.bs.modal', () => {
                aceptar.onclick = cancelar.onclick = null;
                resolve(decision);
            }, { once: true });
            modal.show();
        });
        if (reabrir && abierto) {
            reabriendoPerfil = true;
            await new Promise(resolve => {
                origen.addEventListener('shown.bs.modal', () => {
                    reabriendoPerfil = false;
                    if (foco && origen.contains(foco)) foco.focus();
                    resolve();
                }, { once: true });
                bootstrap.Modal.getOrCreateInstance(origen).show();
            });
        } else if (foco && foco.isConnected && !origen) {
            foco.focus();
        }
        return respuesta;
    }

    // Bloqueo compartido para impedir operaciones simultáneas y dobles envíos.
    async function procesarSolicitud(boton, estado) {
        if (ocupado) return;
        ocupado = true;
        const aprobar = estado === 'APROBADA';
        const id = boton.getAttribute('data-id');
        try {
            const aceptado = await notificar('aviso', aprobar ? '¿Aprobar despacho?' : '¿Rechazar solicitud?',
                aprobar ? '¿Confirmas el despacho de esta solicitud?' : '¿Deseas rechazar este requerimiento de mercadería?', true);
            if (!aceptado) return;
            const res = await fetch(`/api/solicitudes/${id}/estado?estado=${estado}`, { method: 'PATCH' });
            const data = await res.json();
            if (res.ok && data.success) {
                await notificar('exito', aprobar ? '¡Despacho aprobado!' : '¡Solicitud rechazada!',
                    aprobar ? 'La solicitud de despacho ha sido aprobada correctamente.' : 'El requerimiento ha sido rechazado correctamente.');
                window.location.reload();
            } else {
                await notificar('error', 'No se pudo procesar la solicitud', data.message || 'El servidor no pudo completar la operación.');
            }
        } catch (err) {
            console.error(err);
            await notificar('error', 'Error de conexión', 'No se pudo confirmar el resultado. Revisa el estado de la solicitud antes de volver a intentarlo.');
        } finally {
            ocupado = false;
        }
    }
    document.querySelectorAll('.btn-aprobar-sol').forEach(btn => {
        btn.addEventListener('click', () => procesarSolicitud(btn, 'APROBADA'));
    });
    document.querySelectorAll('.btn-rechazar-sol').forEach(btn => {
        btn.addEventListener('click', () => procesarSolicitud(btn, 'RECHAZADA'));
    });

    // 3. Perfil: conservar los datos ingresados cuando falle el guardado.
    if (perfilEl && formPerfil) {
        const guardar = formPerfil.querySelector('button[type="submit"]');
        perfilEl.addEventListener('show.bs.modal', () => {
            if (!reabriendoPerfil) { perfilCargado = false; guardar.disabled = true; }
        });
        perfilEl.addEventListener('shown.bs.modal', async function () {
            if (reabriendoPerfil || ocupado) return;
            ocupado = true;
            perfilCargado = false;
            guardar.disabled = true;
            try {
                const res = await fetch('/api/usuarios/perfil');
                const json = await res.json();
                if (!res.ok || !json.success || !json.data) {
                    await notificar('error', 'No se pudo cargar el perfil', json.message || 'Vuelve a abrir el formulario.', false, perfilEl);
                    return;
                }
                for (const [id, clave] of Object.entries({ 'perfil-email': 'email', 'perfil-nombre': 'nombre', 'perfil-apellido': 'apellido', 'perfil-numdoc': 'numeroDocumento' })) {
                    document.getElementById(id).value = json.data[clave] || '';
                }
                document.getElementById('perfil-password').value = '';
                    document.getElementById('perfil-password-actual').value = '';
                    document.getElementById('perfil-password-confirmar').value = '';
                perfilCargado = true;
            } catch (err) {
                console.error(err);
                await notificar('error', 'Error al cargar el perfil', 'No se pudo consultar tu información. Vuelve a abrir el formulario.', false, perfilEl);
            } finally {
                ocupado = false;
                guardar.disabled = !perfilCargado;
            }
        });
        formPerfil.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (ocupado || !perfilCargado || !formPerfil.reportValidity()) return;
            ocupado = true;
            guardar.disabled = true;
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
                    await notificar('exito', '¡Perfil actualizado!', 'Tus datos personales se han actualizado correctamente.', false, perfilEl);
                    window.location.reload();
                } else {
                    await notificar('error', 'No se pudo actualizar el perfil', data.message || 'No se pudieron guardar los cambios.', false, perfilEl, true);
                }
            } catch (err) {
                console.error(err);
                await notificar('error', 'Error de conexión', 'No se pudo confirmar la actualización del perfil.', false, perfilEl, true);
            } finally {
                ocupado = false;
                guardar.disabled = !perfilCargado;
            }
        });
    }
});
