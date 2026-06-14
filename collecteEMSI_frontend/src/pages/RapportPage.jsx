import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './RapportPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function RapportPage() {
    const { user } = useAuth()
    const [rapports, setRapports] = useState([])
    const [form, setForm] = useState({ periodeDebut: '', periodeFin: '', typeRapport: 'PDF' })
    const [loading, setLoading] = useState(true)
    const [generating, setGenerating] = useState(false)

    const chargerRapports = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        api.get(`/rapports/admin/${user.idUtilisateur}`)
            .then(res => setRapports(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur lors du chargement des rapports:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur])

    useEffect(() => { chargerRapports() }, [chargerRapports])

    const generer = async (e) => {
        e.preventDefault()
        if (form.periodeDebut > form.periodeFin) {
            alert('La date de début doit être antérieure à la date de fin.')
            return
        }

        setGenerating(true)
        try {
            const url = `/rapports/generer/${user.idUtilisateur}?periodeDebut=${form.periodeDebut}&periodeFin=${form.periodeFin}&typeRapport=${form.typeRapport}`

            if (form.typeRapport === 'PDF') {
                // ✅ FIX: téléchargement en blob pour avoir un vrai fichier PDF
                const response = await api.post(url, null, { responseType: 'blob' })

                const blob = new Blob([response.data], { type: 'application/pdf' })
                const downloadUrl = window.URL.createObjectURL(blob)
                const link = document.createElement('a')
                link.href = downloadUrl
                link.download = `rapport_${form.periodeDebut}_${form.periodeFin}.pdf`
                document.body.appendChild(link)
                link.click()
                link.remove()
                window.URL.revokeObjectURL(downloadUrl)
            } else {
                await api.post(url)
            }

            chargerRapports()
        } catch (err) {
            // Si blob, le body d'erreur est aussi un blob → le lire
            if (err.response?.data instanceof Blob) {
                const text = await err.response.data.text()
                try {
                    const json = JSON.parse(text)
                    alert(json.erreur || 'Erreur lors de la génération du rapport')
                } catch {
                    alert('Erreur lors de la génération du rapport')
                }
            } else {
                alert(err.response?.data?.erreur || 'Erreur lors de la génération du rapport')
            }
        } finally {
            setGenerating(false)
        }
    }

    const telechargerRapport = async (rapport) => {
        // Re-générer le PDF depuis le contenu sauvegardé
        try {
            const response = await api.post(
                `/rapports/generer/${user.idUtilisateur}?periodeDebut=${rapport.periodeDebut}&periodeFin=${rapport.periodeFin}&typeRapport=${rapport.typeRapport}`,
                null,
                { responseType: rapport.typeRapport === 'PDF' ? 'blob' : 'json' }
            )
            if (rapport.typeRapport === 'PDF') {
                const blob = new Blob([response.data], { type: 'application/pdf' })
                const url = window.URL.createObjectURL(blob)
                const link = document.createElement('a')
                link.href = url
                link.download = `rapport_${rapport.idRapport}.pdf`
                document.body.appendChild(link)
                link.click()
                link.remove()
                window.URL.revokeObjectURL(url)
            }
            // Après re-génération, recharger l'historique
            chargerRapports()
        } catch {
            alert('Impossible de télécharger ce rapport.')
        }
    }

    return (
        <div className="report-container">
            <Navbar />
            <main className="report-content">
                <header className="report-header">
                    <h1 className="report-title">📊 Rapports & Statistiques</h1>
                    <p className="report-subtitle">Générez des rapports détaillés pour suivre l'activité.</p>
                </header>

                <section className="report-form-card">
                    <h2>Nouveau Rapport</h2>
                    <form onSubmit={generer} className="report-grid-form">
                        <div className="report-field">
                            <label>Période de début</label>
                            <input type="date" value={form.periodeDebut}
                                onChange={e => setForm({ ...form, periodeDebut: e.target.value })}
                                required className="report-input" />
                        </div>
                        <div className="report-field">
                            <label>Période de fin</label>
                            <input type="date" value={form.periodeFin}
                                onChange={e => setForm({ ...form, periodeFin: e.target.value })}
                                required className="report-input" />
                        </div>
                        <div className="report-field">
                            <label>Format</label>
                            <select value={form.typeRapport}
                                onChange={e => setForm({ ...form, typeRapport: e.target.value })}
                                className="report-select">
                                <option value="PDF">Fichier PDF (.pdf)</option>
                                <option value="EXCEL">Tableau Excel (.xlsx)</option>
                            </select>
                        </div>
                        <button type="submit" className="btn-generate-report" disabled={generating}>
                            {generating ? '⏳ Génération...' : 'Générer le rapport'}
                        </button>
                    </form>
                </section>

                <section className="report-history">
                    <h2 className="section-subtitle">Historique des rapports</h2>
                    {loading ? (
                        <div className="loading-state">Récupération des archives...</div>
                    ) : rapports.length === 0 ? (
                        <div className="empty-state"><p>Aucun rapport généré pour le moment.</p></div>
                    ) : (
                        <div className="report-stack">
                            {rapports.map(r => (
                                <div key={r.idRapport} className="report-item-card">
                                    <div className="report-item-header">
                                        <div className="report-info">
                                            <h3>Rapport #{r.idRapport}</h3>
                                            <p className="report-dates">
                                                📅 {r.periodeDebut?.slice(0, 10)} ⮕ {r.periodeFin?.slice(0, 10)}
                                            </p>
                                            <p className="report-gen-date">
                                                Généré le {r.dateGeneration
                                                    ? new Date(r.dateGeneration).toLocaleString('fr-FR')
                                                    : '—'}
                                            </p>
                                        </div>
                                        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: '8px' }}>
                                            <span className={`badge-format format-${(r.typeRapport || 'pdf').toLowerCase()}`}>
                                                {r.typeRapport || '—'}
                                            </span>
                                            {/* ✅ Bouton téléchargement */}
                                            {r.typeRapport === 'PDF' && (
                                                <button
                                                    className="btn-download"
                                                    onClick={() => telechargerRapport(r)}
                                                    title="Télécharger le PDF"
                                                >
                                                    ⬇️ Télécharger
                                                </button>
                                            )}
                                        </div>
                                    </div>
                                    <div className="report-preview">
                                        <p className="preview-label">Aperçu :</p>
                                        <pre className="preview-content">{r.contenu || 'Aucun aperçu disponible.'}</pre>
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
