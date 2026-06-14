import axios from 'axios'

// FIX #4: Un seul fichier api.js centralisé. src/services/api.js et src/api.js
// étaient dupliqués (baseURL identique), et src/services/utilisateurApi.js
// pointait sur des routes inexistantes (/inscription, /login au lieu de
// /inscrire, /connexion). On garde src/api.js comme source unique de vérité.

const api = axios.create({
    baseURL: 'http://localhost:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
    // FIX #5: Timeout pour éviter de rester bloqué indéfiniment si le backend est down
    timeout: 15000,
})

// FIX #6: Intercepteur request — injecte le token Bearer si présent
api.interceptors.request.use(
    (config) => {
        try {
            const user = JSON.parse(localStorage.getItem('user'))
            if (user?.token) {
                config.headers.Authorization = `Bearer ${user.token}`
            }
        } catch {
            // localStorage corrompu → on ignore silencieusement
        }
        return config
    },
    (error) => Promise.reject(error)
)

// FIX #7: Intercepteur response — gestion globale des 401 (session expirée)
api.interceptors.response.use(
    (response) => response,
    (error) => {
        if (error.response?.status === 401) {
            // Session expirée : nettoyage du localStorage et redirection login
            localStorage.removeItem('user')
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)

export default api
