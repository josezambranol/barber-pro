/**
 * Módulo de Paneles de Control (Barbero, Administrador y Auditoría)
 * Interfaz limpia, profesional y sin emojis.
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
                <div class="clean-card p-5 mb-4 flex flex-wrap justify-between items-center gap-4">
                    <div>
                        <div class="flex items-center gap-2">
                            <span class="text-xs font-semibold px-2.5 py-1 rounded-full ${getStatusBadgeClass(c.estado)}">${c.estado}</span>
                            <span class="text-xs text-slate-400 font-mono">Token: ${c.tokenGestion.substring(0, 8)}...</span>
                        </div>
                        <h4 class="text-base font-bold text-white mt-2">${c.nombreCliente} (${c.telefonoCliente})</h4>
                        <p class="text-sm text-gold-400 font-medium">${c.servicioNombre} - $${Number(c.servicioPrecio).toLocaleString()} (${c.servicioDuracionMin} min)</p>
                        <p class="text-xs text-slate-400 mt-1 font-mono">${c.hora.substring(0, 5)} hrs ${c.notasCliente ? `| Nota: "${c.notasCliente}"` : ''}</p>
                        ${c.motivoCancelacion ? `<p class="text-xs text-rose-300 mt-2 bg-rose-950/40 p-2 rounded border border-rose-900/40">Cancelado: ${c.motivoCancelacion} (Por: ${c.canceladoPor})</p>` : ''}
                    </div>
                    <div class="flex flex-wrap gap-2">
                        ${c.estado === 'PENDIENTE' ? `
                            <button onclick="updateCitaEstado(${c.id}, 'CONFIRMADA')" class="px-3.5 py-2 bg-emerald-600 hover:bg-emerald-500 text-white rounded-xl text-xs font-bold transition">
                                Confirmar Turno
                            </button>
                        ` : ''}
                        ${c.estado === 'CONFIRMADA' ? `
                            <button onclick="updateCitaEstado(${c.id}, 'COMPLETADA')" class="btn-gold text-xs uppercase tracking-wider py-2 px-3.5">
                                Completar Atención
                            </button>
                        ` : ''}
                        ${c.estado !== 'COMPLETADA' && c.estado !== 'CANCELADA' ? `
                            <button onclick="openCancelarModal(${c.id})" class="px-3.5 py-2 bg-dark-900 hover:bg-rose-950/80 border border-white/10 hover:border-rose-500/40 text-rose-300 rounded-xl text-xs font-bold transition">
                                Cancelar
                            </button>
                        ` : ''}
                    </div>
                </div>
            `).join('') : '<p class="text-slate-400 py-8 text-center clean-card text-xs">No hay turnos agendados para esta fecha.</p>';
        }

        // Reseñas del Barbero
        const revContainer = document.getElementById('barbero-reviews-container');
        if (revContainer && reviewsRes.data) {
            revContainer.innerHTML = reviewsRes.data.length > 0 ? reviewsRes.data.map(r => `
                <div class="clean-card p-4 mb-3 border border-white/5">
                    <div class="flex justify-between items-center">
                        <span class="font-bold text-xs text-white">${r.clienteNombre}</span>
                        <span class="text-gold-400 text-xs font-mono font-bold">${r.puntuacion}.0 / 5.0</span>
                    </div>
                    <p class="text-xs text-slate-300 mt-2 leading-relaxed">"${r.comentario || 'Sin comentario'}"</p>
                    <p class="text-[10px] text-slate-500 mt-2 font-mono">${new Date(r.fecha).toLocaleDateString()}</p>
                </div>
            `).join('') : '<p class="text-slate-400 text-xs py-4 text-center">Sin opiniones registradas aún.</p>';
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
                <tr class="border-b border-white/5 hover:bg-dark-900/60 text-xs">
                    <td class="p-3 font-mono text-slate-400">${new Date(a.timestamp).toLocaleString()}</td>
                    <td class="p-3"><span class="px-2 py-0.5 rounded ${getAuditBadgeClass(a.eventType)}">${a.eventType}</span></td>
                    <td class="p-3 text-slate-300 font-semibold">${a.principalEmail}</td>
                    <td class="p-3 text-slate-400 font-mono">${a.targetResource}</td>
                    <td class="p-3 text-slate-300">${a.details}</td>
                    <td class="p-3 font-mono text-slate-500">${a.ipAddress}</td>
                </tr>
            `).join('');
        }

        // Servicios (CRUD)
        const servTable = document.getElementById('admin-servicios-list');
        if (servTable && serviciosRes.data) {
            servTable.innerHTML = serviciosRes.data.map(s => `
                <div class="clean-card p-4 rounded-xl flex justify-between items-center mb-2">
                    <div class="flex items-center gap-3">
                        <div class="w-10 h-10 rounded-lg bg-gold-500/10 text-gold-400 flex items-center justify-center font-bold text-xs">
                            ${s.duracionMin}m
                        </div>
                        <div>
                            <h4 class="font-bold text-white text-xs sm:text-sm">${s.nombre}</h4>
                            <p class="text-[11px] text-gold-400 font-mono">$${Number(s.precio).toLocaleString()}</p>
                        </div>
                    </div>
                    <button onclick="deleteServicio(${s.id})" class="px-3 py-1.5 bg-dark-900 hover:bg-rose-950/80 border border-white/10 hover:border-rose-500/30 text-rose-300 text-xs rounded-lg transition">Desactivar</button>
                </div>
            `).join('');
        }

        // Usuarios y Roles
        const userTable = document.getElementById('admin-usuarios-table-body');
        if (userTable && usuariosRes.data) {
            userTable.innerHTML = usuariosRes.data.map(u => `
                <tr class="border-b border-white/5 text-xs">
                    <td class="p-3 font-semibold text-white">${u.nombre}</td>
                    <td class="p-3 text-slate-400">${u.email}</td>
                    <td class="p-3"><span class="px-2 py-0.5 rounded bg-gold-500/10 text-gold-400 font-bold border border-gold-500/20">${u.rol}</span></td>
                    <td class="p-3">
                        <select onchange="changeUserRole(${u.id}, this.value)" class="bg-dark-950 border border-white/10 text-white rounded-lg px-2 py-1 text-xs focus:outline-none focus:border-gold-400">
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

// ==========================================
// 3. PANEL CLIENTE
// ==========================================
async function loadClienteDashboard() {
    const container = document.getElementById('cliente-citas-container');
    if (!container) return;

    try {
        container.innerHTML = `
            <div class="clean-card p-6 text-center space-y-4">
                <h3 class="text-base font-bold text-white font-heading">Gestión por Token Criptográfico</h3>
                <p class="text-xs text-slate-400 max-w-md mx-auto">
                    Por seguridad y privacidad, tus citas se gestionan mediante el enlace único generado en cada reserva.
                </p>
                <a href="index.html#reserva" class="btn-gold text-xs uppercase tracking-wider py-2.5 px-4 inline-block">
                    + Agendar Nueva Cita
                </a>
            </div>
        `;
    } catch (e) {}
}

// Visual Helpers
function getStatusBadgeClass(status) {
    switch (status) {
        case 'PENDIENTE': return 'text-amber-400 bg-amber-500/10 border border-amber-500/30';
        case 'CONFIRMADA': return 'text-gold-400 bg-gold-500/10 border border-gold-500/30';
        case 'COMPLETADA': return 'text-emerald-400 bg-emerald-500/10 border border-emerald-500/30';
        case 'CANCELADA': return 'text-rose-400 bg-rose-500/10 border border-rose-500/30';
        default: return 'text-slate-400 bg-slate-800';
    }
}

function getAuditBadgeClass(type) {
    switch (type) {
        case 'LOGIN_FAILED': return 'bg-rose-950 text-rose-300 border border-rose-800 font-mono font-bold';
        case 'ROLE_CHANGED': return 'bg-purple-950 text-purple-300 border border-purple-800 font-mono font-bold';
        case 'APPOINTMENT_CANCELLED': return 'bg-amber-950 text-amber-300 border border-amber-800 font-mono font-bold';
        case 'LOGIN_SUCCESS': return 'bg-emerald-950 text-emerald-300 border border-emerald-800 font-mono';
        default: return 'bg-dark-900 text-slate-300 border border-white/10 font-mono';
    }
}
