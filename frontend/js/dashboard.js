/**
 * Módulo de Paneles de Control (Barbero, Administrador y Auditoría)
 */

// ==========================================
// 1. PANEL BARBERO
// ==========================================
async function loadBarberoDashboard() {
    try {
        const today = new Date().toISOString().split('T')[0];
        const dateInput = document.getElementById('barbero-agenda-date');
        const selectedDate = (dateInput && dateInput.value) ? dateInput.value : today;

        const [citasRes, reviewsRes] = await Promise.all([
            apiRequest(`/barberos/mis-citas?fecha=${selectedDate}`),
            apiRequest('/barberos/mis-calificaciones')
        ]);

        // Citas del Barbero
        const citContainer = document.getElementById('barbero-citas-container');
        if (citContainer && citasRes.data) {
            citContainer.innerHTML = citasRes.data.length > 0 ? citasRes.data.map(c => `
                <div class="glass-card rounded-xl p-4 mb-3 flex flex-wrap justify-between items-center gap-4">
                    <div>
                        <div class="flex items-center gap-2">
                            <span class="text-xs font-semibold px-2.5 py-1 rounded-full ${getStatusBadgeClass(c.estado)}">${c.estado}</span>
                            <span class="text-xs text-gray-400 font-mono">Token: ${c.tokenGestion.substring(0, 8)}...</span>
                        </div>
                        <h4 class="text-base font-bold text-white mt-2">${c.nombreCliente} (${c.telefonoCliente})</h4>
                        <p class="text-sm text-yellow-400 font-medium">${c.servicioNombre} - $${Number(c.servicioPrecio).toLocaleString()} (${c.servicioDuracionMin} min)</p>
                        <p class="text-xs text-gray-400">⏰ ${c.hora.substring(0, 5)} hrs ${c.notasCliente ? `| Nota cliente: "${c.notasCliente}"` : ''}</p>
                        ${c.motivoCancelacion ? `<p class="text-xs text-red-400 mt-1 bg-red-950/40 p-1.5 rounded">Cancelado: ${c.motivoCancelacion} (Por: ${c.canceladoPor})</p>` : ''}
                    </div>
                    <div class="flex flex-wrap gap-2">
                        ${c.estado === 'PENDIENTE' ? `
                            <button onclick="updateCitaEstado(${c.id}, 'CONFIRMADA')" class="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white rounded-lg text-xs font-semibold">
                                ✓ Confirmar
                            </button>
                        ` : ''}
                        ${c.estado === 'CONFIRMADA' ? `
                            <button onclick="updateCitaEstado(${c.id}, 'COMPLETADA')" class="px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-semibold">
                                ✓ Marcar Completada
                            </button>
                        ` : ''}
                        ${c.estado !== 'COMPLETADA' && c.estado !== 'CANCELADA' ? `
                            <button onclick="openCancelarModal(${c.id})" class="px-3 py-1.5 bg-rose-900/80 hover:bg-rose-800 text-white rounded-lg text-xs font-semibold">
                                Cancelar
                            </button>
                        ` : ''}
                    </div>
                </div>
            `).join('') : '<p class="text-gray-400 py-8 text-center glass-card rounded-xl">No hay citas registradas para esta fecha.</p>';
        }

        // Reseñas del Barbero
        const revContainer = document.getElementById('barbero-reviews-container');
        if (revContainer && reviewsRes.data) {
            revContainer.innerHTML = reviewsRes.data.length > 0 ? reviewsRes.data.map(r => `
                <div class="glass-card p-3 rounded-lg mb-2">
                    <div class="flex justify-between items-center">
                        <span class="font-semibold text-xs text-white">${r.clienteNombre}</span>
                        <span class="text-yellow-400 text-xs font-bold">${'★'.repeat(r.puntuacion)}</span>
                    </div>
                    <p class="text-xs text-gray-300 mt-1.5">"${r.comentario || 'Sin comentario'}"</p>
                    <p class="text-[10px] text-gray-500 mt-1 font-mono">${new Date(r.fecha).toLocaleDateString()}</p>
                </div>
            `).join('') : '<p class="text-gray-400 text-xs py-4 text-center">Sin calificaciones registradas aún.</p>';
        }
    } catch (e) {
        console.error('Error cargando panel de barbero:', e);
    }
}

async function updateCitaEstado(citaId, estado) {
    try {
        await apiRequest(`/citas/${citaId}/estado`, {
            method: 'PUT',
            body: JSON.stringify({ estado })
        });
        showToast('Estado de la cita actualizado', 'success');
        loadBarberoDashboard();
    } catch (e) {}
}

function openCancelarModal(citaId) {
    document.getElementById('cancelar-cita-id').value = citaId;
    document.getElementById('cancelar-cita-modal').classList.remove('hidden');
}

async function submitCancelarCita(e) {
    e.preventDefault();
    const citaId = document.getElementById('cancelar-cita-id').value;
    const motivo = document.getElementById('cancelar-motivo').value;

    try {
        await apiRequest(`/citas/${citaId}/estado`, {
            method: 'PUT',
            body: JSON.stringify({
                estado: 'CANCELADA',
                motivoCancelacion: motivo
            })
        });
        showToast('Cita cancelada correctamente', 'info');
        document.getElementById('cancelar-cita-modal').classList.add('hidden');
        loadBarberoDashboard();
    } catch (e) {}
}

// ==========================================
// 2. PANEL ADMINISTRADOR
// ==========================================
async function loadAdminDashboard() {
    try {
        const [metricasRes, auditRes, serviciosRes, barberosRes, usuariosRes] = await Promise.all([
            apiRequest('/admin/metricas'),
            apiRequest('/admin/auditoria?size=15'),
            apiRequest('/servicios'),
            apiRequest('/barberos'),
            apiRequest('/admin/usuarios')
        ]);

        // Métricas
        if (metricasRes.data) {
            document.getElementById('metric-usuarios').textContent = metricasRes.data.totalUsuarios || 0;
            document.getElementById('metric-citas').textContent = metricasRes.data.totalCitas || 0;
            document.getElementById('metric-auditorias').textContent = metricasRes.data.totalAuditorias || 0;
        }

        // Auditoría de Seguridad (En vivo)
        const auditTable = document.getElementById('admin-audit-table-body');
        if (auditTable && auditRes.data && auditRes.data.content) {
            auditTable.innerHTML = auditRes.data.content.map(a => `
                <tr class="border-b border-slate-800 hover:bg-slate-800/40 text-xs">
                    <td class="p-3 font-mono text-gray-400">${new Date(a.timestamp).toLocaleString()}</td>
                    <td class="p-3"><span class="px-2 py-0.5 rounded ${getAuditBadgeClass(a.eventType)}">${a.eventType}</span></td>
                    <td class="p-3 text-slate-300 font-semibold">${a.principalEmail}</td>
                    <td class="p-3 text-gray-400 font-mono">${a.targetResource}</td>
                    <td class="p-3 text-slate-300">${a.details}</td>
                    <td class="p-3 font-mono text-gray-500">${a.ipAddress}</td>
                </tr>
            `).join('');
        }

        // Servicios (CRUD)
        const servTable = document.getElementById('admin-servicios-list');
        if (servTable && serviciosRes.data) {
            servTable.innerHTML = serviciosRes.data.map(s => `
                <div class="glass-card p-4 rounded-xl flex justify-between items-center mb-3">
                    <div class="flex items-center gap-3">
                        <img src="${s.imagenUrl || 'https://images.unsplash.com/photo-1599351431202-1e0f0137899a?auto=format&fit=crop&w=150&q=80'}" class="w-12 h-12 rounded-lg object-cover">
                        <div>
                            <h4 class="font-bold text-white">${s.nombre}</h4>
                            <p class="text-xs text-yellow-400">$${Number(s.precio).toLocaleString()} | ${s.duracionMin} min</p>
                        </div>
                    </div>
                    <button onclick="deleteServicio(${s.id})" class="px-3 py-1 bg-rose-900 hover:bg-rose-800 text-rose-200 text-xs rounded-lg">Desactivar</button>
                </div>
            `).join('');
        }

        // Usuarios y Roles
        const userTable = document.getElementById('admin-usuarios-table-body');
        if (userTable && usuariosRes.data) {
            userTable.innerHTML = usuariosRes.data.map(u => `
                <tr class="border-b border-slate-800 text-xs">
                    <td class="p-3 font-semibold text-white">${u.nombre}</td>
                    <td class="p-3 text-gray-400">${u.email}</td>
                    <td class="p-3"><span class="px-2 py-0.5 rounded bg-yellow-500/10 text-yellow-400 font-bold">${u.rol}</span></td>
                    <td class="p-3">
                        <select onchange="changeUserRole(${u.id}, this.value)" class="bg-slate-900 border border-slate-700 text-white rounded px-2 py-1 text-xs">
                            <option value="BARBERO" ${u.rol === 'BARBERO' ? 'selected' : ''}>BARBERO</option>
                            <option value="ADMIN" ${u.rol === 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                        </select>
                    </td>
                </tr>
            `).join('');
        }
    } catch (e) {
        console.error('Error en admin dashboard:', e);
    }
}

async function changeUserRole(userId, newRole) {
    if (!confirm(`¿Confirmas que deseas cambiar el rol de este usuario a ${newRole}? Esta acción quedará registrada en la auditoría de seguridad.`)) {
        return;
    }

    try {
        await apiRequest(`/admin/usuarios/${userId}/rol`, {
            method: 'PUT',
            body: JSON.stringify({ rol: newRole })
        });
        showToast('Rol de usuario actualizado y auditado', 'success');
        loadAdminDashboard();
    } catch (e) {}
}

async function deleteServicio(id) {
    if (!confirm('¿Desea desactivar este servicio?')) return;
    try {
        await apiRequest(`/servicios/${id}`, { method: 'DELETE' });
        showToast('Servicio desactivado', 'info');
        loadAdminDashboard();
    } catch (e) {}
}

// Visual Helpers
function getStatusBadgeClass(status) {
    switch (status) {
        case 'PENDIENTE': return 'badge-pending';
        case 'CONFIRMADA': return 'badge-confirmed';
        case 'COMPLETADA': return 'badge-completed';
        case 'CANCELADA': return 'badge-cancelled';
        default: return 'bg-gray-800 text-gray-300';
    }
}

function getAuditBadgeClass(type) {
    switch (type) {
        case 'LOGIN_FAILED': return 'bg-red-900/60 text-red-300 font-bold';
        case 'ROLE_CHANGED': return 'bg-purple-900/60 text-purple-300 font-bold';
        case 'APPOINTMENT_CANCELLED': return 'bg-orange-900/60 text-orange-300 font-bold';
        case 'LOGIN_SUCCESS': return 'bg-emerald-900/60 text-emerald-300';
        default: return 'bg-slate-800 text-slate-300';
    }
}
