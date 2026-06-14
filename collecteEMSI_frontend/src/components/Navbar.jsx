import './Navbar.css';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import api from '../api';
import logo from '../assets/emsi_login_logo.png';

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();
    const location = useLocation();

    const handleLogout = async () => {
        try {
            if (user?.idUtilisateur) {
                await api.post(`/utilisateurs/deconnexion/${user.idUtilisateur}`);
            }
        } catch (error) {
            console.error("Erreur déconnexion:", error);
        }
        logout();
        navigate('/login');
    };

    const links = {
        DONATEUR: [
            { to: '/mes-dons', label: 'Mes Dons' },
            { to: '/publier-don', label: 'Publier' },
            { to: '/consulter-dons', label: 'Consulter' },
        ],
        LIVREUR: [
            { to: '/missions', label: 'Missions' },
        ],
        ASSOCIATION: [
            { to: '/association', label: 'Dashboard' },
            { to: '/stock', label: 'Inventaire' }, // Terme généralisé
            { to: '/distributions', label: 'Distributions' },
        ],
        BENEFICIAIRE: [
            { to: '/beneficiaire', label: 'Mes Aides' },
            { to: '/besoins', label: 'Besoins' },
        ],
        ADMINISTRATEUR: [
            { to: '/admin', label: 'Dashboard' },
            { to: '/rapports', label: 'Rapports' },
        ],
    };

    const userLinks = links[user?.typeUtilisateur] || [];

    return (
        <nav className="modern-nav">
            <div className="nav-wrapper">
                <Link to="/home" className="nav-logo">
                    <img src={logo} alt="SolidarLink Logo" className="logo-img" style={{height: '45px'}} />
                    {/* Nouveau nom suggéré pour la polyvalence */}
                    <span className="logo-text">COLLECTE <span>EMSI</span></span>
                </Link>

                <ul className="nav-menu">
                    {userLinks.map(link => (
                        <li key={link.to}>
                            <Link
                                to={link.to}
                                className={`menu-link ${location.pathname === link.to ? 'active' : ''}`}
                            >
                                {link.label}
                            </Link>
                        </li>
                    ))}
                </ul>

                <div className="nav-actions">
                    <Link to="/notifications" className="icon-btn" title="Notifications">
                        <span className="notif-dot"></span>
                        🔔
                    </Link>

                    <div className="user-profile-pill">
                        <Link to="/profile" className="profile-info">
                            <div className="avatar-mini">
                                {user?.prenom?.charAt(0) || 'U'}
                            </div>
                            <span className="user-name">{user?.prenom}</span>
                        </Link>
                        <button onClick={handleLogout} className="logout-trigger" title="Déconnexion">
                            🚪
                        </button>
                    </div>
                </div>
            </div>
        </nav>
    );
}