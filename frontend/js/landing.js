(function () {
    'use strict';

    const fallbackBarberos = [
        { id: 1, nombre: 'Carlos Martínez', especialidad: 'Fades & Cortes Ejecutivos', promedioCalificacion: 4.9 },
        { id: 2, nombre: 'Mateo Rodríguez', especialidad: 'Barba Spa & Visagismo', promedioCalificacion: 5.0 },
        { id: 3, nombre: 'David Herrera', especialidad: 'Estilos Contemporáneos', promedioCalificacion: 4.8 }
    ];

    const fallbackServicios = [
        { id: 1, nombre: 'Corte Ejecutivo & Fade', precio: 35000, duracionMin: 45 },
        { id: 2, nombre: 'Perfilado de Barba & Spa', precio: 25000, duracionMin: 30 },
        { id: 3, nombre: 'Elites Signature', precio: 55000, duracionMin: 75 },
        { id: 4, nombre: 'Limpieza Facial Detox', precio: 30000, duracionMin: 40 }
    ];

    function setMobileNavigation(open) {
        const drawer = document.getElementById('mobile-nav-drawer');
        const overlay = document.getElementById('mobile-nav-overlay');
        const openButton = document.querySelector('[data-nav-open]');

        if (!drawer || !overlay) return;

        drawer.classList.toggle('open', open);
        overlay.classList.toggle('open', open);
        drawer.setAttribute('aria-hidden', String(!open));
        openButton?.setAttribute('aria-expanded', String(open));
        document.body.classList.toggle('nav-open', open);

        if (open) {
            drawer.querySelector('button, a')?.focus();
        } else if (document.activeElement?.closest('#mobile-nav-drawer')) {
            openButton?.focus();
        }
    }

    function populateFallbackCatalog() {
        const barberSelect = document.getElementById('booking-barber-select');
        const serviceSelect = document.getElementById('booking-service-select');

        if (barberSelect) {
            barberSelect.innerHTML = '<option value="">Selecciona un barbero</option>' +
                fallbackBarberos.map(barbero =>
                    `<option value="${barbero.id}">${Security.escapeHtml(barbero.nombre)} · ${Security.escapeHtml(barbero.especialidad)} · ${barbero.promedioCalificacion}</option>`
                ).join('');
        }

        if (serviceSelect) {
            serviceSelect.innerHTML = '<option value="">Selecciona un servicio</option>' +
                fallbackServicios.map(servicio =>
                    `<option value="${servicio.id}">$${Number(servicio.precio).toLocaleString('es-CO')} · ${Security.escapeHtml(servicio.nombre)} · ${servicio.duracionMin} min</option>`
                ).join('');
        }
    }

    function setMinimumBookingDate() {
        const datePicker = document.getElementById('booking-date');
        if (!datePicker) return;

        const today = new Date();
        const localDate = [
            today.getFullYear(),
            String(today.getMonth() + 1).padStart(2, '0'),
            String(today.getDate()).padStart(2, '0')
        ].join('-');

        datePicker.min = localDate;
        datePicker.value = localDate;
    }

    function bindCatalogShortcuts() {
        document.querySelectorAll('[data-service-id]').forEach(link => {
            link.addEventListener('click', () => {
                const select = document.getElementById('booking-service-select');
                if (select) select.value = link.dataset.serviceId;
            });
        });

        document.querySelectorAll('[data-barber-id]').forEach(link => {
            link.addEventListener('click', () => {
                const select = document.getElementById('booking-barber-select');
                if (select) {
                    select.value = link.dataset.barberId;
                    checkAvailability();
                }
            });
        });
    }

    function renderAuthenticatedNavigation() {
        if (!AuthStorage.isLoggedIn()) return;

        const user = AuthStorage.getUser();
        const navAuth = document.getElementById('nav-auth-buttons');
        if (!navAuth || !user) return;

        navAuth.innerHTML = `
            <button type="button" class="staff-link" data-open-panel>Panel ${Security.escapeHtml(user.rol)}</button>
            <button type="button" class="logout-link" data-logout>Salir</button>
        `;

        navAuth.querySelector('[data-open-panel]')?.addEventListener('click', () => redirectByRole(user.rol));
        navAuth.querySelector('[data-logout]')?.addEventListener('click', handleLogout);
    }

    function bindDialogActions() {
        document.getElementById('copy-management-link')?.addEventListener('click', copyManagementLink);
        document.querySelectorAll('[data-close-confirmation]').forEach(button => {
            button.addEventListener('click', closeConfirmationModal);
        });
    }

    document.addEventListener('DOMContentLoaded', async () => {
        document.querySelector('[data-nav-open]')?.addEventListener('click', () => setMobileNavigation(true));
        document.querySelectorAll('[data-nav-close]').forEach(element => {
            element.addEventListener('click', () => setMobileNavigation(false));
        });
        document.addEventListener('keydown', event => {
            if (event.key === 'Escape') setMobileNavigation(false);
        });

        populateFallbackCatalog();
        setMinimumBookingDate();
        bindCatalogShortcuts();
        bindDialogActions();
        renderAuthenticatedNavigation();

        document.getElementById('public-booking-form')?.addEventListener('submit', submitBooking);
        document.getElementById('booking-barber-select')?.addEventListener('change', checkAvailability);
        document.getElementById('booking-date')?.addEventListener('change', checkAvailability);

        await loadBookingCatalog();
        checkAvailability();
    });
})();
