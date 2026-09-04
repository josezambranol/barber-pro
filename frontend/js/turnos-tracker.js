/**
 * Monitor y Contador Anónimo de Turnos Diarios en Tiempo Real
 * Muestra métricas de disponibilidad y demanda por día SIN exponer nombres ni datos de clientes.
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

            // Simulación base realista de slots totales y ocupados para la vista de contador público
            const totalSlots = 18;
            // Variación por día (ej. fin de semana más ocupado)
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
            <div onclick="TurnosTracker.selectDay(${idx})" class="turnos-day-card flex-shrink-0 w-36 sm:w-44 text-center ${idx === this.selectedDateIndex ? 'active' : ''}">
                <div class="flex items-center justify-between text-[11px] font-semibold text-slate-400 mb-1">
                    <span>${d.label}</span>
                    <span class="font-mono text-slate-500">${d.formattedDate}</span>
                </div>
                <div class="my-2">
                    <div class="text-2xl font-black font-heading ${d.availableSlots <= 4 ? 'text-amber-400' : 'text-emerald-400'}">
                        ${d.availableSlots}
                    </div>
                    <div class="text-[10px] uppercase font-bold tracking-wider text-slate-400">Cupos Libres</div>
                </div>
                <div class="space-y-1.5 mt-3">
                    <div class="turnos-progress-bar">
                        <div class="turnos-progress-fill" style="width: ${d.occupationRate}%"></div>
                    </div>
                    <div class="flex justify-between text-[10px] text-slate-400 font-mono">
                        <span>Ocupado: ${d.takenSlots}</span>
                        <span class="text-gold-400 font-bold">${d.occupationRate}%</span>
                    </div>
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
                <div class="flex flex-wrap items-center justify-between gap-4 p-4 rounded-xl bg-dark-900 border border-white/10">
                    <div>
                        <span class="text-xs text-gold-400 font-bold uppercase tracking-wider">Cronograma para ${day.label} (${day.formattedDate})</span>
                        <h4 class="text-base font-bold text-white mt-0.5">Disponibilidad en Tiempo Real</h4>
                    </div>
                    <div class="flex items-center gap-4 text-xs">
                        <div class="flex items-center gap-1.5">
                            <span class="w-3 h-3 rounded-full bg-emerald-500/20 border border-emerald-400 inline-block"></span>
                            <span class="text-slate-300 font-medium">${day.availableSlots} Disponibles</span>
                        </div>
                        <div class="flex items-center gap-1.5">
                            <span class="w-3 h-3 rounded-full bg-white/5 border border-white/20 inline-block"></span>
                            <span class="text-slate-500 font-medium">${day.takenSlots} Reservados</span>
                        </div>
                    </div>
                </div>
            `;
        }

        container.innerHTML = day.slots.map(slot => {
            if (slot.status === 'DISPONIBLE') {
                return `
                    <button onclick="TurnosTracker.bookSlot('${day.dateStr}', '${slot.time}')" class="slot-pill available flex items-center justify-between gap-2 group">
                        <span class="font-mono font-bold">${slot.time}</span>
                        <span class="text-[10px] uppercase tracking-wider font-bold text-emerald-400 group-hover:underline">Libre</span>
                    </button>
                `;
            } else {
                return `
                    <div class="slot-pill occupied flex items-center justify-between gap-2">
                        <span class="font-mono text-slate-500">${slot.time}</span>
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
        showToast(`Fecha ${dateStr} preseleccionada. Elige tu barbero y servicio.`, 'info');
    }
};

document.addEventListener('DOMContentLoaded', () => {
    TurnosTracker.init();
});
