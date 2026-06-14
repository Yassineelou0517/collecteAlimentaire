import './Login.css';
import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../AuthContext';
import api from '../api';
// Assure-toi d'avoir importé ton nouveau logo ici
import logo from '../assets/emsi_login_logo.png';

export default function Login() {
    const { login } = useAuth();
    const navigate = useNavigate();
    const [form, setForm] = useState({ email: '', motDePasse: '' });
    const [erreur, setErreur] = useState('');
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setErreur('');

        try {
            // Utilisation de la route complète pour éviter les erreurs 404
            const res = await api.post('/utilisateurs/connexion', form);

            login(res.data);

            const type = res.data.typeUtilisateur;

            // Redirection basée sur le rôle
            switch (type) {
                case 'ADMINISTRATEUR':
                    navigate('/admin');
                    break;
                case 'DONATEUR':
                    navigate('/mes-dons');
                    break;
                case 'LIVREUR':
                    navigate('/missions');
                    break;
                case 'ASSOCIATION':
                    navigate('/association');
                    break;
                case 'BENEFICIAIRE':
                    navigate('/beneficiaire');
                    break;
                default:
                    navigate('/');
            }
        } catch (err) {
            // Gestion d'erreur plus précise pour le debug
            setErreur(err.response?.data?.erreur || 'Identifiants incorrects ou problème de connexion au serveur.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">
            <div className="login-card">
                <header className="login-header">
                    {/* Remplacement de l'émoji salade par ton logo EMSI */}
                    <img src={logo} alt="COLLECTE EMSI" className="login-logo-img" />
                    <h1 className="login-title">COLLECTE EMSI</h1>
                    <p className="login-subtitle">Plateforme de solidarité communautaire</p>
                </header>

                {erreur && (
                    <div className="login-error">
                        ⚠️ {erreur}
                    </div>
                )}

                <form onSubmit={handleSubmit} className="login-form">
                    <div className="input-group">
                        <label>Email professionnel / personnel</label>
                        <input
                            type="email"
                            name="email"
                            value={form.email}
                            onChange={handleChange}
                            required
                            className="login-input"
                            placeholder="votre@email.com"
                        />
                    </div>

                    <div className="input-group">
                        <label>Mot de passe</label>
                        <input
                            type="password"
                            name="motDePasse"
                            value={form.motDePasse}
                            onChange={handleChange}
                            required
                            className="login-input"
                            placeholder="••••••••"
                        />
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        className="btn-login"
                    >
                        {loading ? 'Connexion...' : 'Se connecter'}
                    </button>
                </form>

                <footer className="login-footer">
                    Pas encore membre ?{' '}
                    <Link to="/register" className="register-link">
                        Créer un compte gratuitement
                    </Link>
                </footer>
            </div>
        </div>
    );
}