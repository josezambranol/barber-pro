/**
 * Reserva pública sin cuenta. Mantiene los contratos del backend y renderiza
 * únicamente contenido sanitizado dentro de la landing.
 */

async function loadBookingCatalog() {
    try {
        const [serviciosRes, barberosRes] = await Promise.all([
            apiRequest('/servicios', { silent: true }),
            apiRequest('/barberos', { silent: true })
        ]);

        const serviceSelect = document.getElementById('booking-service-select');
        const barberSelect = document.getElementById('booking-barber-select');

        if (serviceSelect && serviciosRes.data) {
            serviceSelect.innerHTML = '<option value="">Selecciona un servicio</option>' +
                serviciosRes.data.map(servicio =>
                    `<option value="${servicio.id}" data-precio="${servicio.precio}" data-duracion="${servicio.duracionMin}">$${Number(servicio.precio).toLocaleString('es-CO')} · ${Security.escapeHtml(servicio.nombre)} · ${servicio.duracionMin} min</option>`
                ).join('');
        }

        if (barberSelect && barberosRes.data) {
            barberSelect.innerHTML = '<option value="">Selecciona un barbero</option>' +
                barberosRes.data.map(barbero =>
                    `<option value="${barbero.id}">${Security.escapeHtml(barbero.nombre)} · ${Security.escapeHtml(barbero.especialidad)} · ${barbero.promedioCalificacion || '5.0'}</option>`
                ).join('');
        }
    } catch (error) {
        console.info('Catálogo local activo; la API no está disponible.', error);
    }
}

function renderSlotOptions(container, slots) {
    container.innerHTML = `
        <div class="slot-options">
            ${slots.map(slot => `
                <label class="slot-option">
                    <input type="radio" name="booking-time-slot" value="${Security.escapeHtml(slot.value)}">
                    <span class="slot-option__label">${Security.escapeHtml(slot.label)}</span>
                </label>
            `).join('')}
        </div>
    `;
}

async function checkAvailability() {
    const barberId = document.getElementById('booking-barber-select')?.value;
    const fecha = document.getElementById('booking-date')?.value;
    const slotsContainer = document.getElementById('available-slots-container');

    if (!slotsContainer) return;

    if (!barberId || !fecha) {
        slotsContainer.innerHTML = '<p class="availability-message">Selecciona profesional y fecha para consultar horarios.</p>';
        return;
    }

    slotsContainer.innerHTML = '<p class="availability-message availability-message--loading">Consultando disponibilidad…</p>';

    try {
        const response = await apiRequest(`/disponibilidad/publica?barberoId=${barberId}&fecha=${fecha}`, { silent: true });
        if (response.data?.length) {
            renderSlotOptions(slotsContainer, response.data.map(slot => ({
                value: slot.horaInicio,
                label: `${slot.horaInicio.substring(0, 5)} – ${slot.horaFin.substring(0, 5)}`
            })));
            return;
        }

        slotsContainer.innerHTML = '<p class="availability-message">No hay horarios disponibles para esta combinación. Prueba otra fecha o profesional.</p>';
    } catch (error) {
        console.info('La API de disponibilidad no está disponible.', error);
        slotsContainer.innerHTML = '<p class="availability-message">No pudimos consultar la agenda. Intenta de nuevo o escríbenos por WhatsApp.</p>';
    }
}

async function submitBooking(event) {
    event.preventDefault();

    if (!Security.canSubmit(2500)) {
        showToast('Espera un momento antes de enviar otra solicitud.', 'info');
        return;
    }

    const nombre = Security.sanitizeName(document.getElementById('booking-nombre')?.value);
    const telefono = Security.sanitizePhone(document.getElementById('booking-telefono')?.value);
    const barberId = document.getElementById('booking-barber-select')?.value;
    const serviceId = document.getElementById('booking-service-select')?.value;
    const fecha = document.getElementById('booking-date')?.value;
    const selectedSlot = document.querySelector('input[name="booking-time-slot"]:checked')?.value;
    const notas = document.getElementById('booking-notes')?.value;

    if (!nombre || nombre.length < 3) {
        showToast('Ingresa un nombre válido de al menos tres caracteres.', 'error');
        return;
    }

    if (!telefono || telefono.length < 7) {
        showToast('Ingresa un teléfono o WhatsApp válido.', 'error');
        return;
    }

    if (!barberId || !serviceId || !fecha || !selectedSlot) {
        showToast('Selecciona servicio, profesional, fecha y horario.', 'error');
        return;
    }

    const submitButton = document.getElementById('btn-submit-booking');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.textContent = 'Confirmando cita…';
    }

    try {
        const response = await apiRequest('/citas/publica', {
            method: 'POST',
            body: JSON.stringify({
                nombreCliente: nombre,
                telefonoCliente: telefono,
                barberoId: Number(barberId),
                servicioId: Number(serviceId),
                fecha,
                hora: selectedSlot.length === 5 ? `${selectedSlot}:00` : selectedSlot,
                notasCliente: notas ? Security.escapeHtml(notas).substring(0, 255) : null
            }),
            silent: true
        });

        if (!response.success || !response.data) {
            throw new Error('La API no confirmó la reserva.');
        }

        showToast('Cita confirmada correctamente.', 'success');
        showBookingConfirmationModal(response.data);
    } catch (error) {
        console.error('No fue posible confirmar la cita:', error);
        showToast('No pudimos confirmar la cita. Intenta de nuevo o escríbenos por WhatsApp.', 'error');
    } finally {
        if (submitButton) {
            submitButton.disabled = false;
            submitButton.innerHTML = 'Confirmar cita <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><path d="m5 12 4 4L19 6"></path></svg>';
        }
    }
}

function showBookingConfirmationModal(cita) {
    const modal = document.getElementById('booking-confirmation-modal');
    if (!modal) return;

    document.getElementById('conf-cliente').textContent = cita.nombreCliente;
    document.getElementById('conf-servicio').textContent = cita.servicioNombre;
    document.getElementById('conf-barbero').textContent = cita.barberoNombre;
    document.getElementById('conf-fecha').textContent = `${cita.fecha} · ${cita.hora.substring(0, 5)}`;
    document.getElementById('conf-precio').textContent = `$${Number(cita.servicioPrecio).toLocaleString('es-CO')}`;

    const linkInput = document.getElementById('conf-link-input');
    if (linkInput) {
        linkInput.value = cita.gestionUrl || `${window.location.origin}/cita.html?token=${cita.tokenGestion}`;
    }

    const whatsappButton = document.getElementById('conf-whatsapp-btn');
    if (whatsappButton) {
        if (cita.whatsappConfirmationLink) {
            whatsappButton.href = Security.sanitizeUrl(cita.whatsappConfirmationLink);
            whatsappButton.classList.remove('hidden');
        } else {
            whatsappButton.classList.add('hidden');
        }
    }

    const viewButton = document.getElementById('conf-view-btn');
    if (viewButton) {
        viewButton.href = `cita.html?token=${encodeURIComponent(cita.tokenGestion)}`;
    }

    modal.classList.remove('hidden');
    modal.setAttribute('aria-hidden', 'false');
    modal.querySelector('[data-close-confirmation]')?.focus();
}

async function copyManagementLink() {
    const linkInput = document.getElementById('conf-link-input');
    if (!linkInput) return;

    try {
        await navigator.clipboard.writeText(linkInput.value);
    } catch (error) {
        linkInput.select();
        document.execCommand('copy');
    }
    showToast('Enlace de gestión copiado.', 'info');
}

function closeConfirmationModal() {
    const modal = document.getElementById('booking-confirmation-modal');
    if (!modal) return;

    modal.classList.add('hidden');
    modal.setAttribute('aria-hidden', 'true');
    document.getElementById('btn-submit-booking')?.focus();
}
