import './MissionsDisponibles.css'
import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function MissionsDisponibles() {
    const { user } = useAuth()

    // ── Onglet actif : 'livraisons' ou 'collectes'
    const [onglet, setOnglet] = useState('livraisons')

    // ── Livraisons (distributions EN_COURS)
    const [missions, setMissions] = useState([])
    const [loading, setLoading] = useState(true)

    // ── Collectes PLANIFIEES sans livreur (à accepter)
    const [collectesDisponibles, setCollectesDisponibles] = useState([])
    const [loadingCollectes, setLoadingCollectes] = useState(true)

    const [mesCollectes, setMesCollectes] = useState([])
    const [loadingMesCollectes, setLoadingMesCollectes] = useState(true)

    const [position, setPosition] = useState('')
    const [livraisonsConfirmees, setLivraisonsConfirmees] = useState([])
    const [historique, setHistorique] = useState([])
    const [loadingHistorique, setLoadingHistorique] = useState(true)
    const [showHistorique, setShowHistorique] = useState(false)

    // ─────────────────────────────────────────────
    //  CHARGEMENT
    // ─────────────────────────────────────────────

    const chargerMissions = useCallback(() => {
        setLoading(true)
        api.get('/distributions/statut/EN_COURS')
            .then(res => setMissions(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur missions:', err))
            .finally(() => setLoading(false))
    }, [])

    // NOUVEAU — collectes PLANIFIEES sans livreur = à accepter
    const chargerCollectesDisponibles = useCallback(() => {
        setLoadingCollectes(true)
        api.get('/collectes/disponibles')
            .then(res => setCollectesDisponibles(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur collectes:', err))
            .finally(() => setLoadingCollectes(false))
    }, [])

    const chargerMesCollectes = useCallback(() => {
        setLoadingMesCollectes(true)
        api.get(`/collectes/livreur/${user.idUtilisateur}`)
            .then(res => setMesCollectes(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur mes collectes:', err))
            .finally(() => setLoadingMesCollectes(false))
    }, [user?.idUtilisateur])

    const chargerHistorique = useCallback(() => {
        setLoadingHistorique(true)
        Promise.all([
            api.get('/distributions/statut/LIVREE'),
            api.get('/distributions/statut/CONFIRMEE')
        ])
            .then(([livrees, confirmees]) => {
                const toutes = [
                    ...(Array.isArray(livrees.data) ? livrees.data : []),
                    ...(Array.isArray(confirmees.data) ? confirmees.data : [])
                ]
                toutes.sort((a, b) => new Date(b.dateDistribution) - new Date(a.dateDistribution))
                setHistorique(toutes)
            })
            .catch(err => console.error('Erreur historique:', err))
            .finally(() => setLoadingHistorique(false))
    }, [])

    useEffect(() => {
        if (user?.idUtilisateur) {
            chargerMissions()
            chargerCollectesDisponibles()
            chargerHistorique()
            chargerMesCollectes()
        }
    }, [user?.idUtilisateur, chargerMissions, chargerCollectesDisponibles, chargerHistorique])

    // ─────────────────────────────────────────────
    //  ACTIONS
    // ─────────────────────────────────────────────

    const mettreAJourPosition = async () => {
        if (!position.trim()) return alert('Entrez une ville.')
        try {
            await api.patch(`/livreurs/position/${user.idUtilisateur}?position=${encodeURIComponent(position)}`)
            alert('✅ Position mise à jour !')
        } catch (err) {
            alert('Erreur lors de la mise à jour de la position')
        }
    }

    // NOUVEAU — accepter une collecte planifiée
    const accepterCollecte = async (collecte) => {
        try {
            await api.patch(`/collectes/accepter/${collecte.idCollecte}/${user.idUtilisateur}`)
            alert(`✅ Mission #${collecte.idCollecte} acceptée ! Rendez-vous dans l'onglet "Collectes".`)
            chargerCollectesDisponibles()
            chargerMesCollectes()
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de l\'acceptation')
        }
    }

    const confirmerLivraison = async (dist) => {
        if (!window.confirm(`Confirmer que vous avez livré "${nomRessource(dist)}" ?`)) return
        try {
            const res = await api.patch(`/distributions/marquerLivre/${dist.idDistribution}`)
            const data = res.data
            setMissions(prev => prev.filter(d => d.idDistribution !== dist.idDistribution))
            setLivraisonsConfirmees(prev => [{
                id: dist.idDistribution,
                ressource: nomRessource(dist),
                quantite: labelQuantite(dist.quantiteDistribueeKg),
                association: dist.association?.nomAssociation || dist.association?.nom || '—',
                message: data.infoReception || 'Livraison enregistrée.',
                beneficiaires: data.beneficiaires || [],
                receptionConfirmee: data.receptionConfirmee || false,
                date: new Date().toLocaleDateString('fr-FR')
            }, ...prev])
            chargerHistorique()
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la confirmation')
        }
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRES
    // ─────────────────────────────────────────────

    const nomRessource = (d) =>
        d.collecte?.don?.typeAliment || d.typeAliment || 'Ressources'

    const labelQuantite = (qte) => {
        if (qte == null) return '—'
        const n = Number(qte)
        return Number.isInteger(n) ? `${n} unité${n > 1 ? 's' : ''}` : `${n} kg`
    }

    const benefLabel = (d) => {
        if (!d.beneficiaires || d.beneficiaires.length === 0) return 'Foyer rattaché'
        if (d.beneficiaires.length === 1) {
            const b = d.beneficiaires[0]
            return `${b.nom || ''} ${b.prenom || ''}`.trim() || `Bénéficiaire #${b.idUtilisateur}`
        }
        return `${d.beneficiaires.length} bénéficiaires`
    }

    const statutBadge = (statut) => {
        const map = {
            LIVREE:    { label: '📦 Livrée',    bg: '#dbeafe', color: '#1e40af' },
            CONFIRMEE: { label: '✅ Confirmée', bg: '#d1fae5', color: '#065f46' },
            EN_COURS:  { label: '🚚 En cours',  bg: '#fef9c3', color: '#854d0e' },
        }
        const s = map[statut] || { label: statut, bg: '#f1f5f9', color: '#475569' }
        return (
            <span style={{
                background: s.bg, color: s.color,
                padding: '3px 10px', borderRadius: '20px',
                fontSize: '0.78rem', fontWeight: 700, whiteSpace: 'nowrap'
            }}>{s.label}</span>
        )
    }

    // ─────────────────────────────────────────────
    //  RENDER
    // ─────────────────────────────────────────────

    return (
        <div className="mission-container">
            <Navbar />
            <main className="mission-content">
                <header className="mission-header">
                    <h1>🚚 Missions Disponibles</h1>
                    <p>Gérez vos collectes et livraisons.</p>
                </header>

                {/* ── BARRE POSITION ── */}
                <div className="position-bar">
                    <input
                        value={position}
                        onChange={e => setPosition(e.target.value)}
                        placeholder="📍 Mettre à jour votre ville (ex: Rabat)..."
                    />
                    <button onClick={mettreAJourPosition}>Mettre à jour</button>
                </div>



                {/* ── ONGLETS ── */}
                <div className="missions-tabs">
                    <button className={`tab-btn ${onglet === 'livraisons' ? 'active' : ''}`}
                            onClick={() => setOnglet('livraisons')}>
                        📦 Livraisons à effectuer
                        {missions.length > 0 && <span className="tab-count">{missions.length}</span>}
                    </button>
                    <button className={`tab-btn ${onglet === 'collectes' ? 'active' : ''}`}
                            onClick={() => setOnglet('collectes')}>
                        🏗️ Collectes à accepter
                        {collectesDisponibles.length > 0 && <span className="tab-count">{collectesDisponibles.length}</span>}
                    </button>
                    <button className={`tab-btn ${onglet === 'mes-collectes' ? 'active' : ''}`}
                            onClick={() => setOnglet('mes-collectes')}>
                        📋 Mes collectes
                        {mesCollectes.filter(c => c.statut !== 'TERMINEE').length > 0 &&
                            <span className="tab-count">{mesCollectes.filter(c => c.statut !== 'TERMINEE').length}</span>}
                    </button>
                </div>

                {/* ── ONGLET LIVRAISONS ── */}
                {onglet === 'livraisons' && (
                    <>
                        {livraisonsConfirmees.map(info => (
                            <div key={info.id} className="livraison-result-card">
                                <div className="livraison-result-header">
                                    <span className="livraison-result-icon">✅</span>
                                    <h3>Livraison #{info.id} effectuée !</h3>
                                    <button className="btn-dismiss"
                                            onClick={() => setLivraisonsConfirmees(prev => prev.filter(i => i.id !== info.id))}>
                                        ✕
                                    </button>
                                </div>
                                <div className="livraison-result-body">
                                    <div className="livraison-summary">
                                        <div className="summary-row"><span>📦 Ressource</span><strong>{info.ressource}</strong></div>
                                        <div className="summary-row"><span>⚖️ Quantité</span><strong>{info.quantite}</strong></div>
                                        <div className="summary-row"><span>🏢 Association</span><strong>{info.association}</strong></div>
                                        <div className="summary-row"><span>📅 Date</span><strong>{info.date}</strong></div>
                                    </div>
                                    <div className={`reception-status-box ${info.receptionConfirmee ? 'confirmed' : 'pending'}`}>
                                        <div className="reception-icon">{info.receptionConfirmee ? '🎉' : '⏳'}</div>
                                        <div className="reception-info">
                                            <p className="reception-title">
                                                {info.receptionConfirmee
                                                    ? 'Réception confirmée par le bénéficiaire !'
                                                    : 'En attente de confirmation du bénéficiaire'}
                                            </p>
                                            <p className="reception-detail">{info.message}</p>
                                            {info.beneficiaires.length > 0 && (
                                                <p className="reception-names">👤 {info.beneficiaires.join(', ')}</p>
                                            )}
                                        </div>
                                    </div>
                                    <p className="reception-hint">💡 Votre mission est terminée — merci !</p>
                                </div>
                            </div>
                        ))}

                        {loading ? <div className="spinner" /> : (
                            <div className="mission-stack">
                                {missions.length === 0 && livraisonsConfirmees.length === 0 ? (
                                    <p className="empty">Aucune livraison en attente.</p>
                                ) : missions.length === 0 ? null : (
                                    missions.map(d => (
                                        <div key={d.idDistribution} className="mission-card">
                                            <div className="mission-left">
                                                <div className="mission-card-header">
                                                    <h3>🚚 Mission #{d.idDistribution}</h3>
                                                    <span className="badge-livraison">À LIVRER</span>
                                                </div>
                                                <div className="mission-details">
                                                    <p><strong>📦 Ressource :</strong> {nomRessource(d)}</p>
                                                    <p><strong>⚖️ Quantité :</strong> {labelQuantite(d.quantiteDistribueeKg)}</p>
                                                    <p><strong>👤 Destinataire :</strong> {benefLabel(d)}</p>
                                                    <p><strong>🏢 Association :</strong> {d.association?.nomAssociation || d.association?.nom || '—'}</p>
                                                    {d.collecte?.don?.localisation && (
                                                        <p><strong>📍 Lieu :</strong> {d.collecte.don.localisation}</p>
                                                    )}
                                                    <p><strong>📅 Date :</strong> {d.dateDistribution?.slice(0, 10) || '—'}</p>
                                                </div>
                                            </div>
                                            <button className="btn-accepter" onClick={() => confirmerLivraison(d)}>
                                                ✅ Confirmer la livraison
                                            </button>
                                        </div>
                                    ))
                                )}
                            </div>
                        )}

                        {/* Historique */}
                        <div className="historique-section">
                            <button className="btn-toggle-historique" onClick={() => setShowHistorique(prev => !prev)}>
                                📋 {showHistorique ? 'Masquer' : 'Voir'} l'historique des livraisons
                                <span className="historique-count">{historique.length}</span>
                                <span style={{ marginLeft: 8 }}>{showHistorique ? '▲' : '▼'}</span>
                            </button>
                            {showHistorique && (
                                <div className="historique-container">
                                    {loadingHistorique ? <div className="spinner" />
                                        : historique.length === 0 ? <p className="empty">Aucune livraison dans l'historique.</p>
                                            : historique.map(d => {
                                                const estConfirmee = d.statut === 'CONFIRMEE'
                                                return (
                                                    <div key={d.idDistribution} className={`historique-card ${estConfirmee ? 'confirmed' : 'livree'}`}>
                                                        <div className="historique-card-header">
                                                            <div className="historique-id">
                                                                <span className="historique-icon">{estConfirmee ? '✅' : '📦'}</span>
                                                                <span>Mission #{d.idDistribution}</span>
                                                            </div>
                                                            {statutBadge(d.statut)}
                                                        </div>
                                                        <div className="historique-details">
                                                            <div className="histo-row"><span className="histo-label">Ressource</span><span className="histo-value">{nomRessource(d)}</span></div>
                                                            <div className="histo-row"><span className="histo-label">Quantité</span><span className="histo-value">{labelQuantite(d.quantiteDistribueeKg)}</span></div>
                                                            <div className="histo-row"><span className="histo-label">Association</span><span className="histo-value">{d.association?.nomAssociation || d.association?.nom || '—'}</span></div>
                                                            <div className="histo-row"><span className="histo-label">Bénéficiaire(s)</span><span className="histo-value">{benefLabel(d)}</span></div>
                                                            <div className="histo-row"><span className="histo-label">Date</span><span className="histo-value">{d.dateDistribution ? new Date(d.dateDistribution).toLocaleDateString('fr-FR', { day: '2-digit', month: 'long', year: 'numeric' }) : '—'}</span></div>
                                                        </div>
                                                        {estConfirmee && (
                                                            <div className="reception-confirmed-banner">
                                                                🎉 Livraison et réception confirmées — Mission accomplie !
                                                            </div>
                                                        )}
                                                    </div>
                                                )
                                            })
                                    }
                                </div>
                            )}
                        </div>
                    </>
                )}

                {/* ── ONGLET COLLECTES À ACCEPTER ── */}
                {onglet === 'collectes' && (
                    <div className="mission-stack">
                        {loadingCollectes ? <div className="spinner" /> :
                            collectesDisponibles.length === 0 ? (
                                <p className="empty">Aucune collecte disponible pour le moment.</p>
                            ) : (
                                collectesDisponibles.map(c => (
                                    <div key={c.idCollecte} className="mission-card collecte-card-style">
                                        <div className="mission-left">
                                            <div className="mission-card-header">
                                                <h3>🏗️ Collecte #{c.idCollecte}</h3>
                                                <span className="badge-collecte">DISPONIBLE</span>
                                                {c.don?.scoreUrgence >= 75 && (
                                                    <span className="badge-urgent">🔴 URGENT</span>
                                                )}
                                            </div>
                                            <div className="mission-details">
                                                <p><strong>📦 Don :</strong> {c.don?.typeAliment || '—'}</p>
                                                <p><strong>⚖️ Quantité :</strong> {labelQuantite(c.don?.quantiteKg)}</p>
                                                <p><strong>📍 Lieu de collecte :</strong> {c.don?.localisation || '—'}</p>
                                                {c.datePrevue && (
                                                    <p><strong>📅 Date prévue :</strong> {new Date(c.datePrevue).toLocaleDateString('fr-FR')}</p>
                                                )}
                                                {c.don?.dateExpiration && (
                                                    <p><strong>⏰ Expiration don :</strong> {new Date(c.don.dateExpiration).toLocaleDateString('fr-FR')}</p>
                                                )}
                                            </div>
                                        </div>
                                        <button className="btn-accepter btn-accepter-collecte" onClick={() => accepterCollecte(c)}>
                                            🤝 Accepter la collecte
                                        </button>
                                    </div>
                                ))
                            )
                        }
                    </div>
                )}

                {/* ── ONGLET MES COLLECTES ── */}
                {onglet === 'mes-collectes' && (
                    <div className="mission-stack">
                        {loadingMesCollectes ? <div className="spinner" /> :
                            mesCollectes.length === 0 ? (
                                <p className="empty">Vous n'avez aucune collecte acceptée.</p>
                            ) : mesCollectes.map(c => {
                                const STATUT_STYLE = {
                                    ASSIGNEE:  { bg: '#fef9c3', color: '#854d0e', label: '👤 Assignée' },
                                    EN_COURS:  { bg: '#dbeafe', color: '#1e40af', label: '🚚 En cours' },
                                    TERMINEE:  { bg: '#d1fae5', color: '#065f46', label: '✅ Terminée' },
                                    PLANIFIEE: { bg: '#f3e8ff', color: '#6b21a8', label: '📅 Planifiée' },
                                }
                                const s = STATUT_STYLE[c.statut] || { bg: '#f1f5f9', color: '#475569', label: c.statut }
                                return (
                                    <div key={c.idCollecte} className={`mission-card ${c.statut === 'TERMINEE' ? 'opacity-done' : ''}`}>
                                        <div className="mission-left">
                                            <div className="mission-card-header">
                                                <h3>🏗️ Collecte #{c.idCollecte}</h3>
                                                <span style={{ background: s.bg, color: s.color, padding: '3px 12px', borderRadius: '20px', fontSize: '0.75rem', fontWeight: 700 }}>
                                    {s.label}
                                </span>
                                            </div>
                                            <div className="mission-details">
                                                <p><strong>📦 Don :</strong> {c.don?.typeAliment || '—'}</p>
                                                <p><strong>⚖️ Quantité :</strong> {labelQuantite(c.don?.quantiteKg)}</p>
                                                <p><strong>📍 Lieu :</strong> {c.don?.localisation || '—'}</p>
                                                {c.datePrevue && <p><strong>📅 Date prévue :</strong> {new Date(c.datePrevue).toLocaleString('fr-FR')}</p>}
                                                {c.dateReelle && <p><strong>🏁 Réalisée le :</strong> {new Date(c.dateReelle).toLocaleString('fr-FR')}</p>}
                                            </div>
                                        </div>
                                        <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                                            {c.statut === 'ASSIGNEE' && (
                                                <button className="btn-accepter" style={{ background: 'linear-gradient(135deg,#3b82f6,#2563eb)' }}
                                                        onClick={async () => {
                                                            try {
                                                                await api.patch(`/collectes/demarrer/${c.idCollecte}`)
                                                                chargerMesCollectes()
                                                            } catch (err) { alert(err.response?.data?.erreur || 'Erreur') }
                                                        }}>
                                                    🚀 Démarrer
                                                </button>
                                            )}
                                            {c.statut === 'EN_COURS' && (
                                                <button className="btn-accepter"
                                                        onClick={async () => {
                                                            try {
                                                                await api.patch(`/collectes/terminer/${c.idCollecte}`)
                                                                chargerMesCollectes()
                                                            } catch (err) { alert(err.response?.data?.erreur || 'Erreur') }
                                                        }}>
                                                    🏁 Terminer
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                )
                            })
                        }
                    </div>
                )}

            </main>
        </div>
    )
}