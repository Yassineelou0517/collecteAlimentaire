import './Home.css';
import Navbar from '../components/Navbar';
import { useAuth } from '../AuthContext';
import { Link } from 'react-router-dom';

const cardsParRole = {
    DONATEUR: [
        { to: '/publier-don', icon: '📤', label: 'Publier un don', desc: 'Partager vos surplus ou ressources' },
        { to: '/mes-dons', icon: '📦', label: 'Mes dons', desc: 'Historique de vos contributions' },
        { to: '/consulter-dons', icon: '🔍', label: 'Consulter', desc: 'Explorer les dons disponibles' },
    ],
    LIVREUR: [
        { to: '/missions', icon: '🚛', label: 'Missions disponibles', desc: 'Collectes en attente de transport' },
    ],
    ASSOCIATION: [
        { to: '/association', icon: '📊', label: 'Tableau de bord', desc: 'Vue d\'ensemble de l\'activité' },
        { to: '/stock', icon: '🏭', label: 'Inventaire', desc: 'Gérer les stocks de ressources' },
        { to: '/distributions', icon: '🤝', label: 'Distributions', desc: 'Organiser la remise aux bénéficiaires' },
    ],
    BENEFICIAIRE: [
        { to: '/beneficiaire', icon: '🎁', label: 'Mes aides', desc: 'Suivre les dons qui vous sont destinés' },
        { to: '/besoins', icon: '📝', label: 'Mes besoins', desc: 'Déclarer vos besoins essentiels' },
    ],
    ADMINISTRATEUR: [
        { to: '/admin', icon: '⚙️', label: 'Administration', desc: 'Contrôle des accès et comptes' },
        { to: '/rapports', icon: '📈', label: 'Rapports', desc: 'Statistiques de l\'impact social' },
        { to: '/attributions', icon: '🔗', label: 'Attributions', desc: 'Gérer les liens dons-associations' },
    ],
};

export default function Home() {
    const { user } = useAuth();
    // On normalise le rôle au cas où il y aurait des minuscules dans la BDD
    const role = user?.typeUtilisateur?.toUpperCase();
    const cards = cardsParRole[role] || [];

    return (
        <div className="home-container">
            <Navbar />
            <main className="home-content">
                <header className="home-header">
                    <h1 className="home-welcome">
                        Bonjour, <span>{user?.prenom}</span> 👋
                    </h1>
                    <p className="home-subtitle">Bienvenue sur votre espace de solidarité.</p>
                </header>

                <div className="dashboard-grid">
                    {cards.map(card => (
                        <Link key={card.to} to={card.to} className="nav-card">
                            <div className="card-icon">{card.icon}</div>
                            <div className="card-body">
                                <h2 className="card-label">{card.label}</h2>
                                <p className="card-desc">{card.desc}</p>
                            </div>
                        </Link>
                    ))}

                    <Link to="/notifications" className="nav-card card-notif">
                        <div className="card-icon">🔔</div>
                        <div className="card-body">
                            <h2 className="card-label">Notifications</h2>
                            <p className="card-desc">Alertes et mises à jour en temps réel</p>
                        </div>
                    </Link>
                </div>
            </main>
        </div>
    );
}