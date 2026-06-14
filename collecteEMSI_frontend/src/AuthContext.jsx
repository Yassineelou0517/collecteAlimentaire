import { createContext, useContext, useState, useCallback } from 'react'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [user, setUser] = useState(
        () => {
            // FIX #1: Wraper JSON.parse dans try/catch pour éviter un crash
            // si localStorage contient une valeur corrompue
            try {
                return JSON.parse(localStorage.getItem('user')) || null
            } catch {
                localStorage.removeItem('user')
                return null
            }
        }
    )

    const login = useCallback((userData) => {
        setUser(userData)
        localStorage.setItem('user', JSON.stringify(userData))
    }, [])

    // FIX #2: Sidebar.jsx appelle logoutUser() mais AuthContext n'exportait que logout().
    // On exporte les deux noms pour la compatibilité sans casser Navbar.
    const logout = useCallback(() => {
        setUser(null)
        localStorage.removeItem('user')
    }, [])

    const logoutUser = logout  // alias pour Sidebar

    return (
        <AuthContext.Provider value={{ user, login, logout, logoutUser }}>
            {children}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    const context = useContext(AuthContext)
    // FIX #3: Vérifier que useAuth est bien dans un AuthProvider
    if (!context) {
        throw new Error("useAuth doit être utilisé dans un AuthProvider")
    }
    return context
}
