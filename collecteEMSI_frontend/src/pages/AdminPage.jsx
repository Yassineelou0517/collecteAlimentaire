import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './AdminPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function AdminPage() {
    const { user } = useAuth()
    const [ongletActif, setOngletActif] = useState('comptes')
    const [utilisateurs, setUtilisateurs] = useState([])
    const [collectes, setCollectes] = useState([])
    const [distributions, setDistributions] = useState([])
    const [stats, setStats] = useState(null)
    const [loading, setLoading] = useState(true)
    const [filtre, setFiltre] = useState('tous')

    // FIX #11: useCallback pour stabiliser la référence et éviter les appels
    // infinis si chargerDonnees est dans un useEffect avec des dépendances
    const chargerDonnees = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        const ts = `?t=${Date.now()}`

        const baseCalls = [
            api.get(`/utilisateurs${ts}`),
            api.get(`/administrateurs/statistiques${ts}`)
        ]

        if (ongletActif === 'logistique') {
            baseCalls.push(api.get(`/collectes/toutes${ts}`))       // toutes les collectes
            baseCalls.push(api.get(`/distributions/toutes${ts}`))   // toutes les distributions
        }

        Promise.all(baseCalls)
            .then((responses) => {
                const [u, s, col, dist] = responses
                setUtilisateurs(Array.isArray(u.data) ? u.data : [])
                setStats(s.data)
                if (col?.data) setCollectes(Array.isArray(col.data) ? col.data : [])
                if (dist?.data) setDistributions(Array.isArray(dist.data) ? dist.data : [])
            })
            .catch(err => console.error('Erreur chargement admin:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur, ongletActif])

    useEffect(() => {
        chargerDonnees()
    }, [chargerDonnees])

    const changerStatut = async (idUtil, statut) => {
        const action = statut === 'VALIDE' ? 'valider'
            : statut === 'REFUSE' ? 'refuser'
            : 'suspendre'
        try {
            await api.patch(`/administrateurs/${action}/${user.idUtilisateur}/${idUtil}`)
            alert(`Statut mis à jour : ${statut}`)
            chargerDonnees()
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors du changement de statut')
        }
    }

    const rattacherBeneficiaire = async (idBenef, idAssoc) => {
        if (!idAssoc) return alert('Veuillez choisir une association.')
        try {
            await api.put(`/administrateurs/beneficiaires/${idBenef}/associer/${idAssoc}`)
            alert('Rattachement réussi !')
            chargerDonnees()
        } catch (err) {
            alert('Erreur lors du rattachement')
        }
    }

    const detacherBeneficiaire = async (idBenef) => {
        if (!window.confirm('Détacher ce bénéficiaire ?')) return
        try {
            await api.delete(`/administrateurs/beneficiaires/${idBenef}/detacher`)
            alert('Bénéficiaire détaché !')
            chargerDonnees()
        } catch (err) {
            alert('Erreur lors du détachement')
        }
    }

    const utilisateursFiltres = utilisateurs.filter(u =>
        filtre === 'tous' || u.statutCompte === filtre
    )

    return (
        <div className="admin-container">
            <Navbar />
            <main className="admin-content">
                <h1 className="admin-title">⚙️ Administration Système</h1>

                {stats && (
                    <div className="stats-grid">
                        <div className="stat-card"><span>👥</span><div><strong>{stats.totalUtilisateurs}</strong><p>Utilisateurs</p></div></div>
                        <div className="stat-card"><span>🚚</span><div><strong>{stats.totalCollectes}</strong><p>Collectes</p></div></div>
                        <div className="stat-card"><span>📦</span><div><strong>{stats.totalDistributions}</strong><p>Distributions</p></div></div>
                    </div>
                )}

                <div className="admin-tabs">
                    {['comptes', 'liaisons', 'logistique'].map(tab => (
                        <button key={tab} onClick={() => setOngletActif(tab)}
                            className={ongletActif === tab ? 'active' : ''}>
                            {tab === 'comptes' ? 'Validation Comptes'
                                : tab === 'liaisons' ? 'Rattachement'
                                : 'Suivi Flux'}
                        </button>
                    ))}
                </div>

                <div className="admin-card">
                    {loading ? (
                        <div className="loading-spinner">Chargement des données...</div>
                    ) : (
                        <>
                            {ongletActif === 'comptes' && (
                                <div className="tab-pane">
                                    <div className="filter-bar">
                                        {['tous', 'EN_ATTENTE', 'VALIDE', 'SUSPENDU', 'REFUSE'].map(f => (
                                            <button key={f} onClick={() => setFiltre(f)}
                                                className={`btn-filter ${filtre === f ? 'active' : ''}`}>{f}</button>
                                        ))}
                                    </div>
                                    <table className="admin-table">
                                        <thead><tr><th>Nom</th><th>Type</th><th>Statut</th><th>Actions</th></tr></thead>
                                        <tbody>
                                        {utilisateursFiltres.map(u => (
                                            <tr key={u.idUtilisateur}>
                                                <td><strong>{u.nom} {u.prenom}</strong></td>
                                                <td>{u.typeUtilisateur}</td>
                                                <td><span className={`badge-${u.statutCompte}`}>{u.statutCompte}</span></td>
                                                <td>
                                                    <div className="flex gap-1">
                                                        {u.statutCompte !== 'VALIDE' &&
                                                            <button onClick={() => changerStatut(u.idUtilisateur, 'VALIDE')} className="btn-v">Valider</button>}
                                                        {u.statutCompte !== 'SUSPENDU' &&
                                                            <button onClick={() => changerStatut(u.idUtilisateur, 'SUSPENDU')} className="btn-s">Suspendre</button>}
                                                        {u.statutCompte !== 'REFUSE' &&
                                                            <button onClick={() => changerStatut(u.idUtilisateur, 'REFUSE')} className="btn-r">Refuser</button>}
                                                    </div>
                                                </td>
                                            </tr>
                                        ))}
                                        </tbody>
                                    </table>
                                </div>
                            )}

                            {ongletActif === 'liaisons' && (
                                <div className="tab-pane">
                                    <table className="admin-table">
                                        <thead><tr><th>Bénéficiaire</th><th>État</th><th>Action</th></tr></thead>
                                        <tbody>
                                        {utilisateurs.filter(u => u.typeUtilisateur === 'BENEFICIAIRE').map(b => (
                                            <tr key={b.idUtilisateur}>
                                                <td><strong>{b.nom} {b.prenom}</strong></td>
                                                <td>
                                                    {b.association
                                                        ? <span className="badge-rattache">🔗 {b.association.nomAssociation}</span>
                                                        : '❌ Non rattaché'}
                                                </td>
                                                <td>
                                                    {!b.association ? (
                                                        <div className="flex gap-1">
                                                            <select id={`sel-${b.idUtilisateur}`} className="select-admin">
                                                                <option value="">Choisir...</option>
                                                                {utilisateurs
                                                                    .filter(u => u.typeUtilisateur === 'ASSOCIATION' && u.statutCompte === 'VALIDE')
                                                                    .map(as => (
                                                                        <option key={as.idUtilisateur} value={as.idUtilisateur}>
                                                                            {as.nomAssociation || as.nom}
                                                                        </option>
                                                                    ))}
                                                            </select>
                                                            <button className="btn-v"
                                                                onClick={() => rattacherBeneficiaire(
                                                                    b.idUtilisateur,
                                                                    document.getElementById(`sel-${b.idUtilisateur}`).value
                                                                )}>Lier</button>
                                                        </div>
                                                    ) : (
                                                        <button onClick={() => detacherBeneficiaire(b.idUtilisateur)} className="btn-r">Détacher</button>
                                                    )}
                                                </td>
                                            </tr>
                                        ))}
                                        </tbody>
                                    </table>
                                </div>
                            )}

                            {ongletActif === 'logistique' && (
                                <div className="tab-pane">
                                    <div className="logistique-container">

                                        {/* ── COLLECTES ── */}
                                        <div className="log-section">
                                            <h3>🚚 Collectes en cours</h3>
                                            <table className="admin-table">
                                                <thead>
                                                    <tr>
                                                        <th>ID</th>
                                                        <th>Ressource</th>
                                                        <th>Quantité</th>
                                                        <th>Lieu</th>
                                                        <th>Statut</th>
                                                        <th>Livreur</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    {collectes.length > 0 ? collectes.map(c => (
                                                        <tr key={c.idCollecte}>
                                                            <td>#{c.idCollecte}</td>
                                                            <td>{c.don?.typeAliment || c.itineraire || '—'}</td>
                                                            <td>{c.don?.quantiteKg != null
                                                                ? (Number.isInteger(Number(c.don.quantiteKg))
                                                                    ? `${c.don.quantiteKg} unités`
                                                                    : `${c.don.quantiteKg} kg`)
                                                                : '—'}
                                                            </td>
                                                            <td>{c.don?.localisation || '—'}</td>
                                                            <td><span className={`badge-statut badge-${(c.statut||'').toLowerCase()}`}>{c.statut || '—'}</span></td>
                                                            <td>{c.livreur ? `${c.livreur.nom} ${c.livreur.prenom}` : <em style={{color:'#94a3b8'}}>Non assigné</em>}</td>
                                                        </tr>
                                                    )) : <tr><td colSpan="6" style={{textAlign:'center',color:'#94a3b8',padding:'16px'}}>Aucune collecte.</td></tr>}
                                                </tbody>
                                            </table>
                                        </div>

                                        {/* ── DISTRIBUTIONS ── */}
                                        <div className="log-section">
                                            <h3>📦 Distributions effectuées</h3>
                                            <table className="admin-table">
                                                <thead>
                                                    <tr>
                                                        <th>ID</th>
                                                        <th>Ressource</th>
                                                        <th>Quantité</th>
                                                        <th>Association</th>
                                                        <th>Bénéficiaire(s)</th>
                                                        <th>Statut</th>
                                                        <th>Date</th>
                                                    </tr>
                                                </thead>
                                                <tbody>
                                                    {distributions.length > 0 ? distributions.map(d => {
                                                        const ressource = d.collecte?.don?.typeAliment || d.typeAliment || '—'
                                                        const qte = d.quantiteDistribueeKg
                                                        const qteLabel = qte != null
                                                            ? (Number.isInteger(Number(qte)) ? `${qte} unités` : `${qte} kg`)
                                                            : '—'
                                                        const assoc = d.association?.nomAssociation || d.association?.nom || '—'
                                                        const benefs = d.beneficiaires?.length > 0
                                                            ? d.beneficiaires.map(b => `${b.nom} ${b.prenom}`).join(', ')
                                                            : <em style={{color:'#94a3b8'}}>Non assigné</em>
                                                        const date = d.dateDistribution
                                                            ? new Date(d.dateDistribution).toLocaleDateString('fr-FR')
                                                            : '—'
                                                        const statut = d.statut || '—'
                                                        const statutColors = {
                                                            PREPAREE:  '#fef3c7|#92400e',
                                                            EN_COURS:  '#dbeafe|#1e40af',
                                                            LIVREE:    '#e0f2fe|#0369a1',
                                                            CONFIRMEE: '#d1fae5|#065f46',
                                                            ANNULEE:   '#fee2e2|#991b1b',
                                                        }
                                                        const [bg, color] = (statutColors[statut] || '#f1f5f9|#475569').split('|')
                                                        return (
                                                            <tr key={d.idDistribution}>
                                                                <td>#{d.idDistribution}</td>
                                                                <td><strong>{ressource}</strong></td>
                                                                <td>{qteLabel}</td>
                                                                <td>{assoc}</td>
                                                                <td>{benefs}</td>
                                                                <td>
                                                                    <span style={{
                                                                        background: bg,
                                                                        color,
                                                                        padding: '3px 10px',
                                                                        borderRadius: '20px',
                                                                        fontSize: '0.78rem',
                                                                        fontWeight: 700,
                                                                        whiteSpace: 'nowrap'
                                                                    }}>
                                                                        {statut.replace(/_/g, ' ')}
                                                                    </span>
                                                                </td>
                                                                <td>{date}</td>
                                                            </tr>
                                                        )
                                                    }) : <tr><td colSpan="7" style={{textAlign:'center',color:'#94a3b8',padding:'16px'}}>Aucune distribution.</td></tr>}
                                                </tbody>
                                            </table>
                                        </div>

                                    </div>
                                </div>
                            )}
                        </>
                    )}
                </div>
            </main>
        </div>
    )
}
