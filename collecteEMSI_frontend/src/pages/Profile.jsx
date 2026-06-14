import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './Profile.css'
import { useState, useCallback } from 'react'
import api from '../api'

export default function Profile() {
    const { user, login } = useAuth()

    const [form, setForm] = useState({
        nom: user?.nom || '',
        prenom: user?.prenom || '',
        email: user?.email || '',
        telephone: user?.telephone || '',
        adresse: user?.adresse || '',
        ancienMotDePasse: '',
        nouveauMotDePasse: '',
    })
    const [message, setMessage] = useState('')
    const [erreur, setErreur] = useState('')
    const [loading, setLoading] = useState(false)

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value })

    const handleSubmit = async (e) => {
        e.preventDefault()
        setLoading(true)
        setMessage('')
        setErreur('')

        // FIX #26: Validation locale — si un seul champ mot de passe est rempli, bloquer
        if ((form.ancienMotDePasse && !form.nouveauMotDePasse) ||
            (!form.ancienMotDePasse && form.nouveauMotDePasse)) {
            setErreur("Veuillez remplir les deux champs de mot de passe pour le modifier.")
            setLoading(false)
            return
        }

        try {
            const res = await api.put(`/utilisateurs/modifier/${user.idUtilisateur}`, form)
            login(res.data)
            setMessage('Profil mis à jour avec succès !')
            setForm(prev => ({ ...prev, ancienMotDePasse: '', nouveauMotDePasse: '' }))
        } catch (err) {
            setErreur(err.response?.data?.erreur || 'Erreur lors de la mise à jour')
        } finally {
            setLoading(false)
        }
    }

    return (
        <div className="profile-container">
            <Navbar />
            <main className="profile-content">
                <h1 className="profile-title">👤 Mon Profil</h1>

                {message && <div className="alert-success">{message}</div>}
                {erreur && <div className="alert-error">{erreur}</div>}

                <div className="profile-card">
                    <div className="profile-card-header">
                        <div className="profile-avatar">
                            {user?.nom?.charAt(0)}{user?.prenom?.charAt(0)}
                        </div>
                        <div className="profile-user-summary">
                            <p className="user-full-name">{user?.nom} {user?.prenom}</p>
                            <p className="user-role-label">{user?.typeUtilisateur}</p>
                            <span className={`status-badge ${user?.statutCompte === 'VALIDE' ? 'status-valide' : 'status-pending'}`}>
                                {user?.statutCompte}
                            </span>
                        </div>
                    </div>

                    <form onSubmit={handleSubmit} className="profile-form">
                        <div className="form-row">
                            <div className="form-group">
                                <label>Nom</label>
                                <input name="nom" value={form.nom} onChange={handleChange} className="profile-input" />
                            </div>
                            <div className="form-group">
                                <label>Prénom</label>
                                <input name="prenom" value={form.prenom} onChange={handleChange} className="profile-input" />
                            </div>
                        </div>
                        <div className="form-group">
                            <label>Email</label>
                            <input type="email" name="email" value={form.email} onChange={handleChange} className="profile-input" />
                        </div>
                        <div className="form-row">
                            <div className="form-group">
                                <label>Téléphone</label>
                                <input name="telephone" value={form.telephone} onChange={handleChange} className="profile-input" />
                            </div>
                            <div className="form-group">
                                <label>Adresse</label>
                                <input name="adresse" value={form.adresse} onChange={handleChange} className="profile-input" />
                            </div>
                        </div>
                        <div className="password-security-section">
                            <h3 className="section-title">Sécurité du compte</h3>
                            <div className="form-row">
                                <div className="form-group">
                                    <label>Ancien mot de passe</label>
                                    <input type="password" name="ancienMotDePasse"
                                        value={form.ancienMotDePasse} onChange={handleChange}
                                        className="profile-input" placeholder="••••••••" />
                                </div>
                                <div className="form-group">
                                    <label>Nouveau mot de passe</label>
                                    <input type="password" name="nouveauMotDePasse"
                                        value={form.nouveauMotDePasse} onChange={handleChange}
                                        className="profile-input" placeholder="••••••••" />
                                </div>
                            </div>
                        </div>
                        <button type="submit" disabled={loading} className="btn-save-profile">
                            {loading ? 'Enregistrement...' : 'Sauvegarder les modifications'}
                        </button>
                    </form>
                </div>
            </main>
        </div>
    )
}
