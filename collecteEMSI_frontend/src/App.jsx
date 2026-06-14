import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './AuthContext'
import LandingPage from './pages/LandingPage'
import Login from './pages/Login'
import Register from './pages/Register'
import Home from './pages/Home'
import Profile from './pages/Profile'
import PublierDon from './pages/PublierDon'
import MesDons from './pages/MesDons'
import ConsulterDons from './pages/ConsulterDons'
import Beneficiaire from './pages/Beneficiaire'
import MissionsDisponibles from './pages/MissionsDisponibles'
import AdminPage from './pages/AdminPage'
import AssociationPage from './pages/AssociationPage'
import StockPage from './pages/StockPage'
import DistributionPage from './pages/DistributionPage'
import CollectePage from './pages/CollectePage'
import NotificationPage from './pages/NotificationPage'
import RapportPage from './pages/RapportPage'
import BesoinPage from './pages/BesoinPage'
import AttributionPage from './pages/AttributionPage'
import CarteDons from './pages/CarteDons'  // NOUVEAU

function PrivateRoute({ children, roles }) {
    const { user } = useAuth()
    if (!user) return <Navigate to="/login" />
    if (roles && !roles.includes(user.typeUtilisateur)) return <Navigate to="/home" />
    return children
}

function PublicRoute({ children }) {
    const { user } = useAuth()
    return user ? <Navigate to="/home" /> : children
}

export default function App() {
    return (
        <AuthProvider>
            <BrowserRouter>
                <Routes>
                    <Route path="/" element={<LandingPage />} />
                    <Route path="/login" element={<PublicRoute><Login /></PublicRoute>} />
                    <Route path="/register" element={<PublicRoute><Register /></PublicRoute>} />

                    <Route path="/home" element={<PrivateRoute><Home /></PrivateRoute>} />
                    <Route path="/profile" element={<PrivateRoute><Profile /></PrivateRoute>} />
                    <Route path="/notifications" element={<PrivateRoute><NotificationPage /></PrivateRoute>} />

                    <Route path="/publier-don" element={<PrivateRoute roles={['DONATEUR']}><PublierDon /></PrivateRoute>} />
                    <Route path="/mes-dons" element={<PrivateRoute roles={['DONATEUR']}><MesDons /></PrivateRoute>} />
                    <Route path="/consulter-dons" element={<PrivateRoute><ConsulterDons /></PrivateRoute>} />

                    <Route path="/beneficiaire" element={<PrivateRoute roles={['BENEFICIAIRE']}><Beneficiaire /></PrivateRoute>} />
                    <Route path="/besoins" element={<PrivateRoute roles={['BENEFICIAIRE']}><BesoinPage /></PrivateRoute>} />

                    <Route path="/missions" element={<PrivateRoute roles={['LIVREUR']}><MissionsDisponibles /></PrivateRoute>} />
                    <Route path="/collectes" element={<Navigate to="/missions" />} />

                    <Route path="/association" element={<PrivateRoute roles={['ASSOCIATION']}><AssociationPage /></PrivateRoute>} />
                    <Route path="/stock" element={<PrivateRoute roles={['ASSOCIATION']}><StockPage /></PrivateRoute>} />
                    <Route path="/distributions" element={<PrivateRoute roles={['ASSOCIATION']}><DistributionPage /></PrivateRoute>} />
                    <Route path="/attributions" element={<PrivateRoute roles={['ASSOCIATION', 'ADMINISTRATEUR']}><AttributionPage /></PrivateRoute>} />

                    <Route path="/admin" element={<PrivateRoute roles={['ADMINISTRATEUR']}><AdminPage /></PrivateRoute>} />
                    <Route path="/rapports" element={<PrivateRoute roles={['ADMINISTRATEUR']}><RapportPage /></PrivateRoute>} />

                    {/* NOUVEAU — Carte interactive des dons */}
                    <Route path="/carte-dons" element={
                        <PrivateRoute roles={['LIVREUR', 'ASSOCIATION', 'ADMINISTRATEUR']}>
                            <CarteDons />
                        </PrivateRoute>
                    } />

                    <Route path="*" element={<Navigate to="/" />} />
                </Routes>
            </BrowserRouter>
        </AuthProvider>
    )
}