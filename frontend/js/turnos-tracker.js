/**
 * Selector rápido de fecha. No simula ocupación: la disponibilidad exacta se
 * consulta en el formulario después de elegir profesional.
 */

const TurnosTracker = {
    selectedDateIndex: 0,
    daysData: [],

    init() {
        this.generateNext7Days();
        this.renderDays();
        this.renderSelection();

        document.getElementById('turnos-days-carousel')?.addEventListener('click', event => {
            const button = event.target.closest('[data-day-index]');
            if (button) this.selectDay(Number(button.dataset.dayIndex));
        });

        document.getElementById('turnos-slots-grid')?.addEventListener('click', event => {
            if (event.target.closest('[data-continue-booking]')) this.continueToBooking();
        });
    },

    generateNext7Days() {
        const dayNames = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
        const monthNames = ['ene', 'feb', 'mar', 'abr', 'may', 'jun', 'jul', 'ago', 'sep', 'oct', 'nov', 'dic'];

        this.daysData = Array.from({ length: 7 }, (_, index) => {
            const date = new Date();
            date.setDate(date.getDate() + index);

            return {
                index,
                label: index === 0 ? 'Hoy' : index === 1 ? 'Mañana' : dayNames[date.getDay()],
                dateStr: [
                    date.getFullYear(),
                    String(date.getMonth() + 1).padStart(2, '0'),
                    String(date.getDate()).padStart(2, '0')
                ].join('-'),
                dayNumber: date.getDate(),
                month: monthNames[date.getMonth()]
            };
        });
    },

    renderDays() {
        const container = document.getElementById('turnos-days-carousel');
        if (!container) return;

        container.innerHTML = this.daysData.map((day, index) => `
            <button type="button" data-day-index="${index}" class="timeline-day-btn ${index === this.selectedDateIndex ? 'active' : ''}" aria-pressed="${index === this.selectedDateIndex}">
                <span class="day-label">${Security.escapeHtml(day.label)}</span>
                <strong class="day-count">${day.dayNumber}</strong>
                <span class="day-meta">${Security.escapeHtml(day.month)} · elegir fecha</span>
            </button>
        `).join('');
    },

    selectDay(index) {
        if (!this.daysData[index]) return;
        this.selectedDateIndex = index;
        this.renderDays();
        this.renderSelection();
    },

    renderSelection() {
        const day = this.daysData[this.selectedDateIndex];
        const summary = document.getElementById('turnos-day-summary');
        const action = document.getElementById('turnos-slots-grid');
        if (!day || !summary || !action) return;

        summary.innerHTML = `
            <div class="day-summary">
                <div>
                    <span class="day-summary__label">Fecha seleccionada</span>
                    <h3>${Security.escapeHtml(day.label)}, ${day.dayNumber} de ${Security.escapeHtml(day.month)}</h3>
                </div>
                <p>La hora exacta depende del profesional.</p>
            </div>
        `;

        action.innerHTML = `
            <p>Continúa a la reserva y elige tu barbero para consultar sus horarios reales.</p>
            <button type="button" class="button button--dark" data-continue-booking>Consultar horarios</button>
        `;
    },

    continueToBooking() {
        const day = this.daysData[this.selectedDateIndex];
        const dateInput = document.getElementById('booking-date');
        const barberSelect = document.getElementById('booking-barber-select');

        if (day && dateInput) dateInput.value = day.dateStr;
        document.getElementById('reserva')?.scrollIntoView({ behavior: 'smooth' });
        window.setTimeout(() => barberSelect?.focus(), 450);
    }
};

document.addEventListener('DOMContentLoaded', () => TurnosTracker.init());
