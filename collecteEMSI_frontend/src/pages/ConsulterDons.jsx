import Navbar from '../components/Navbar'
import './ConsulterDons.css'
import { useAuth } from '../AuthContext'
import { useState, useEffect } from 'react'
import api from '../api'

export default function ConsulterDons() {
    const { user } = useAuth()
    const [dons, setDons] = useState([])
    const [loading, setLoading] = useState(true)
    const [filtre, setFiltre] = useState('tous')

    // Modal planification
    const [modalDon, setModalDon] = useState(null)
    const [planifForm, setPlanifForm] = useState({ datePrevue: '', itineraire: '' })
    const [planifLoading, setPlanifLoading] = useState(false)
    const [planifError, setPlanifError] = useState('')

    const chargerDons = () => {
        setLoading(true)
        const url = filtre === 'tous' ? `/dons?t=${Date.now()}` : `/dons/statut/${filtre}?t=${Date.now()}`
        api.get(url)
            .then(res => setDons(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur:', err))
            .finally(() => setLoading(false))
    }

    useEffect(() => { chargerDons() }, [filtre])

    const formatStatut = (s) => (s || '').replace('_', ' ')

    const ouvrirModal = (don) => {
        setModalDon(don)
        setPlanifForm({ datePrevue: '', itineraire: '' })
        setPlanifError('')
    }

    const confirmerPlanification = async (e) => {
        e.preventDefault()
        if (!planifForm.datePrevue) {
            setPlanifError('Veuillez sélectionner une date prévue.')
            return
        }
        setPlanifLoading(true)
        setPlanifError('')
        try {
            await api.post(`/collectes/planifier/${modalDon.idDon}`, {
                datePrevue: planifForm.datePrevue,
                itineraire: planifForm.itineraire || `Collecte de ${modalDon.typeAliment} à ${modalDon.localisation}`
            })
            setModalDon(null)
            chargerDons() // Recharger pour mettre à jour le statut du don
            alert(`✅ Collecte planifiée pour "${modalDon.typeAliment}" ! Elle apparaît maintenant dans le Suivi Flux.`)
        } catch (err) {
            setPlanifError(err.response?.data?.erreur || err.response?.data || 'Erreur lors de la planification.')
        } finally {
            setPlanifLoading(false)
        }
    }

    const isAssociation = user?.typeUtilisateur === 'ASSOCIATION'

    return (
        <div className="consult-container">
            <Navbar />
            <main className="consult-content">
                <header className="consult-header">
                    <h1 className="consult-title">🔍 Catalogue des Dons</h1>
                    <p className="consult-subtitle">Parcourez les ressources partagées par la communauté.</p>
                </header>

                <div className="filter-wrapper">
                    {['tous', 'PUBLIE', 'PLANIFIE', 'ATTRIBUE', 'COLLECTE', 'DISTRIBUE', 'ANNULE'].map(s => (
                        <button key={s} onClick={() => setFiltre(s)}
                            className={`btn-filter ${filtre === s ? 'active' : ''}`}>
                            {s === 'tous' ? 'Tous' : formatStatut(s)}
                        </button>
                    ))}
                </div>

                {loading ? (
                    <div className="loading-container">
                        <div className="spinner"></div>
                        <p>Chargement du catalogue...</p>
                    </div>
                ) : dons.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-icon">📂</div>
                        <p>Aucune ressource ne correspond à ce filtre.</p>
                    </div>
                ) : (
                    <div className="dons-grid">
                        {dons.map(don => (
                            <div key={don.idDon} className="don-card">
                                {don.photo ? (
                                    <div className="don-image-box">
                                        <img src={don.photo} alt={don.typeAliment} className="don-img" />
                                    </div>
                                ) : (
                                    <div className="don-image-placeholder"><span>📦</span></div>
                                )}
                                <div className="don-body">
                                    <h3 className="don-type">{don.typeAliment}</h3>
                                    <div className="don-meta">
                                        <p>📦 <strong>{don.quantiteKg} unités</strong></p>
                                        <p>📍 {don.localisation}</p>
                                        {don.description && <p>📝 {don.description}</p>}
                                        {don.dateExpiration && !don.dateExpiration.includes('2099') && (
                                            <p className="don-expiry">📅 Expire le : {don.dateExpiration.slice(0, 10)}</p>
                                        )}
                                    </div>
                                    <div className="don-footer">
                                        <span className={`badge-statut statut-${(don.statut || 'inconnu').toLowerCase()}`}>
                                            {formatStatut(don.statut)}
                                        </span>

                                        {/* ✅ Bouton visible uniquement pour les associations sur les dons PUBLIÉS */}
                                        {isAssociation && don.statut === 'PUBLIE' && (
                                            <button
                                                className="btn-planifier"
                                                onClick={() => ouvrirModal(don)}
                                            >
                                                🚚 Planifier la collecte
                                            </button>
                                        )}

                                        {/* Indicateur si déjà planifié */}
                                        {don.statut === 'PLANIFIE' && (
                                            <span className="badge-planifie">✅ Collecte planifiée</span>
                                        )}
                                    </div>
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </main>

            {/* ── MODAL PLANIFICATION ── */}
            {modalDon && (
                <div className="modal-overlay" onClick={() => setModalDon(null)}>
                    <div className="modal-planif-content" onClick={e => e.stopPropagation()}>
                        <div className="modal-planif-header">
                            <h2>🚚 Planifier la collecte</h2>
                            <button className="modal-close-btn" onClick={() => setModalDon(null)}>✕</button>
                        </div>

                        <div className="modal-planif-recap">
                            <p><strong>📦 Ressource :</strong> {modalDon.typeAliment}</p>
                            <p><strong>⚖️ Quantité :</strong> {modalDon.quantiteKg} unités</p>
                            <p><strong>📍 Lieu :</strong> {modalDon.localisation}</p>
                        </div>

                        {planifError && (
                            <div className="modal-planif-error">⚠️ {planifError}</div>
                        )}

                        <form onSubmit={confirmerPlanification} className="modal-planif-form">
                            <div className="modal-field">
                                <label>Date de collecte prévue *</label>
                                <input
                                    type="date"
                                    value={planifForm.datePrevue}
                                    onChange={e => setPlanifForm({ ...planifForm, datePrevue: e.target.value })}
                                    required
                                    min={new Date().toISOString().split('T')[0]}
                                    className="modal-input"
                                />
                            </div>
                            <div className="modal-field">
                                <label>Itinéraire / Note (optionnel)</label>
                                <textarea
                                    value={planifForm.itineraire}
                                    onChange={e => setPlanifForm({ ...planifForm, itineraire: e.target.value })}
                                    className="modal-textarea"
                                    rows={2}
                                    placeholder={`Ex: Récupérer à ${modalDon.localisation}, livrer entrepôt central`}
                                />
                            </div>
                            <div className="modal-planif-actions">
                                <button type="button" className="btn-modal-cancel" onClick={() => setModalDon(null)}>
                                    Annuler
                                </button>
                                <button type="submit" className="btn-modal-confirm" disabled={planifLoading}>
                                    {planifLoading ? 'Planification...' : '✅ Confirmer la planification'}
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
