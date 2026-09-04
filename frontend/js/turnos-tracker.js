/**
 * Monitor y Contador Anónimo de Turnos Diarios en Tiempo Real
 * Muestra métricas de disponibilidad y demanda por día SIN exponer nombres ni datos de clientes.
 * Arquitectura Segura con escape de caracteres XSS.
 */

const TurnosTracker = {
    selectedDateIndex: 0,
    daysData: [],

    init() {
        this.generateNext7Days();
        this.renderDaysTabs();
        this.renderSelectedDayTurnos();
    },

    generateNext7Days() {
        const days = [];
        const dayNames = ['Domingo', 'Lunes', 'Martes', 'Miércoles', 'Jueves', 'Viernes', 'Sábado'];
        const monthNames = ['Ene', 'Feb', 'Mar', 'Abr', 'May', 'Jun', 'Jul', 'Ago', 'Sep', 'Oct', 'Nov', 'Dic'];

        for (let i = 0; i < 7; i++) {
            const date = new Date();
            date.setDate(date.getDate() + i);

            const isToday = i === 0;
            const isTomorrow = i === 1;
            const label = isToday ? 'Hoy' : (isTomorrow ? 'Mañana' : dayNames[date.getDay()]);
            const dateStr = date.toISOString().split('T')[0];
            const formattedDate = `${date.getDate()} ${monthNames[date.getMonth()]}`;

            // Simulación base realista de slots totales y ocupados
            const totalSlots = 18;
            const isWeekend = date.getDay() === 0 || date.getDay() === 6;
            const baseTaken = isWeekend ? (12 + (i % 4)) : (6 + (i * 2) % 8);
            const takenSlots = Math.min(baseTaken, totalSlots - 2);
            const availableSlots = totalSlots - takenSlots;
            const occupationRate = Math.round((takenSlots / totalSlots) * 100);

            // Generar horas estándar (9:00 AM a 7:00 PM)
            const slots = [];
            const startHour = 9;
            for (let s = 0; s < totalSlots; s++) {
                const hour = startHour + Math.floor(s * 0.55);
                const min = (s % 2 === 0) ? '00' : '30';
                const timeString = `${String(hour).padStart(2, '0')}:${min}`;
                const isTaken = s < takenSlots;

                slots.push({
                    id: s + 1,
                    time: timeString,
                    status: isTaken ? 'RESERVADO' : 'DISPONIBLE'
                });
            }

            days.push({
                index: i,
                label,
                dateStr,
                formattedDate,
                totalSlots,
                takenSlots,
                availableSlots,
                occupationRate,
                slots
            });
        }
        this.daysData = days;
    },

    renderDaysTabs() {
        const container = document.getElementById('turnos-days-carousel');
        if (!container) return;

        container.innerHTML = this.daysData.map((d, idx) => `
            <div onclick="TurnosTracker.selectDay(${idx})" class="timeline-day-btn ${idx === this.selectedDateIndex ? 'active' : ''}">
                <div class="text-[11px] font-semibold text-slate-400 mb-0.5">
                    ${Security.escapeHtml(d.label)}
                </div>
                <div class="text-xl font-black font-heading ${d.availableSlots <= 4 ? 'text-amber-400' : 'text-emerald-400'}">
                    ${d.availableSlots}
                </div>
                <div class="text-[9px] uppercase font-bold tracking-wider text-slate-400 mt-0.5">
                    Cupos Libres
                </div>
                <div class="text-[10px] text-slate-500 font-mono mt-1">
                    ${Security.escapeHtml(d.formattedDate)}
                </div>
            </div>
        `).join('');
    },

    selectDay(index) {
        this.selectedDateIndex = index;
        this.renderDaysTabs();
        this.renderSelectedDayTurnos();
    },

    renderSelectedDayTurnos() {
        const day = this.daysData[this.selectedDateIndex];
        const container = document.getElementById('turnos-slots-grid');
        const summaryEl = document.getElementById('turnos-day-summary');
        if (!day || !container) return;

        if (summaryEl) {
            summaryEl.innerHTML = `
                <div class="flex flex-wrap items-center justify-between gap-4 py-3 border-b border-white/10">
                    <div>
                        <span class="text-xs text-gold-400 font-bold uppercase tracking-wider">${Security.escapeHtml(day.label)} (${Security.escapeHtml(day.formattedDate)})</span>
                        <h4 class="text-sm font-semibold text-slate-200 mt-0.5">${day.availableSlots} turnos disponibles hoy (${day.occupationRate}% reservado)</h4>
                    </div>
                    <div class="flex items-center gap-3 text-xs">
                        <span class="text-emerald-400 font-medium">${day.availableSlots} Libres</span>
                        <span class="text-slate-500">•</span>
                        <span class="text-slate-500">${day.takenSlots} Ocupados</span>
                    </div>
                </div>
            `;
        }

        container.innerHTML = day.slots.map(slot => {
            if (slot.status === 'DISPONIBLE') {
                return `
                    <button onclick="TurnosTracker.bookSlot('${day.dateStr}', '${slot.time}')" class="time-slot-btn available flex items-center justify-between">
                        <span>${slot.time}</span>
                        <span class="text-[10px] uppercase font-bold text-emerald-400">Libre</span>
                    </button>
                `;
            } else {
                return `
                    <div class="time-slot-btn occupied flex items-center justify-between">
                        <span>${slot.time}</span>
                        <span class="text-[10px] uppercase font-semibold text-slate-600">Ocupado</span>
                    </div>
                `;
            }
        }).join('');
    },

    bookSlot(dateStr, time) {
        const dateInput = document.getElementById('booking-date');
        if (dateInput) {
            dateInput.value = dateStr;
            checkAvailability();
        }
        const reservaSection = document.getElementById('reserva');
        if (reservaSection) {
            reservaSection.scrollIntoView({ behavior: 'smooth' });
        }
        showToast(`Fecha ${dateStr} seleccionada. Elige tu barbero y servicio.`, 'info');
    }
};

document.addEventListener('DOMContentLoaded', () => {
    TurnosTracker.init();
});
