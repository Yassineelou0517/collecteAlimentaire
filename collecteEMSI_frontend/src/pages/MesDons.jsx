import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './MesDons.css'
import { useState, useEffect, useCallback } from 'react'
import { useLocation } from 'react-router-dom'
import api from '../api'

export default function MesDons() {
    const { user } = useAuth()
    const location = useLocation()
    const [dons, setDons] = useState([])
    const [loading, setLoading] = useState(true)
    // Message de succès passé depuis PublierDon après publication
    const [flashMessage] = useState(location.state?.successMessage || '')
    const [donEnCoursDeModif, setDonEnCoursDeModif] = useState(null)
    const [showModal, setShowModal] = useState(false)

    const chargerDons = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        api.get(`/dons/donateur/${user.idUtilisateur}`)
            .then(res => setDons(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur chargement dons:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur])

    useEffect(() => { chargerDons() }, [chargerDons])

    const annuler = async (id) => {
        if (!window.confirm('Voulez-vous vraiment annuler ce don ?')) return
        try {
            await api.patch(`/dons/annuler/${id}`)
            setDons(prev => prev.map(d => d.idDon === id ? { ...d, statut: 'ANNULE' } : d))
            alert('Le don a été annulé avec succès.')
        } catch (err) {
            alert(err.response?.data?.erreur || "Erreur lors de l'annulation")
        }
    }

    const ouvrirModif = (don) => {
        setDonEnCoursDeModif({ ...don })
        setShowModal(true)
    }

    const handleModifChange = (e) => {
        const { name, value } = e.target
        setDonEnCoursDeModif(prev => ({ ...prev, [name]: value }))
    }

    const enregistrerModif = async (e) => {
        e.preventDefault()
        try {
            const res = await api.put(`/dons/modifier/${donEnCoursDeModif.idDon}`, donEnCoursDeModif)
            setDons(prev => prev.map(d => d.idDon === res.data.idDon ? res.data : d))
            setShowModal(false)
            alert('Don mis à jour avec succès !')
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la modification')
        }
    }

    return (
        <div className="mes-dons-container">
            <Navbar />
            <main className="mes-dons-content">
                <header className="mes-dons-header">
                    <h1 className="mes-dons-title">📦 Historique de Mes Contributions</h1>
                    <p className="mes-dons-subtitle">Gérez vos dons en cours et suivez leur impact solidaire.</p>
                </header>

                {flashMessage && (
                    <div className="alert-success-flash">{flashMessage}</div>
                )}

                {loading ? (
                    <div className="loading-state">Récupération de vos contributions...</div>
                ) : dons.length === 0 ? (
                    <div className="empty-state">Vous n'avez pas encore publié de dons.</div>
                ) : (
                    <div className="dons-stack">
                        {dons.map(don => (
                            <div key={don.idDon} className="don-item-card">
                                <div className="don-main-section">
                                    {don.photo ? (
                                        <img src={don.photo} alt={don.typeAliment} className="don-thumb" />
                                    ) : (
                                        <div className="don-thumb-placeholder">📦</div>
                                    )}
                                    <div className="don-text-info">
                                        <h3>{don.typeAliment}</h3>
                                        <p className="don-spec">
                                            Quantité : <strong>{don.quantiteKg}</strong> — 📍 {don.localisation}
                                        </p>
                                        {/* FIX #21: Protection si dateExpiration est null avant .includes() */}
                                        {don.dateExpiration && !don.dateExpiration.includes('2099') && (
                                            <p className="don-expiry">📅 Date limite : {don.dateExpiration.slice(0, 10)}</p>
                                        )}
                                    </div>
                                </div>
                                <div className="don-status-section">
                                    {/* FIX #22: Protection si statut est null avant .toLowerCase() */}
                                    <span className={`badge-statut statut-${(don.statut || 'inconnu').toLowerCase()}`}>
                                        {(don.statut || '—').replace('_', ' ')}
                                    </span>
                                    {don.statut === 'PUBLIE' && (
                                        <div className="don-actions">
                                            <button onClick={() => ouvrirModif(don)} className="btn-modifier-don">Modifier</button>
                                            <button onClick={() => annuler(don.idDon)} className="btn-annuler-don">Annuler</button>
                                        </div>
                                    )}
                                </div>
                            </div>
                        ))}
                    </div>
                )}

                {showModal && donEnCoursDeModif && (
                    <div className="modal-overlay">
                        <div className="modal-content">
                            <h2>Modifier la ressource</h2>
                            <form onSubmit={enregistrerModif}>
                                <div className="modal-form-group">
                                    <label>Désignation</label>
                                    <input name="typeAliment" value={donEnCoursDeModif.typeAliment || ''}
                                        onChange={handleModifChange} required />
                                </div>
                                <div className="modal-form-group">
                                    <label>Quantité / Unités</label>
                                    <input type="number" name="quantiteKg" value={donEnCoursDeModif.quantiteKg || ''}
                                        onChange={handleModifChange} required />
                                </div>
                                <div className="modal-form-group">
                                    <label>Localisation</label>
                                    <input name="localisation" value={donEnCoursDeModif.localisation || ''}
                                        onChange={handleModifChange} required />
                                </div>
                                <div className="modal-footer">
                                    <button type="submit" className="btn-valider">Enregistrer</button>
                                    <button type="button" onClick={() => setShowModal(false)} className="btn-fermer">Annuler</button>
                                </div>
                            </form>
                        </div>
                    </div>
                )}
            </main>
        </div>
    )
}
