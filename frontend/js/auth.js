/**
 * Módulo de Autenticación y Control de Navegación por Roles (RBAC)
 */

function redirectByRole(role) {
    if (role === 'ADMIN') {
        window.location.href = 'admin.html';
    } else if (role === 'BARBERO') {
        window.location.href = 'barbero.html';
    } else {
        window.location.href = 'cliente.html';
    }
}

function checkAuthGuard(allowedRoles = []) {
    if (!AuthStorage.isLoggedIn()) {
        window.location.href = 'login.html';
        return false;
    }

    const currentRole = AuthStorage.getRole();
    if (allowedRoles.length > 0 && !allowedRoles.includes(currentRole)) {
        showToast('Acceso denegado: No cuenta con permisos para este panel', 'error');
        setTimeout(() => redirectByRole(currentRole), 1000);
        return false;
    }

    // Populate user profile info in navbar if elements exist
    const user = AuthStorage.getUser();
    if (user) {
        const nameEl = document.getElementById('nav-user-name');
        const roleEl = document.getElementById('nav-user-role');
        if (nameEl) nameEl.textContent = user.nombre;
        if (roleEl) roleEl.textContent = user.rol;
    }

    return true;
}

async function handleLogin(email, password) {
    try {
        const response = await apiRequest('/auth/login', {
            method: 'POST',
            body: JSON.stringify({ email, password })
        });

        if (response.success && response.data) {
            AuthStorage.saveSession(response.data);
            showToast('¡Bienvenido, ' + response.data.nombre + '!', 'success');
            setTimeout(() => redirectByRole(response.data.rol), 800);
        }
    } catch (e) {
        // El error ya es capturado y mostrado por el toast en apiRequest
    }
}

async function handleRegister(nombre, email, password, telefono) {
    try {
        const response = await apiRequest('/auth/register', {
            method: 'POST',
            body: JSON.stringify({ nombre, email, password, telefono })
        });

        if (response.success && response.data) {
            AuthStorage.saveSession(response.data);
            showToast('¡Cuenta creada exitosamente!', 'success');
            setTimeout(() => redirectByRole(response.data.rol), 800);
        }
    } catch (e) {
        // Error visualizado por toast
    }
}

async function handleLogout() {
    const refreshToken = AuthStorage.getRefreshToken();
    if (refreshToken) {
        try {
            await apiRequest('/auth/logout', {
                method: 'POST',
                body: JSON.stringify({ refreshToken })
            });
        } catch (e) {
            console.warn('Error durante logout en servidor:', e);
        }
    }
    AuthStorage.clearSession();
    showToast('Sesión cerrada correctamente', 'info');
    setTimeout(() => {
        window.location.href = 'index.html';
    }, 500);
}
