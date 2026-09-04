/**
 * API Client con interceptores JWT, manejo de Refresh Token y notificaciones de seguridad.
 */
const API_BASE_URL = 'http://localhost:8080/api/v1';

// Toast Notification Manager
function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    const messageElement = document.createElement('div');
    messageElement.className = 'toast__message';
    messageElement.textContent = String(message);

    const closeButton = document.createElement('button');
    closeButton.type = 'button';
    closeButton.className = 'toast__close';
    closeButton.setAttribute('aria-label', 'Cerrar notificación');
    closeButton.textContent = '×';
    closeButton.addEventListener('click', () => toast.remove());

    toast.append(messageElement, closeButton);

    container.appendChild(toast);
    setTimeout(() => {
        if (toast.parentElement) toast.remove();
    }, 4500);
}

// Token Storage Helpers
const AuthStorage = {
    getAccessToken: () => localStorage.getItem('access_token'),
    getRefreshToken: () => localStorage.getItem('refresh_token'),
    getUser: () => {
        const u = localStorage.getItem('user_data');
        return u ? JSON.parse(u) : null;
    },
    saveSession: (authResponse) => {
        localStorage.setItem('access_token', authResponse.accessToken);
        localStorage.setItem('refresh_token', authResponse.refreshToken);
        localStorage.setItem('user_data', JSON.stringify({
            userId: authResponse.userId,
            nombre: authResponse.nombre,
            email: authResponse.email,
            rol: authResponse.rol
        }));
    },
    clearSession: () => {
        localStorage.removeItem('access_token');
        localStorage.removeItem('refresh_token');
        localStorage.removeItem('user_data');
    },
    isLoggedIn: () => !!localStorage.getItem('access_token'),
    getRole: () => {
        const u = AuthStorage.getUser();
        return u ? u.rol : null;
    }
};

// Main Fetch Wrapper
async function apiRequest(endpoint, options = {}) {
    const url = `${API_BASE_URL}${endpoint}`;
    const headers = options.headers || {};

    // Do not set Content-Type if uploading FormData
    if (!(options.body instanceof FormData) && !headers['Content-Type']) {
        headers['Content-Type'] = 'application/json';
    }

    const token = AuthStorage.getAccessToken();
    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    options.headers = headers;

    try {
        let response = await fetch(url, options);

        // Handle 401 (Expired Access Token -> Attempt Refresh)
        if (response.status === 401 && AuthStorage.getRefreshToken()) {
            const refreshed = await attemptTokenRefresh();
            if (refreshed) {
                headers['Authorization'] = `Bearer ${AuthStorage.getAccessToken()}`;
                response = await fetch(url, options);
            } else {
                AuthStorage.clearSession();
                if (!window.location.pathname.endsWith('login.html') && !window.location.pathname.endsWith('index.html')) {
                    window.location.href = 'login.html';
                }
                return { success: false, message: 'Sesión expirada' };
            }
        }

        // Handle 429 (Rate Limit)
        if (response.status === 429) {
            const data = await response.json().catch(() => ({ message: 'Límite de solicitudes alcanzado. Espere un momento.' }));
            throw new Error(data.message);
        }

        const data = await response.json().catch(() => ({}));

        if (!response.ok) {
            let errorMsg = data.message || `Error en la solicitud (${response.status})`;
            if (data.validationErrors) {
                const details = Object.values(data.validationErrors).join(', ');
                errorMsg = `${errorMsg}: ${details}`;
            }
            throw new Error(errorMsg);
        }

        return data;
    } catch (error) {
        if (!options.silent) {
            showToast(error.message, 'error');
        }
        throw error;
    }
}

// Token Refresh Logic
async function attemptTokenRefresh() {
    try {
        const refreshToken = AuthStorage.getRefreshToken();
        if (!refreshToken) return false;

        const res = await fetch(`${API_BASE_URL}/auth/refresh`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken })
        });

        if (res.ok) {
            const json = await res.json();
            AuthStorage.saveSession(json.data);
            return true;
        }
    } catch (e) {
        console.error('Fallo al renovar token:', e);
    }
    return false;
}
