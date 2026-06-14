import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './BesoinPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function BesoinPage() {
    const { user } = useAuth()
    const [besoins, setBesoins] = useState([])
    const [form, setForm] = useState({ typeAliment: '', quantiteSouhaiteeKg: '', urgence: '5' })
    const [loading, setLoading] = useState(true)

    const charger = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        api.get(`/besoins/beneficiaire/${user.idUtilisateur}`)
            .then(res => setBesoins(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur chargement besoins:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur])

    useEffect(() => { charger() }, [charger])

    const handleSubmit = async (e) => {
        e.preventDefault()
        try {
            await api.post(`/besoins/ajouter/${user.idUtilisateur}`, {
                typeAliment: form.typeAliment,
                quantiteSouhaiteeKg: parseFloat(form.quantiteSouhaiteeKg),
                urgence: parseInt(form.urgence)
            })
            alert('Votre demande de ressource a été enregistrée !')
            setForm({ typeAliment: '', quantiteSouhaiteeKg: '', urgence: '5' })
            charger()
        } catch (err) {
            alert(err.response?.data?.erreur || "Erreur lors de l'ajout")
        }
    }

    const supprimer = async (id) => {
        if (!window.confirm('Supprimer cette demande ?')) return
        try {
            await api.delete(`/besoins/${id}`)
            // FIX #17: Utiliser uniquement idBesoin (camelCase), pas besoin_id
            setBesoins(prev => prev.filter(b => b.idBesoin !== id))
        } catch (err) {
            alert('Erreur lors de la suppression')
        }
    }

    return (
        <div className="besoin-container">
            <Navbar />
            <main className="besoin-content">
                <header className="besoin-header">
                    <h1 className="besoin-title">📝 Mes Demandes d'Aide</h1>
                    <p className="besoin-subtitle">Déclarez vos besoins essentiels pour les associations.</p>
                </header>

                <section className="besoin-form-card">
                    <h2>Déclarer un nouveau besoin</h2>
                    <form onSubmit={handleSubmit} className="besoin-grid-form">
                        <div className="besoin-field">
                            <label>Nature de la ressource</label>
                            <input value={form.typeAliment}
                                onChange={e => setForm({ ...form, typeAliment: e.target.value })}
                                required className="besoin-input"
                                placeholder="Ex: Vêtements enfant, Riz, Savon..." />
                        </div>
                        <div className="besoin-field">
                            <label>Quantité / Unités</label>
                            <input type="number" step="0.1" value={form.quantiteSouhaiteeKg}
                                onChange={e => setForm({ ...form, quantiteSouhaiteeKg: e.target.value })}
                                required className="besoin-input" placeholder="Ex: 5" />
                        </div>
                        <div className="besoin-field">
                            <label>Niveau d'Urgence (1-10)</label>
                            <input type="number" min="1" max="10" value={form.urgence}
                                onChange={e => setForm({ ...form, urgence: e.target.value })}
                                required className="besoin-input" />
                        </div>
                        <button type="submit" className="btn-submit-besoin">Enregistrer la demande</button>
                    </form>
                </section>

                <section className="besoin-history">
                    <h2 className="section-subtitle">Demandes en cours</h2>
                    {loading ? (
                        <div className="loading-state">Synchronisation avec les associations...</div>
                    ) : besoins.length === 0 ? (
                        <div className="empty-state">Aucune demande active pour le moment.</div>
                    ) : (
                        <div className="besoin-stack">
                            {besoins.map(b => (
                                // FIX #17: Utiliser uniquement b.idBesoin (camelCase)
                                <div key={b.idBesoin} className="besoin-item-card">
                                    <div className="besoin-main-info">
                                        <h3>{b.typeAliment}</h3>
                                        <p className="besoin-details">
                                            📦 Volume souhaité : <strong>{b.quantiteSouhaiteeKg}</strong>
                                        </p>
                                        <p className="besoin-date">
                                            📅 Déclaré le : {b.dateDeclaration?.slice(0, 10) || '—'}
                                        </p>
                                    </div>
                                    <div className="besoin-actions">
                                        <span className={`badge-urgence ${b.urgence >= 7 ? 'urgence-haute' : 'urgence-basse'}`}>
                                            Urgence {b.urgence}/10
                                        </span>
                                        <button onClick={() => supprimer(b.idBesoin)}
                                            className="btn-delete-besoin" title="Supprimer la demande">🗑️</button>
                                    </div>
                                </div>
                            ))}
                        </div>
                    )}
                </section>
            </main>
        </div>
    )
}
