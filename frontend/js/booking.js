/**
 * Flujo de Reservas Públicas (Sin Cuenta) con Consulta de Disponibilidad en Tiempo Real
 */

async function loadBookingCatalog() {
    try {
        const [serviciosRes, barberosRes] = await Promise.all([
            apiRequest('/servicios'),
            apiRequest('/barberos')
        ]);

        const serviceSelect = document.getElementById('booking-service-select');
        const barberSelect = document.getElementById('booking-barber-select');

        if (serviceSelect && serviciosRes.data) {
            serviceSelect.innerHTML = '<option value="">-- Seleccionar Servicio --</option>' +
                serviciosRes.data.map(s => `<option value="${s.id}" data-precio="${s.precio}" data-duracion="${s.duracionMin}">${s.nombre} - $${Number(s.precio).toLocaleString()} (${s.duracionMin} min)</option>`).join('');
        }

        if (barberSelect && barberosRes.data) {
            barberSelect.innerHTML = '<option value="">-- Seleccionar Barbero --</option>' +
                barberosRes.data.map(b => `<option value="${b.id}">${b.nombre} (${b.especialidad}) - ⭐ ${b.promedioCalificacion}</option>`).join('');
        }
    } catch (e) {
        console.error('Error cargando catálogos de reserva:', e);
    }
}

async function checkAvailability() {
    const barberId = document.getElementById('booking-barber-select')?.value;
    const fecha = document.getElementById('booking-date')?.value;
    const slotsContainer = document.getElementById('available-slots-container');

    if (!barberId || !fecha || !slotsContainer) {
        if (slotsContainer) slotsContainer.innerHTML = '<p class="text-sm text-gray-400">Seleccione barbero y fecha para ver horarios disponibles.</p>';
        return;
    }

    slotsContainer.innerHTML = '<p class="text-sm text-yellow-400 animate-pulse">Consultando turnos libres...</p>';

    try {
        const res = await apiRequest(`/disponibilidad/publica?barberoId=${barberId}&fecha=${fecha}`);
        if (res.data && res.data.length > 0) {
            slotsContainer.innerHTML = `
                <div class="grid grid-cols-3 gap-2">
                    ${res.data.map(slot => `
                        <label class="cursor-pointer">
                            <input type="radio" name="booking-time-slot" value="${slot.horaInicio}" class="sr-only peer">
                            <div class="p-2.5 text-center text-xs font-semibold rounded-lg border border-gray-700 bg-slate-900 peer-checked:border-yellow-400 peer-checked:bg-yellow-500/20 peer-checked:text-yellow-300 hover:border-gray-500 transition">
                                ${slot.horaInicio.substring(0, 5)} - ${slot.horaFin.substring(0, 5)}
                            </div>
                        </label>
                    `).join('')}
                </div>
            `;
        } else {
            slotsContainer.innerHTML = '<p class="text-sm text-red-400">No hay turnos disponibles para esta fecha. Intente con otra fecha u otro barbero.</p>';
        }
    } catch (e) {
        slotsContainer.innerHTML = '<p class="text-sm text-red-400">Error al consultar horarios.</p>';
    }
}

async function submitBooking(event) {
    event.preventDefault();

    const nombre = document.getElementById('booking-nombre')?.value;
    const telefono = document.getElementById('booking-telefono')?.value;
    const email = document.getElementById('booking-email')?.value;
    const barberId = document.getElementById('booking-barber-select')?.value;
    const serviceId = document.getElementById('booking-service-select')?.value;
    const fecha = document.getElementById('booking-date')?.value;
    const selectedSlot = document.querySelector('input[name="booking-time-slot"]:checked')?.value;
    const notas = document.getElementById('booking-notes')?.value;

    if (!nombre || !telefono || !barberId || !serviceId || !fecha || !selectedSlot) {
        showToast('Por favor complete su nombre, teléfono, servicio, barbero y turno', 'error');
        return;
    }

    try {
        const payload = {
            nombreCliente: nombre,
            telefonoCliente: telefono,
            emailCliente: email || null,
            barberoId: Number(barberId),
            servicioId: Number(serviceId),
            fecha: fecha,
            hora: selectedSlot.length === 5 ? selectedSlot + ':00' : selectedSlot,
            notasCliente: notas
        };

        const res = await apiRequest('/citas/publica', {
            method: 'POST',
            body: JSON.stringify(payload)
        });

        if (res.success && res.data) {
            showToast('¡Cita agendada exitosamente!', 'success');
            showBookingConfirmationModal(res.data);
        }
    } catch (e) {
        // Notificación visual manejada por apiRequest
    }
}

function showBookingConfirmationModal(cita) {
    const modal = document.getElementById('booking-confirmation-modal');
    if (!modal) return;

    document.getElementById('conf-cliente').textContent = cita.nombreCliente;
    document.getElementById('conf-servicio').textContent = cita.servicioNombre;
    document.getElementById('conf-barbero').textContent = cita.barberoNombre;
    document.getElementById('conf-fecha').textContent = `${cita.fecha} a las ${cita.hora.substring(0, 5)} hrs`;
    document.getElementById('conf-precio').textContent = `$${Number(cita.servicioPrecio).toLocaleString()}`;

    const linkInput = document.getElementById('conf-link-input');
    if (linkInput) {
        linkInput.value = cita.gestionUrl;
    }

    const waBtn = document.getElementById('conf-whatsapp-btn');
    if (waBtn && cita.whatsappConfirmationLink) {
        waBtn.href = cita.whatsappConfirmationLink;
        waBtn.classList.remove('hidden');
    }

    const viewBtn = document.getElementById('conf-view-btn');
    if (viewBtn) {
        viewBtn.href = `cita.html?token=${cita.tokenGestion}`;
    }

    modal.classList.remove('hidden');
}

function copyManagementLink() {
    const linkInput = document.getElementById('conf-link-input');
    if (linkInput) {
        linkInput.select();
        navigator.clipboard.writeText(linkInput.value);
        showToast('¡Enlace de gestión copiado al portapapeles!', 'info');
    }
}

function closeConfirmationModal() {
    const modal = document.getElementById('booking-confirmation-modal');
    if (modal) modal.classList.add('hidden');
    window.location.reload();
}
