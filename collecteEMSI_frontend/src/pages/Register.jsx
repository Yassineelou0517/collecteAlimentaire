import './Register.css';
import { useState } from 'react';
import api from '../api';
import { useNavigate, Link } from 'react-router-dom';
// Import du nouveau logo
import logo from '../assets/emsi_login_logo.png';

const TYPES = ['DONATEUR', 'ASSOCIATION', 'LIVREUR', 'BENEFICIAIRE'];
// Terminologie généralisée pour tous types de dons
const TYPES_DONATEUR = ['ENTREPRISE', 'COMMERCE', 'PARTICULIER', 'RESTAURANT'];

export default function Register() {
    const navigate = useNavigate();
    const [form, setForm] = useState({
        nom: '', prenom: '', email: '', motDePasse: '',
        telephone: '', adresse: '', typeUtilisateur: '',
        typeDonateur: '', nomAssociation: '', zoneAction: '',
        typeVehicule: '', capaciteKg: '', idSocial: '', nombrePersonnes: ''
    });
    const [erreur, setErreur] = useState('');
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setErreur('');

        const payload = {
            typeUtilisateur: form.typeUtilisateur,
            nom: form.nom,
            prenom: form.prenom,
            email: form.email,
            motDePasse: form.motDePasse,
            telephone: form.telephone,
            adresse: form.adresse,
        };

        if (form.typeUtilisateur === 'DONATEUR') {
            payload.typeDonateur = form.typeDonateur;
        } else if (form.typeUtilisateur === 'ASSOCIATION') {
            payload.nomAssociation = form.nomAssociation;
            payload.zoneAction = form.zoneAction;
        } else if (form.typeUtilisateur === 'LIVREUR') {
            payload.typeVehicule = form.typeVehicule;
            payload.capaciteKg = parseFloat(form.capaciteKg) || 0.0;
        } else if (form.typeUtilisateur === 'BENEFICIAIRE') {
            payload.idSocial = form.idSocial;
            payload.nombrePersonnes = parseInt(form.nombrePersonnes) || 0;
        }

        try {
            // Utilisation de la route complète pour l'inscription
            await api.post('/utilisateurs/inscrire', payload);
            alert("Inscription réussie sur NT3AWNOU EMSI !");
            navigate('/login');
        } catch (err) {
            console.error("Erreur Inscription:", err.response?.data);
            const errorMsg = err.response?.data?.message || err.response?.data?.erreur || "Erreur de validation. Vérifiez vos informations.";
            setErreur(errorMsg);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="register-page">
            <div className="register-card">
                <header className="register-header">
                    <img src={logo} alt="NT3AWNOU EMSI" className="register-logo-img" />
                    <h1 className="register-title">Créer un compte</h1>
                    <p className="register-subtitle">Rejoignez le réseau d'entraide</p>
                </header>

                {erreur && <div className="error-alert">⚠️ {erreur}</div>}

                <form onSubmit={handleSubmit} className="register-form">
                    <div className="form-row">
                        <div className="input-group">
                            <label>Nom</label>
                            <input name="nom" value={form.nom} onChange={handleChange} required
                                   className="register-input" placeholder="Nom" />
                        </div>
                        <div className="input-group">
                            <label>Prénom</label>
                            <input name="prenom" value={form.prenom} onChange={handleChange} required
                                   className="register-input" placeholder="Prénom" />
                        </div>
                    </div>

                    <div className="input-group">
                        <label>Email (Professionnel ou Personnel)</label>
                        <input type="email" name="email" value={form.email} onChange={handleChange} required
                               className="register-input" placeholder="votre@email.com" />
                    </div>

                    <div className="input-group">
                        <label>Mot de passe</label>
                        <input type="password" name="motDePasse" value={form.motDePasse} onChange={handleChange} required
                               className="register-input" placeholder="••••••••" />
                    </div>

                    <div className="form-row">
                        <div className="input-group">
                            <label>Téléphone</label>
                            <input name="telephone" value={form.telephone} onChange={handleChange}
                                   className="register-input" placeholder="06XXXXXXXX" />
                        </div>
                        <div className="input-group">
                            <label>Adresse</label>
                            <input name="adresse" value={form.adresse} onChange={handleChange}
                                   className="register-input" placeholder="Ville, Quartier..." />
                        </div>
                    </div>

                    <div className="input-group">
                        <label>Votre profil</label>
                        <select name="typeUtilisateur" value={form.typeUtilisateur} onChange={handleChange} required
                                className="register-select">
                            <option value="">-- Sélectionner un profil --</option>
                            {TYPES.map(t => <option key={t} value={t}>{t}</option>)}
                        </select>
                    </div>

                    {form.typeUtilisateur && (
                        <div className="role-specific-section">
                            {form.typeUtilisateur === 'DONATEUR' && (
                                <div className="input-group">
                                    <label>Secteur d'activité / Type</label>
                                    <select name="typeDonateur" value={form.typeDonateur} onChange={handleChange} required className="register-select">
                                        <option value="">-- Choisir --</option>
                                        {TYPES_DONATEUR.map(t => <option key={t} value={t}>{t}</option>)}
                                    </select>
                                </div>
                            )}

                            {form.typeUtilisateur === 'ASSOCIATION' && (
                                <div className="form-row">
                                    <div className="input-group">
                                        <label>Nom de l'organisation</label>
                                        <input name="nomAssociation" value={form.nomAssociation} onChange={handleChange} required className="register-input" />
                                    </div>
                                    <div className="input-group">
                                        <label>Zone d'intervention</label>
                                        <input name="zoneAction" value={form.zoneAction} onChange={handleChange} required className="register-input" />
                                    </div>
                                </div>
                            )}

                            {form.typeUtilisateur === 'LIVREUR' && (
                                <div className="form-row">
                                    <div className="input-group">
                                        <label>Type de véhicule</label>
                                        <input name="typeVehicule" value={form.typeVehicule} onChange={handleChange} required className="register-input" placeholder="Ex: Camion, Voiture..." />
                                    </div>
                                    <div className="input-group">
                                        <label>Capacité de charge (kg)</label>
                                        <input type="number" name="capaciteKg" value={form.capaciteKg} onChange={handleChange} required className="register-input" />
                                    </div>
                                </div>
                            )}

                            {form.typeUtilisateur === 'BENEFICIAIRE' && (
                                <div className="form-row">
                                    <div className="input-group">
                                        <label>N° Identifiant Social / Dossier</label>
                                        <input name="idSocial" value={form.idSocial} onChange={handleChange} required className="register-input" />
                                    </div>
                                    <div className="input-group">
                                        <label>Nombre de personnes</label>
                                        <input type="number" name="nombrePersonnes" value={form.nombrePersonnes} onChange={handleChange} required className="register-input" />
                                    </div>
                                </div>
                            )}
                        </div>
                    )}

                    <button type="submit" disabled={loading} className="btn-register">
                        {loading ? 'Création en cours...' : "Finaliser l'inscription"}
                    </button>
                </form>

                <footer className="register-footer">
                    Déjà membre ? <Link to="/login">Se connecter ici</Link>
                </footer>
            </div>
        </div>
    );
}