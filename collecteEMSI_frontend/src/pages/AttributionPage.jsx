import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './AttribtionPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function AttributionPage() {
    const { user } = useAuth()
    const [attributions, setAttributions] = useState([])
    const [dons, setDons] = useState([])
    const [associations, setAssociations] = useState([])
    const [form, setForm] = useState({ idDon: '', idAssociation: '', quantiteKg: '' })
    const [loading, setLoading] = useState(true)

    const charger = useCallback(() => {
        setLoading(true)
        Promise.all([
            api.get('/attributions/toutes'),
            api.get('/dons/disponibles'),
            api.get('/associations')
        ]).then(([a, d, assoc]) => {
            setAttributions(Array.isArray(a.data) ? a.data : [])
            setDons(Array.isArray(d.data) ? d.data : [])
            setAssociations(Array.isArray(assoc.data) ? assoc.data : [])
        }).catch(err => console.error('Erreur de chargement:', err))
          .finally(() => setLoading(false))
    }, [])

    useEffect(() => { charger() }, [charger])

    const attribuer = async (e) => {
        e.preventDefault()
        // FIX #24: Validation avant envoi — évite d'envoyer NaN au backend
        if (!form.idDon || !form.idAssociation || !form.quantiteKg) {
            alert('Veuillez remplir tous les champs.')
            return
        }
        try {
            await api.post('/attributions/ajouter', {
                idDon: parseInt(form.idDon),
                idAssociation: parseInt(form.idAssociation),
                quantiteKg: parseFloat(form.quantiteKg)
            })
            alert('Attribution manuelle réussie !')
            setForm({ idDon: '', idAssociation: '', quantiteKg: '' })
            charger()
        } catch (err) {
            alert(err.response?.data?.erreur || "Erreur lors de l'attribution")
        }
    }

    const attribuerAuto = async () => {
        if (!window.confirm("Lancer l'algorithme d'attribution automatique ?")) return
        try {
            const res = await api.post('/attributions/automatique')
            alert(res.data?.message || 'Attribution automatique terminée !')
            charger()
        } catch (err) {
            alert(err.response?.data?.erreur || "Erreur lors de l'attribution automatique")
        }
    }

    return (
        <div className="attr-container">
            <Navbar />
            <main className="attr-content">
                <header className="attr-header">
                    <h1 className="attr-title">🔗 Gestion des Attributions</h1>
                </header>

                <section className="attr-form-card">
                    <div className="attr-form-header">
                        <h2>Nouvelle Attribution Manuelle</h2>
                        <button onClick={attribuerAuto} className="btn-auto-ai">
                            🤖 Attribution Auto
                        </button>
                    </div>
                    <form onSubmit={attribuer} className="attr-grid-form">
                        <div className="attr-field">
                            <label>Don disponible</label>
                            <select value={form.idDon}
                                onChange={e => setForm({ ...form, idDon: e.target.value })}
                                required className="attr-input">
                                <option value="">-- Sélectionner un don --</option>
                                {dons.map(d => (
                                    <option key={d.idDon} value={d.idDon}>
                                        {d.typeAliment} ({d.quantiteKg} kg) - {d.localisation}
                                    </option>
                                ))}
                            </select>
                        </div>
                        <div className="attr-field">
                            <label>Association bénéficiaire</label>
                            <select value={form.idAssociation}
                                onChange={e => setForm({ ...form, idAssociation: e.target.value })}
                                required className="attr-input">
                                <option value="">-- Sélectionner une association --</option>
                                {associations.map(a => (
                                    <option key={a.idUtilisateur} value={a.idUtilisateur}>
                                        {a.nomAssociation || a.nom}
                                    </option>
                                ))}
                            </select>
                        </div>
                        <div className="attr-field">
                            <label>Quantité à attribuer (kg)</label>
                            <input type="number" step="0.1" min="0.1"
                                value={form.quantiteKg}
                                onChange={e => setForm({ ...form, quantiteKg: e.target.value })}
                                required className="attr-input" placeholder="Ex: 10" />
                        </div>
                        <button type="submit" className="btn-submit-attr">Valider l'attribution</button>
                    </form>
                </section>

                <section className="attr-history">
                    <h2 className="section-subtitle">Historique des Attributions</h2>
                    {loading ? (
                        <div className="loading-spinner">Mise à jour...</div>
                    ) : attributions.length === 0 ? (
                        <div className="empty-state">Aucune attribution enregistrée.</div>
                    ) : (
                        <div className="attr-stack">
                            {attributions.map(a => (
                                <div key={a.idAttribution} className="attr-item-card">
                                    <div className="attr-info">
                                        <h3>Attribution #{a.idAttribution}</h3>
                                        <div className="attr-details">
                                            <p><strong>📦 Don :</strong> {a.don?.typeAliment} ({a.quantiteAttribueeKg} kg)</p>
                                            <p><strong>🏢 Association :</strong> {a.association?.nomAssociation || a.association?.nom}</p>
                                            <p className="attr-date">📅 {a.dateAttribution?.slice(0, 10) || '—'}</p>
                                        </div>
                                    </div>
                                    <div className="attr-status">
                                        <span className="badge-priority">Score Urgence : {a.priorite ?? 0}</span>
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
