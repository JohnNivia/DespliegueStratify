/**
 * STRATIFY - Admin Panel Controller
 * REST API Client for Products, Users, Profile and Request Management
 */

'use strict';

document.addEventListener('DOMContentLoaded', function () {

    // Diálogo exclusivo del administrador. Espera el cierre antes de continuar.
    const dialogo = document.getElementById('modalNotificacionAdmin');
    const ventana = bootstrap.Modal.getOrCreateInstance(dialogo);
    let ocupado = false;
    async function mostrarDialogo(titulo, mensaje, tipo, confirmar = false) {
        const anterior = document.querySelector('.modal.show:not(#modalNotificacionAdmin)');
        const foco = document.activeElement;
        if (anterior) {
            await new Promise(resolve => {
                anterior.addEventListener('hidden.bs.modal', resolve, {once: true});
                bootstrap.Modal.getOrCreateInstance(anterior).hide();
            });
        }
        dialogo.querySelector('#adminNotificacionTitulo').textContent = titulo;
        dialogo.querySelector('#adminNotificacionMensaje').textContent = mensaje;
        const icono = dialogo.querySelector('.stf-notificacion-icono');
        icono.className = 'stf-notificacion-icono mx-auto mb-3 ' + tipo;
        icono.firstElementChild.className = 'bi ' + ({exito:'bi-check-lg', error:'bi-x-lg', aviso:'bi-exclamation-lg'}[tipo]);
        const aceptar = dialogo.querySelector('#adminNotificacionAceptar');
        const cancelar = dialogo.querySelector('#adminNotificacionCancelar');
        cancelar.classList.toggle('d-none', !confirmar);
        const resultado = await new Promise(resolve => {
            let decision = false;
            aceptar.onclick = () => { decision = true; ventana.hide(); };
            cancelar.onclick = () => { ventana.hide(); };
            dialogo.addEventListener('shown.bs.modal', () => (confirmar ? cancelar : aceptar).focus(), {once:true});
            dialogo.addEventListener('hidden.bs.modal', () => {
                aceptar.onclick = cancelar.onclick = null;
                resolve(decision);
            }, {once:true});
            ventana.show();
        });
        if (anterior && tipo !== 'exito') {
            anterior.dataset.stfReabriendo = 'true';
            await new Promise(resolve => {
                anterior.addEventListener('shown.bs.modal', resolve, {once:true});
                bootstrap.Modal.getOrCreateInstance(anterior).show();
            });
            delete anterior.dataset.stfReabriendo;
        }
        if (foco && foco.isConnected && (!anterior || tipo !== 'exito')) foco.focus();
        return resultado;
    }
    const confirmarAdmin = mensaje => mostrarDialogo('Confirmar operación', mensaje, 'aviso', true);
    const errorAdmin = mensaje => mostrarDialogo('No se pudo completar la operación', mensaje, 'error');
    const exitoAdmin = mensaje => mostrarDialogo('¡Operación exitosa!', mensaje, 'exito');


    // 1. Filtro en vivo de productos
    const inputFiltro = document.getElementById('filtro-productos');
    const tablaProductos = document.getElementById('tabla-productos');
    if (inputFiltro && tablaProductos) {
        inputFiltro.addEventListener('keyup', function () {
            const query = this.value.toLowerCase().trim();
            const rows = tablaProductos.querySelectorAll('tbody tr');
            rows.forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? '' : 'none';
            });
        });
    }

    // 2. Crear nuevo producto vía REST API
    const formNuevoProducto = document.getElementById('formNuevoProducto');
    const modalEl = document.getElementById('modalNuevoProducto');
    let modalNuevoProd = null;
    if (modalEl && typeof bootstrap !== 'undefined') {
        modalNuevoProd = new bootstrap.Modal(modalEl);
    }

    if (formNuevoProducto) {
        formNuevoProducto.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (ocupado) return;
            ocupado = true;
            try {

                const codigo = document.getElementById('p-codigo').value.trim();
                const nombre = document.getElementById('p-nombre').value.trim();
                const costo = parseFloat(document.getElementById('p-costo').value);
                const stock = parseInt(document.getElementById('p-stock').value);
                const unidadId = parseInt(document.getElementById('p-unidad').value);
                const proveedorId = parseInt(document.getElementById('p-proveedor').value);
                const ubicacionId = parseInt(document.getElementById('p-ubicacion').value);

                const payload = {
                    codigoProducto: codigo,
                    nombreProducto: nombre,
                    costoUnitario: costo,
                    stock: stock,
                    unidadMedidaId: unidadId,
                    proveedorId: proveedorId,
                    ubicacionAlmacenId: ubicacionId,
                    estado: true
                };

                try {
                    const res = await fetch('/api/productos', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(payload)
                    });

                    const data = await res.json();
                    if (res.ok && data.success) {
                        await exitoAdmin('Producto guardado y sincronizado con la base de datos');
                        window.location.reload();
                    } else {
                        await errorAdmin('Error: ' + (data.message || 'No se pudo guardar el producto'));
                    }
                } catch (err) {
                    console.error(err);
                    await errorAdmin('Ocurrió un error al conectar con el servidor.');
                }
            } finally { ocupado = false; }
        });
    }

    // 3. Modal Editar Producto
    const modalEditarProdEl = document.getElementById('modalEditarProducto');
    let modalEditarProd = null;
    if (modalEditarProdEl && typeof bootstrap !== 'undefined') {
        modalEditarProd = new bootstrap.Modal(modalEditarProdEl);
    }

    document.querySelectorAll('.btn-editar-prod').forEach(btn => {
        btn.addEventListener('click', function () {
            document.getElementById('edit-p-id').value = this.getAttribute('data-id');
            document.getElementById('edit-p-codigo').value = this.getAttribute('data-codigo');
            document.getElementById('edit-p-nombre').value = this.getAttribute('data-nombre');
            document.getElementById('edit-p-costo').value = this.getAttribute('data-costo');
            document.getElementById('edit-p-stock').value = this.getAttribute('data-stock');

            const unidad = this.getAttribute('data-unidad');
            if (unidad) document.getElementById('edit-p-unidad').value = unidad;

            const prov = this.getAttribute('data-proveedor');
            if (prov) document.getElementById('edit-p-proveedor').value = prov;

            const ubic = this.getAttribute('data-ubicacion');
            if (ubic) document.getElementById('edit-p-ubicacion').value = ubic;

            if (modalEditarProd) modalEditarProd.show();
        });
    });

    const formEditarProducto = document.getElementById('formEditarProducto');
    if (formEditarProducto) {
        formEditarProducto.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (ocupado) return;
            ocupado = true;
            try {
                const id = document.getElementById('edit-p-id').value;

                const payload = {
                    codigoProducto: document.getElementById('edit-p-codigo').value.trim(),
                    nombreProducto: document.getElementById('edit-p-nombre').value.trim(),
                    costoUnitario: parseFloat(document.getElementById('edit-p-costo').value),
                    stock: parseInt(document.getElementById('edit-p-stock').value),
                    unidadMedidaId: parseInt(document.getElementById('edit-p-unidad').value),
                    proveedorId: parseInt(document.getElementById('edit-p-proveedor').value),
                    ubicacionAlmacenId: parseInt(document.getElementById('edit-p-ubicacion').value),
                    estado: true
                };

                try {
                    const res = await fetch(`/api/productos/${id}`, {
                        method: 'PUT',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(payload)
                    });
                    const data = await res.json();
                    if (res.ok && data.success) {
                        await exitoAdmin('Producto actualizado correctamente en base de datos');
                        window.location.reload();
                    } else {
                        await errorAdmin('Error: ' + (data.message || 'No se pudo actualizar'));
                    }
                } catch (err) {
                    console.error(err);
                    await errorAdmin('Error al comunicarse con el servidor');
                }
            } finally { ocupado = false; }
        });
    }

    // 4. Alternar estado de producto (Activo / Inactivo)
    document.querySelectorAll('.btn-cambiar-estado').forEach(btn => {
        btn.addEventListener('click', async function () {
            if (ocupado) return;
            ocupado = true;
            try {
                const id = this.getAttribute('data-id');
                const estadoActual = (this.getAttribute('data-estado') === 'true');
                const nuevoEstado = !estadoActual;

                if (await confirmarAdmin(`¿Deseas ${nuevoEstado ? 'habilitar' : 'deshabilitar'} este producto?`)) {
                    try {
                        const res = await fetch(`/api/productos/${id}/estado?activo=${nuevoEstado}`, {
                            method: 'PATCH'
                        });
                        const data = await res.json();
                        if (res.ok && data.success) {
                            await exitoAdmin(`Producto ${nuevoEstado ? "habilitado" : "deshabilitado"} correctamente.`);
                            window.location.reload();
                        } else {
                            await errorAdmin(data.message || 'Error al actualizar estado');
                        }
                    } catch (err) {
                        console.error(err);
                        await errorAdmin('Error de conexión');
                    }
                }
            } finally { ocupado = false; }
        });
    });

    // 5. Eliminar producto
    document.querySelectorAll('.btn-eliminar-producto').forEach(btn => {
        btn.addEventListener('click', async function () {
            if (ocupado) return;
            ocupado = true;
            try {
                const id = this.getAttribute('data-id');
                if (await confirmarAdmin('¿Estás seguro de eliminar este producto? Esta acción lo borrará de la base de datos.')) {
                    try {
                        const res = await fetch(`/api/productos/${id}`, {
                            method: 'DELETE'
                        });
                        const data = await res.json();
                        if (res.ok && data.success) {
                            await exitoAdmin('Producto eliminado correctamente.');
                            window.location.reload();
                        } else {
                            await errorAdmin(data.message || 'Error al eliminar');
                        }
                    } catch (err) {
                        console.error(err);
                        await errorAdmin('Error al procesar la eliminación');
                    }
                }
            } finally { ocupado = false; }
        });
    });

    // 6. Crear Usuario desde el panel de Administrador
    const formCrearUserAdmin = document.getElementById('formCrearUsuarioAdmin');
    const modalCrearUserEl = document.getElementById('modalCrearUsuarioAdmin');
    let modalCrearUser = null;
    if (modalCrearUserEl && typeof bootstrap !== 'undefined') {
        modalCrearUser = new bootstrap.Modal(modalCrearUserEl);
    }

    if (formCrearUserAdmin) {
        formCrearUserAdmin.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (ocupado) return;
            ocupado = true;
            try {
                const payload = {
                    nombre: document.getElementById('admin-user-nombre').value.trim(),
                    apellido: document.getElementById('admin-user-apellido').value.trim(),
                    email: document.getElementById('admin-user-email').value.trim(),
                    password: document.getElementById('admin-user-pass').value,
                    tipoDocumentoId: parseInt(document.getElementById('admin-user-tipodoc').value),
                    numeroDocumento: document.getElementById('admin-user-numdoc').value.trim(),
                    rolId: parseInt(document.getElementById('admin-user-rol').value)
                };

                try {
                    const res = await fetch('/api/usuarios', {
                        method: 'POST',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(payload)
                    });
                    const data = await res.json();
                    if (res.ok && data.success) {
                        await exitoAdmin('Usuario creado exitosamente');
                        window.location.reload();
                    } else {
                        await errorAdmin('Error: ' + (data.message || 'No se pudo crear el usuario'));
                    }
                } catch (err) {
                    console.error(err);
                    await errorAdmin('Error al crear usuario');
                }
            } finally { ocupado = false; }
        });
    }

    // 7. Modal Editar Usuario
    const modalEditUserEl = document.getElementById('modalEditarUsuarioAdmin');
    let modalEditUser = null;
    if (modalEditUserEl && typeof bootstrap !== 'undefined') {
        modalEditUser = new bootstrap.Modal(modalEditUserEl);
    }

    document.querySelectorAll('.btn-editar-usuario').forEach(btn => {
        btn.addEventListener('click', function () {
            document.getElementById('edit-user-id').value = this.getAttribute('data-id');
            document.getElementById('edit-user-nombre').value = this.getAttribute('data-nombre');
            document.getElementById('edit-user-apellido').value = this.getAttribute('data-apellido');
            document.getElementById('edit-user-email').value = this.getAttribute('data-email');
            document.getElementById('edit-user-numdoc').value = this.getAttribute('data-numdoc');


            const tipoDoc = this.getAttribute('data-tipodoc');
            if (tipoDoc) document.getElementById('edit-user-tipodoc').value = tipoDoc;

            const rol = this.getAttribute('data-rol');
            if (rol) document.getElementById('edit-user-rol').value = rol;

            if (modalEditUser) modalEditUser.show();
        });
    });

    const formEditUserAdmin = document.getElementById('formEditarUsuarioAdmin');
    if (formEditUserAdmin) {
        formEditUserAdmin.addEventListener('submit', async function (e) {
            e.preventDefault();
            if (ocupado) return;
            ocupado = true;
            try {
                const id = document.getElementById('edit-user-id').value;
                const payload = {
                    nombre: document.getElementById('edit-user-nombre').value.trim(),
                    apellido: document.getElementById('edit-user-apellido').value.trim(),

                    tipoDocumentoId: parseInt(document.getElementById('edit-user-tipodoc').value),
                    rolId: parseInt(document.getElementById('edit-user-rol').value)
                };

                try {
                    const res = await fetch(`/api/usuarios/${id}`, {
                        method: 'PUT',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(payload)
                    });
                    const data = await res.json();
                    if (res.ok && data.success) {
                        await exitoAdmin('Usuario actualizado exitosamente');
                        window.location.reload();
                    } else {
                        await errorAdmin('Error: ' + (data.message || 'No se pudo actualizar'));
                    }
                } catch (err) {
                    console.error(err);
                    await errorAdmin('Error al comunicarse con el servidor');
                }
            } finally { ocupado = false; }
        });
    }

    // 8. Alternar estado de Usuario (Habilitar / Inhabilitar)
    document.querySelectorAll('.btn-cambiar-usuario').forEach(btn => {
        btn.addEventListener('click', async function () {
            if (ocupado) return;
            ocupado = true;
            try {
                const id = this.getAttribute('data-id');
                const estadoActual = (this.getAttribute('data-estado') === 'true');
                const nuevoEstado = !estadoActual;

                if (await confirmarAdmin(`¿Deseas ${nuevoEstado ? 'habilitar' : 'deshabilitar'} la cuenta de este usuario?`)) {
                    try {
                        const res = await fetch(`/api/usuarios/${id}/estado?activo=${nuevoEstado}`, {
                            method: 'PATCH'
                        });
                        const data = await res.json();
                        if (res.ok && data.success) {
                            await exitoAdmin(`Usuario ${nuevoEstado ? "habilitado" : "deshabilitado"} correctamente.`);
                            window.location.reload();
                        } else {
                            await errorAdmin(data.message || 'Error al actualizar usuario');
                        }
                    } catch (err) {
                        console.error(err);
                        await errorAdmin('Error de conexión');
                    }
                }
            } finally { ocupado = false; }
        });
    });

    // Eliminar usuario mediante el endpoint existente.
    document.querySelectorAll('.btn-eliminar-usuario').forEach(btn => {
        btn.addEventListener('click', async function () {
            if (ocupado) return;
            ocupado = true;
            try {
                const id = this.dataset.id;
                if (!await confirmarAdmin('¿Deseas eliminar permanentemente este usuario? Esta acción no se puede deshacer.')) return;
                try {
                    const res = await fetch(`/api/usuarios/${id}`, {method:'DELETE'});
                    const data = await res.json();
                    if (res.ok && data.success) {
                        await exitoAdmin('Usuario eliminado correctamente.');
                        window.location.reload();
                    } else {
                        await errorAdmin(data.message || 'No se pudo eliminar el usuario.');
                    }
                } catch (err) {
                    console.error(err);
                    await errorAdmin('No se pudo eliminar el usuario. Verifica si tiene registros asociados o si existe un error de conexión.');
                }
            } finally { ocupado = false; }
        });
    });

    // 9. Modal Editar Mi Perfil (Sincronizado)
    const modalMiPerfilEl = document.getElementById('modalEditarMiPerfil');
    if (modalMiPerfilEl) {
        modalMiPerfilEl.addEventListener('show.bs.modal', async function () {
            if (modalMiPerfilEl.dataset.stfReabriendo === 'true') return;
            try {
                const res = await fetch('/api/usuarios/perfil');
                const json = await res.json();
                if (res.ok && json.success && json.data) {
                    document.getElementById('perfil-email').value = json.data.email || '';
                    document.getElementById('perfil-nombre').value = json.data.nombre || '';
                    document.getElementById('perfil-apellido').value = json.data.apellido || '';
                    document.getElementById('perfil-numdoc').value = json.data.numeroDocumento || '';
                    document.getElementById('perfil-password').value = '';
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
                if (ocupado) return;
                ocupado = true;
                try {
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
                            await exitoAdmin('¡Tu perfil ha sido actualizado con éxito en la base de datos!');
                            window.location.reload();
                        } else {
                            await errorAdmin('Error: ' + (data.message || 'No se pudo actualizar el perfil'));
                        }
                    } catch (err) {
                        console.error(err);
                        await errorAdmin('Error de conexión');
                    }
                } finally { ocupado = false; }
            });
        }
    }

    // 10. Aprobar / Rechazar Solicitudes
    document.querySelectorAll('.btn-aprobar-sol').forEach(btn => {
        btn.addEventListener('click', async function () {
            if (ocupado) return;
            ocupado = true;
            try {
                const id = this.getAttribute('data-id');
                if (await confirmarAdmin('¿Confirmas la aprobación de esta solicitud? Se confirmará la salida de mercadería.')) {
                    try {
                        const res = await fetch(`/api/solicitudes/${id}/estado?estado=APROBADA`, {
                            method: 'PATCH'
                        });
                        const data = await res.json();
                        if (res.ok && data.success) {
                            await exitoAdmin('Solicitud aprobada correctamente.');
                            window.location.reload();
                        } else {
                            await errorAdmin(data.message || 'Error al aprobar solicitud');
                        }
                    } catch (err) {
                        console.error(err);
                        await errorAdmin('Error de conexión');
                    }
                }
            } finally { ocupado = false; }
        });
    });

    document.querySelectorAll('.btn-rechazar-sol').forEach(btn => {
        btn.addEventListener('click', async function () {
            if (ocupado) return;
            ocupado = true;
            try {
                const id = this.getAttribute('data-id');
                if (await confirmarAdmin('¿Deseas rechazar esta solicitud? El stock descontado será reintegrado automáticamente al inventario.')) {
                    try {
                        const res = await fetch(`/api/solicitudes/${id}/estado?estado=RECHAZADA`, {
                            method: 'PATCH'
                        });
                        const data = await res.json();
                        if (res.ok && data.success) {
                            await exitoAdmin('Solicitud rechazada y stock devuelto al inventario.');
                            window.location.reload();
                        } else {
                            await errorAdmin(data.message || 'Error al rechazar solicitud');
                        }
                    } catch (err) {
                        console.error(err);
                        await errorAdmin('Error de conexión');
                    }
                }
            } finally { ocupado = false; }
        });
    });

    // 11. Cargar registros de historial al abrir tab de auditoría
    const historialTab = document.getElementById('historial-tab');
    if (historialTab) {
        historialTab.addEventListener('shown.bs.tab', async function () {
            const adminContainer = document.getElementById('historial-admin-container');
            if (adminContainer) {
                adminContainer.textContent = 'Cargando auditoría administrativa...';
                try {
                    const respuesta = await fetch('/api/historial/admin');
                    if (!respuesta.ok) throw new Error('HTTP ' + respuesta.status);
                    const auditoria = await respuesta.json();
                    if (!auditoria.success || !Array.isArray(auditoria.data)) throw new Error('Respuesta inválida');
                    if (!auditoria.data.length) {
                        adminContainer.textContent = 'Todavía no hay acciones registradas.';
                    } else {
                        adminContainer.innerHTML = '<div class="table-responsive"><table class="table table-stratify table-hover mb-0"><thead><tr><th>Fecha / Hora</th><th>Administrador / Actor</th><th>Acción</th><th>Registro afectado</th></tr></thead><tbody></tbody></table></div>';
                        const tbody = adminContainer.querySelector('tbody');
                        auditoria.data.forEach(evento => {
                            const fila = tbody.insertRow();
                            [evento.fechaHora ? evento.fechaHora.replace('T', ' ').substring(0, 19) : '', evento.usuario, evento.accion, evento.afectado].forEach(valor => {
                                fila.insertCell().textContent = valor ?? '';
                            });
                        });
                    }
                } catch (error) {
                    adminContainer.textContent = 'No se pudo cargar la auditoría administrativa.';
                }
            }
            const container = document.getElementById('historial-container');
            if (!container) return;

            try {
                const res = await fetch('/api/historial/cambios');
                const json = await res.json();

                if (json.success && Array.isArray(json.data) && json.data.length > 0) {
                    let html = `
                        <div class="table-responsive">
                            <table class="table table-stratify table-hover mb-0">
                                <thead>
                                    <tr>
                                        <th>Fecha / Hora</th>
                                        <th>Acción</th>
                                        <th>Usuario</th>
                                        <th>Producto</th>
                                        <th>Stock Anterior</th>
                                        <th>Modificación</th>
                                        <th>Stock Nuevo</th>
                                        <th>Detalles</th>
                                    </tr>
                                </thead>
                                <tbody>
                    `;
                    json.data.forEach(h => {
                        const fecha = h.fechaHora ? h.fechaHora.replace('T', ' ').substring(0, 16) : 'N/A';
                        const usuario = h.usuario ? (h.usuario.nombre + ' ' + h.usuario.apellido) : 'Admin';
                        const producto = h.producto ? h.producto.nombreProducto : 'N/A';
                        const delta = h.cantidadModificada > 0 ? `+${h.cantidadModificada}` : h.cantidadModificada;
                        html += `
                            <tr>
                                <td class="small text-secondary">${fecha}</td>
                                <td><span class="badge badge-gold">${h.accion}</span></td>
                                <td class="small text-white">${usuario}</td>
                                <td class="fw-bold text-white">${producto}</td>
                                <td>${h.stockAnterior}</td>
                                <td class="fw-bold ${h.cantidadModificada >= 0 ? 'text-success' : 'text-danger'}">${delta}</td>
                                <td class="fw-bold text-warning">${h.stockNuevo}</td>
                                <td class="small text-secondary">${h.descripcion || ''}</td>
                            </tr>
                        `;
                    });
                    html += `</tbody></table></div>`;
                    container.innerHTML = html;
                } else {
                    container.innerHTML = `<p class="text-secondary small">No hay eventos recientes en la bitácora de cambios.</p>`;
                }
            } catch (err) {
                console.error(err);
                container.innerHTML = `<p class="text-danger small">Error al cargar historial desde la REST API.</p>`;
            }
        });
    }
});
