import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './DistributionPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function DistributionPage() {
    const { user } = useAuth()
    const [distributions, setDistributions] = useState([])
    const [loading, setLoading] = useState(true)

    // Modal pour choisir un livreur avant de lancer l'expédition
    const [livreurModal, setLivreurModal] = useState(null) // distribution sélectionnée
    const [livreurs, setLivreurs] = useState([])
    const [idLivreurChoisi, setIdLivreurChoisi] = useState('')
    const [livreurError, setLivreurError] = useState('')

    const charger = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)

        const endpoint = user.typeUtilisateur === 'ASSOCIATION'
            ? `/distributions/association/${user.idUtilisateur}`
            : `/distributions/beneficiaire/${user.idUtilisateur}`

        api.get(endpoint)
            .then(res => setDistributions(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur chargement distributions:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur, user?.typeUtilisateur])

    useEffect(() => { charger() }, [charger])

    // Charger la liste des livreurs disponibles pour le modal
    useEffect(() => {
        if (user?.typeUtilisateur !== 'ASSOCIATION') return
        api.get('/livreurs')
            .then(res => setLivreurs(Array.isArray(res.data) ? res.data.filter(l => l.disponible !== false) : []))
            .catch(() => setLivreurs([]))
    }, [user?.typeUtilisateur])

    // Ouvrir le modal de choix de livreur
    const ouvrirLivreurModal = (distrib) => {
        setLivreurModal(distrib)
        setIdLivreurChoisi('')
        setLivreurError('')
    }

    // Confirmer le lancement de l'expédition avec notification au livreur
    const confirmerExpedition = async (e) => {
        e.preventDefault()
        setLivreurError('')

        try {
            // 1. Mettre la distribution EN_COURS
            await api.patch(`/distributions/livrer/${livreurModal.idDistribution}`)

            // 2. Notifier le livreur choisi (si sélectionné)
            if (idLivreurChoisi) {
                const typeAliment = livreurModal.collecte?.don?.typeAliment
                    || livreurModal.typeAliment
                    || 'ressources'
                const quantite = livreurModal.quantiteDistribueeKg ?? '?'
                const lieu = livreurModal.collecte?.don?.localisation
                    || livreurModal.localisation
                    || ''

                const benefNom = livreurModal.beneficiaires?.length > 0
                    ? livreurModal.beneficiaires.map(b => `${b.nom} ${b.prenom}`).join(', ')
                    : 'Foyer rattaché'

                await api.post(
                    `/notifications/envoyer/${idLivreurChoisi}`,
                    null,
                    {
                        params: {
                            message: `🚚 Nouvelle mission de livraison !\n` +
                                `Ressource : ${typeAliment} (${quantite} unités)\n` +
                                `Lieu de collecte : ${lieu || 'Voir détails'}\n` +
                                `Destinataire : ${benefNom}\n` +
                                `Acceptez la mission dans l'onglet "Missions".`,
                            typeNotif: 'MISSION_LIVRAISON'
                        }
                    }
                )
            }

            setLivreurModal(null)
            charger()
        } catch (err) {
            setLivreurError(err.response?.data?.erreur || 'Erreur lors du lancement de l\'expédition')
        }
    }

    const confirmer = async (id) => {
        try {
            await api.patch(`/distributions/confirmer/${id}`)
            charger()
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la confirmation')
        }
    }

    // Label quantité : si entier → "3 unités", sinon → "3.5 kg"
    const labelQuantite = (qte) => {
        if (qte == null) return '—'
        const n = Number(qte)
        if (Number.isInteger(n)) return `${n} unité${n > 1 ? 's' : ''}`
        return `${n} kg`
    }

    // Nom de la ressource : depuis collecte.don ou typeAliment direct
    const nomRessource = (d) =>
        d.collecte?.don?.typeAliment || d.typeAliment || '—'

    // Bénéficiaires affichés
    const benefLabel = (d) => {
        if (!d.beneficiaires || d.beneficiaires.length === 0) return 'Foyer rattaché'
        if (d.beneficiaires.length === 1) {
            const b = d.beneficiaires[0]
            return `${b.nom || ''} ${b.prenom || ''}`.trim() || 'Bénéficiaire #' + b.idUtilisateur
        }
        return `${d.beneficiaires.length} bénéficiaires`
    }

    return (
        <div className="distrib-container">
            <Navbar />
            <main className="distrib-content">
                <header className="distrib-header">
                    <h1 className="distrib-title">
                        {user?.typeUtilisateur === 'ASSOCIATION' ? '🤝 Suivi des Expéditions' : '🎁 Mes Réceptions'}
                    </h1>
                    <p className="distrib-subtitle">
                        {user?.typeUtilisateur === 'ASSOCIATION'
                            ? "Gérez l'acheminement des ressources vers les bénéficiaires."
                            : "Suivez l'arrivée de vos dons et confirmez la bonne réception."}
                    </p>
                </header>

                {loading ? (
                    <div className="loading-state">Synchronisation du registre logistique...</div>
                ) : distributions.length === 0 ? (
                    <div className="empty-state"><p>Aucun mouvement enregistré.</p></div>
                ) : (
                    <div className="distrib-stack">
                        {distributions.map(d => (
                            <div key={d.idDistribution} className="distrib-card">
                                <div className="distrib-main-info">
                                    <div className="distrib-id-row">
                                        <h3>
                                            {nomRessource(d) !== '—'
                                                ? `📦 ${nomRessource(d)}`
                                                : `Lot #${d.idDistribution}`}
                                        </h3>
                                        <span className={`badge-statut statut-${(d.statut || 'inconnu').toLowerCase()}`}>
                                            {(d.statut || '—').replace(/_/g, ' ')}
                                        </span>
                                    </div>

                                    <div className="distrib-details">
                                        <p>
                                            <strong>📦 Quantité :</strong>
                                            {labelQuantite(d.quantiteDistribueeKg)}
                                        </p>
                                        <p>
                                            <strong>📅 Date :</strong>
                                            {d.dateDistribution?.slice(0, 10) || '—'}
                                        </p>
                                        <p>
                                            <strong>
                                                {user?.typeUtilisateur === 'ASSOCIATION' ? '👤 Destinataire :' : '🏢 Association :'}
                                            </strong>
                                            {user?.typeUtilisateur === 'ASSOCIATION'
                                                ? benefLabel(d)
                                                : (d.association?.nomAssociation || d.association?.nom || '—')}
                                        </p>
                                        {d.collecte?.don?.localisation && (
                                            <p>
                                                <strong>📍 Lieu :</strong>
                                                {d.collecte.don.localisation}
                                            </p>
                                        )}
                                        {d.collecte?.don?.description && (
                                            <p>
                                                <strong>📝 Détails :</strong>
                                                {d.collecte.don.description}
                                            </p>
                                        )}
                                        <p>
                                            <strong>🔖 Réf. :</strong>
                                            #{d.idDistribution}
                                        </p>
                                    </div>
                                </div>

                                <div className="distrib-actions">
                                    {user?.typeUtilisateur === 'ASSOCIATION' && d.statut === 'PREPAREE' && (
                                        <button
                                            onClick={() => ouvrirLivreurModal(d)}
                                            className="btn-distrib btn-livrer"
                                        >
                                            🚀 Lancer l'expédition
                                        </button>
                                    )}
                                    {user?.typeUtilisateur === 'BENEFICIAIRE' && (d.statut === 'EN_COURS' || d.statut === 'LIVREE') && (
                                        <button onClick={() => confirmer(d.idDistribution)} className="btn-distrib btn-confirmer">
                                            ✅ Confirmer la remise
                                        </button>
                                    )}
                                    {user?.typeUtilisateur === 'ASSOCIATION' && d.statut === 'EN_COURS' && (
                                        <span className="info-txt">🚚 En cours de livraison...</span>
                                    )}
                                    {d.statut === 'CONFIRMEE' && (
                                        <span className="badge-statut statut-confirmee">✅ Livraison confirmée</span>
                                    )}
                                </div>
                            </div>
                        ))}
                    </div>
                )}
            </main>

            {/* ── MODAL : Choisir un livreur avant de lancer l'expédition ── */}
            {livreurModal && (
                <div className="modal-overlay" onClick={() => setLivreurModal(null)}>
                    <div className="modal-livreur-content" onClick={e => e.stopPropagation()}>
                        <div className="modal-distrib-header">
                            <h2>🚀 Lancer l'expédition</h2>
                            <button className="modal-close-btn" onClick={() => setLivreurModal(null)}>✕</button>
                        </div>

                        <div className="modal-recap-colis">
                            <p><strong>Ressource :</strong> {nomRessource(livreurModal)}</p>
                            <p><strong>Quantité :</strong> {labelQuantite(livreurModal.quantiteDistribueeKg)}</p>
                            <p><strong>Destinataire :</strong> {benefLabel(livreurModal)}</p>
                        </div>

                        {livreurError && (
                            <div className="modal-distrib-error">⚠️ {livreurError}</div>
                        )}

                        <form onSubmit={confirmerExpedition} className="modal-distrib-form">
                            <div className="modal-field">
                                <label>Livreur à notifier (optionnel)</label>
                                {livreurs.length === 0 ? (
                                    <p className="modal-no-benef">
                                        ℹ️ Aucun livreur disponible — l'expédition sera lancée sans assignation.
                                        Les livreurs verront la mission dans leur onglet.
                                    </p>
                                ) : (
                                    <select
                                        value={idLivreurChoisi}
                                        onChange={e => setIdLivreurChoisi(e.target.value)}
                                        className="modal-select"
                                    >
                                        <option value="">— Notifier sans livreur spécifique —</option>
                                        {livreurs.map(l => (
                                            <option key={l.idUtilisateur} value={l.idUtilisateur}>
                                                {l.nom} {l.prenom}
                                                {l.vehicule ? ` — ${l.vehicule}` : ''}
                                                {l.disponible ? ' ✅' : ''}
                                            </option>
                                        ))}
                                    </select>
                                )}
                            </div>

                            <div className="modal-distrib-actions">
                                <button type="button" className="btn-modal-cancel" onClick={() => setLivreurModal(null)}>
                                    Annuler
                                </button>
                                <button type="submit" className="btn-modal-confirm">
                                    🚀 Confirmer le lancement
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
