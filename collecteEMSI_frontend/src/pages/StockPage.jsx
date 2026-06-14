import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './StockPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function StockPage() {
    const { user } = useAuth()
    const [stocks, setStocks] = useState([])
    const [loading, setLoading] = useState(true)
    const [form, setForm] = useState({ typeAliment: '', quantiteDisponibleKg: '', seuilAlerte: '5' })

    // ── Modal de distribution
    const [modalStock, setModalStock] = useState(null)  // stock en cours de distribution
    const [beneficiaires, setBeneficiaires] = useState([])
    const [distribForm, setDistribForm] = useState({ quantite: '', idBeneficiaire: '' })
    const [distribError, setDistribError] = useState('')

    const chargerInventaire = useCallback(async () => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        try {
            const res = await api.get(`/stocks/association/${user.idUtilisateur}`)
            const sorted = (Array.isArray(res.data) ? res.data : []).sort((a, b) => {
                const aLow = (a.quantiteDisponibleKg ?? 0) <= (a.seuilAlerte ?? 0)
                const bLow = (b.quantiteDisponibleKg ?? 0) <= (b.seuilAlerte ?? 0)
                return bLow - aLow
            })
            setStocks(sorted)
        } catch (err) {
            console.error("Erreur de chargement de l'inventaire:", err)
        } finally {
            setLoading(false)
        }
    }, [user?.idUtilisateur])

    useEffect(() => { chargerInventaire() }, [chargerInventaire])

    // Charger les bénéficiaires rattachés à cette association
    useEffect(() => {
        if (!user?.idUtilisateur) return
        api.get(`/beneficiaires/association/${user.idUtilisateur}`)
            .then(res => setBeneficiaires(Array.isArray(res.data) ? res.data : []))
            .catch(() => setBeneficiaires([]))
    }, [user?.idUtilisateur])

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            await api.post(`/stocks/creer/${user.idUtilisateur}`, {
                ...form,
                quantiteDisponibleKg: Number(form.quantiteDisponibleKg),
                seuilAlerte: Number(form.seuilAlerte)
            })
            chargerInventaire()
            setForm({ typeAliment: '', quantiteDisponibleKg: '', seuilAlerte: '5' })
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la création')
        }
    }

    const mettreAJourQuantite = async (id, variation) => {
        try {
            await api.patch(`/stocks/majQuantite/${id}?quantite=${variation}`)
            chargerInventaire()
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur de mise à jour')
        }
    }

    // Ouvrir le modal de distribution
    const ouvrirDistribModal = (stock) => {
        setModalStock(stock)
        setDistribForm({ quantite: '', idBeneficiaire: '' })
        setDistribError('')
    }

    const fermerModal = () => {
        setModalStock(null)
        setDistribError('')
    }

    const confirmerDistribution = async (e) => {
        e.preventDefault()
        setDistribError('')

        const quantiteChoisie = Number(distribForm.quantite)
        if (!quantiteChoisie || quantiteChoisie <= 0) {
            setDistribError('Veuillez saisir une quantité valide.')
            return
        }
        if (quantiteChoisie > (modalStock.quantiteDisponibleKg ?? 0)) {
            setDistribError(`Stock insuffisant. Disponible : ${modalStock.quantiteDisponibleKg ?? 0}`)
            return
        }

        try {
            let distribId

            if (modalStock.idCollecte) {
                const res = await api.post(
                    `/distributions/creer/${user.idUtilisateur}/${modalStock.idCollecte}`,
                    { quantiteDistribueeKg: quantiteChoisie }
                )
                distribId = res.data?.idDistribution
            } else {
                const res = await api.post(
                    `/distributions/creerManuel/${user.idUtilisateur}`,
                    {
                        quantiteDistribueeKg: quantiteChoisie,
                        typeAliment: modalStock.typeAliment,
                        idStock: modalStock.idStock
                    }
                )
                distribId = res.data?.idDistribution
            }

            // Si un bénéficiaire spécifique est choisi, l'associer
            if (distribId && distribForm.idBeneficiaire) {
                try {
                    await api.patch(
                        `/distributions/${distribId}/beneficiaires`,
                        [parseInt(distribForm.idBeneficiaire)]
                    )
                } catch (_) { /* best-effort */ }
            }

            fermerModal()
            chargerInventaire()
        } catch (err) {
            setDistribError(err.response?.data?.erreur || 'Erreur lors de la création de la distribution')
        }
    }

    return (
        <div className="stock-container">
            <Navbar />
            <main className="stock-content">
                <header className="stock-header">
                    <h1 className="stock-title">📦 Inventaire & Ressources</h1>
                    <p className="stock-subtitle">
                        Gérez vos stocks et préparez les distributions pour {user?.nom || 'votre association'}.
                    </p>
                </header>

                <section className="stock-form-card">
                    <h2>Enregistrer une nouvelle ressource</h2>
                    <form onSubmit={handleSubmit} className="stock-grid-form">
                        <div className="stock-field">
                            <label>Désignation</label>
                            <input value={form.typeAliment}
                                onChange={e => setForm({ ...form, typeAliment: e.target.value })}
                                required className="stock-input" placeholder="Ex: Vêtements, Riz..." />
                        </div>
                        <div className="stock-field">
                            <label>Quantité (unité/kg)</label>
                            <input type="number" value={form.quantiteDisponibleKg}
                                onChange={e => setForm({ ...form, quantiteDisponibleKg: e.target.value })}
                                required className="stock-input" placeholder="0" min="0" step="any" />
                        </div>
                        <div className="stock-field">
                            <label>Seuil d'alerte</label>
                            <input type="number" value={form.seuilAlerte}
                                onChange={e => setForm({ ...form, seuilAlerte: e.target.value })}
                                required className="stock-input" min="0" />
                        </div>
                        <button type="submit" className="btn-add-stock">Ajouter</button>
                    </form>
                </section>

                {loading ? (
                    <div className="loading-state">Synchronisation avec l'entrepôt...</div>
                ) : (
                    <div className="stock-stack">
                        {stocks.length === 0 ? (
                            <div className="empty-stock-msg">
                                <p>Aucune ressource en stock. Ajoutez-en une via le formulaire ci-dessus.</p>
                            </div>
                        ) : stocks.map(s => {
                            const qte = s.quantiteDisponibleKg ?? 0
                            const seuil = s.seuilAlerte ?? 0
                            const isLow = qte <= seuil
                            return (
                                <div key={s.idStock} className={`stock-item-card ${isLow ? 'alert-low-stock' : 'status-ok'}`}>
                                    <div className="stock-info">
                                        <div className="stock-label-row">
                                            <h3>{s.typeAliment}</h3>
                                            {isLow && <span className="badge-warning">⚠️ Stock Faible</span>}
                                            {!s.idCollecte && (
                                                <span className="badge-manuel" title="Stock saisi manuellement">📝 Manuel</span>
                                            )}
                                        </div>
                                        {/* ✅ FIX: afficher "unités" sans le mot "kg" */}
                                        <p className="stock-qty-text">
                                            Disponible : <strong>{qte} unité{qte > 1 ? 's' : ''}</strong>
                                            <span className="stock-threshold"> (Seuil : {seuil})</span>
                                        </p>
                                    </div>
                                    <div className="stock-controls">
                                        <button
                                            onClick={() => ouvrirDistribModal(s)}
                                            className="btn-distrib-action"
                                            title="Créer une distribution depuis ce stock"
                                            disabled={qte <= 0}
                                        >
                                            🤝 Distribuer
                                        </button>
                                        <div className="qty-adj-btns">
                                            <button onClick={() => mettreAJourQuantite(s.idStock, 5)} className="btn-stock-plus">+5</button>
                                            <button onClick={() => mettreAJourQuantite(s.idStock, -5)}
                                                className="btn-stock-minus" disabled={qte < 5}>-5</button>
                                        </div>
                                    </div>
                                </div>
                            )
                        })}
                    </div>
                )}
            </main>

            {/* ── MODAL DE DISTRIBUTION (inline, remplace le prompt) ── */}
            {modalStock && (
                <div className="modal-overlay" onClick={fermerModal}>
                    <div className="modal-distrib-content" onClick={e => e.stopPropagation()}>
                        <div className="modal-distrib-header">
                            <h2>🤝 Créer une distribution</h2>
                            <button className="modal-close-btn" onClick={fermerModal}>✕</button>
                        </div>

                        <div className="modal-stock-info">
                            <span className="modal-stock-name">{modalStock.typeAliment}</span>
                            <span className="modal-stock-available">
                                Disponible : <strong>{modalStock.quantiteDisponibleKg ?? 0} unités</strong>
                            </span>
                        </div>

                        {distribError && (
                            <div className="modal-distrib-error">⚠️ {distribError}</div>
                        )}

                        <form onSubmit={confirmerDistribution} className="modal-distrib-form">
                            <div className="modal-field">
                                <label>Quantité à distribuer</label>
                                <input
                                    type="number"
                                    min="0.1"
                                    step="any"
                                    max={modalStock.quantiteDisponibleKg ?? 0}
                                    value={distribForm.quantite}
                                    onChange={e => setDistribForm({ ...distribForm, quantite: e.target.value })}
                                    required
                                    className="modal-input"
                                    placeholder={`Max : ${modalStock.quantiteDisponibleKg ?? 0}`}
                                    autoFocus
                                />
                            </div>

                            <div className="modal-field">
                                <label>Bénéficiaire destinataire</label>
                                {beneficiaires.length === 0 ? (
                                    <p className="modal-no-benef">
                                        ℹ️ Aucun bénéficiaire rattaché — la distribution sera assignée à tous les foyers par défaut.
                                    </p>
                                ) : (
                                    <select
                                        value={distribForm.idBeneficiaire}
                                        onChange={e => setDistribForm({ ...distribForm, idBeneficiaire: e.target.value })}
                                        className="modal-select"
                                    >
                                        <option value="">— Tous les bénéficiaires rattachés —</option>
                                        {beneficiaires.map(b => (
                                            <option key={b.idUtilisateur} value={b.idUtilisateur}>
                                                {b.nom} {b.prenom}
                                                {b.nombrePersonnes ? ` (${b.nombrePersonnes} pers.)` : ''}
                                                {b.scorePriorite ? ` — urgence ${b.scorePriorite}` : ''}
                                            </option>
                                        ))}
                                    </select>
                                )}
                            </div>

                            <div className="modal-distrib-actions">
                                <button type="button" className="btn-modal-cancel" onClick={fermerModal}>
                                    Annuler
                                </button>
                                <button type="submit" className="btn-modal-confirm">
                                    ✅ Confirmer la distribution
                                </button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    )
}
