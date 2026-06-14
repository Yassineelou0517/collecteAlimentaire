import { Link } from 'react-router-dom';
import './LandingPage.css';
import logo from '../assets/emsi_login_logo.png';

export default function LandingPage() {
    return (
        <div className="landing-container">
            {/* Barre de navigation moderne */}
            <nav className="landing-nav">
                <div className="nav-logo-container">
                    <img src={logo} alt="SolidarLink Logo" className="nav-logo-img" />
                    <span className="logo-text">COLLECTE <span>EMSI</span></span>
                </div>
                <div className="nav-auth">
                    <Link to="/login" className="btn-nav-login">Connexion</Link>
                    <Link to="/register" className="btn-nav-register">S'inscrire</Link>
                </div>
            </nav>

            {/* Section Principale (Hero) */}
            <main className="landing-hero">
                <div className="hero-overlay"></div>
                <div className="hero-content">
                    <h1 className="hero-title">
                        Ensemble, luttons pour un <span>partage solidaire</span> au Maroc
                    </h1>
                    <p className="hero-subtitle">
                        La plateforme qui connecte donateurs, associations et bénévoles
                        pour redistribuer les surplus essentiels — alimentaires, textiles ou matériels.
                    </p>
                    <div className="hero-cta">
                        <Link to="/register" className="btn-cta-primary">Rejoindre le mouvement</Link>
                        <Link to="/login" className="btn-cta-secondary">Proposer un don</Link>
                    </div>
                </div>
            </main>

            {/* Section des Rôles */}
            <section className="landing-features">
                <div className="feature-card">
                    <div className="feature-icon-wrapper">🏢</div>
                    <h3>Donateurs</h3>
                    <p>Entreprises et particuliers, offrez vos surplus de ressources et réduisez le gaspillage.</p>
                </div>
                <div className="feature-card">
                    <div className="feature-icon-wrapper">🤝</div>
                    <h3>Associations</h3>
                    <p>Récupérez et gérez l'inventaire des dons pour les distribuer à vos bénéficiaires.</p>
                </div>
                <div className="feature-card">
                    <div className="feature-icon-wrapper">🚛</div>
                    <h3>Livreurs</h3>
                    <p>Acheminez les ressources essentielles vers les points de collecte et de distribution.</p>
                </div>
                {/* ✅ Carte Bénéficiaires - emoji corrigé */}
                <div className="feature-card">
                    <div className="feature-icon-wrapper">🙏</div>
                    <h3>Bénéficiaires</h3>
                    <p>Déclarez vos besoins alimentaires et recevez des aides adaptées grâce au réseau solidaire.</p>
                </div>
            </section>
        </div>
    );
}