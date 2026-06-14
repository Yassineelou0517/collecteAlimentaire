import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './Beneficiaire.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function Beneficiaire() {
    const { user } = useAuth()
    const [distributions, setDistributions] = useState([])
    const [loading, setLoading] = useState(true)

    // FIX #14: useCallback pour stabiliser la dépendance du useEffect
    const chargerRecu = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        api.get(`/distributions/beneficiaire/${user.idUtilisateur}`)
            .then(res => setDistributions(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur API:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur])

    useEffect(() => {
        chargerRecu()
    }, [chargerRecu])

    const confirmerReception = async (idDistrib) => {
        try {
            await api.patch(`/distributions/confirmer/${idDistrib}`)
            alert('✅ Merci ! Votre réception a été enregistrée.')
            chargerRecu()
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la confirmation')
        }
    }

    return (
        <div className="bene-container">
            <Navbar />
            <main className="bene-content">
                <header className="bene-header">
                    <h1 className="bene-title">🎁 Mon Espace Solidarité</h1>
                    <p className="bene-subtitle">Confirmez la réception de vos dons une fois livrés.</p>
                </header>

                {loading ? (
                    <div className="loading-state">Chargement...</div>
                ) : distributions.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-icon">📦</div>
                        <p>Aucun don en attente de validation.</p>
                        <small>Si le livreur vient de passer, attendez quelques secondes et rafraîchissez.</small>
                    </div>
                ) : (
                    <div className="bene-stack">
                        {distributions.map(dist => {
                            const id = dist.idDistribution
                            const statut = dist.statut || 'INCONNU'
                            const quantite = dist.quantiteDistribueeKg ?? 0

                            // Label et couleur selon le statut
                            const statutLabel = {
                                'PREPAREE':  { text: '⏳ En préparation',      css: 'statut-preparee' },
                                'EN_COURS':  { text: '🚚 En cours de livraison', css: 'statut-en_cours' },
                                'LIVREE':    { text: '📬 Livré — à confirmer',  css: 'statut-livree' },
                                'CONFIRMEE': { text: '✅ Réception confirmée',  css: 'statut-confirmee' },
                            }[statut] || { text: statut, css: '' }

                            // Le bénéficiaire ne peut confirmer QUE si le livreur a déjà livré
                            const peutConfirmer = statut === 'EN_COURS' || statut === 'LIVREE'

                            return (
                                <div key={id} className={`bene-card ${statut === 'CONFIRMEE' ? 'card-confirmed' : ''}`}>
                                    <div className="bene-info">
                                        <div className="bene-card-header">
                                            <h3>Don de {dist.association?.nomAssociation || dist.association?.nom || 'Association Partenaire'}</h3>
                                            <span className={`badge-statut ${statutLabel.css}`}>
                                                {statutLabel.text}
                                            </span>
                                        </div>
                                        <div className="bene-details">
                                            <p><strong>📦 Type :</strong> {dist.collecte?.don?.typeAliment || dist.typeAliment || 'Ressources alimentaires'}</p>
                                            <p><strong>⚖️ Quantité :</strong> {Number.isInteger(Number(quantite)) ? `${quantite} unité(s)` : `${quantite} kg`}</p>
                                        </div>
                                    </div>
                                    <div className="bene-actions">
                                        {statut === 'CONFIRMEE' && (
                                            <div className="confirmed-msg">✅ Réception confirmée</div>
                                        )}
                                        {statut === 'PREPAREE' && (
                                            <div className="waiting-msg">
                                                <span>⏳</span>
                                                <p>En cours de préparation.<br /><small>Le bouton apparaîtra une fois le livreur en route.</small></p>
                                            </div>
                                        )}
                                        {peutConfirmer && (
                                            <button onClick={() => confirmerReception(id)} className="btn-confirm-receipt">
                                                ✅ Confirmer la réception
                                            </button>
                                        )}
                                    </div>
                                </div>
                            )
                        })}
                    </div>
                )}
            </main>
        </div>
    )
}
