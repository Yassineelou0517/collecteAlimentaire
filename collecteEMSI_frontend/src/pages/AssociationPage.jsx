import Navbar from '../components/Navbar';
import { useAuth } from '../AuthContext';
import './AssociationPage.css';
import { useState, useEffect, useCallback } from 'react';
import api from '../api';

export default function AssociationPage() {
    const { user } = useAuth();
    const [beneficiaires, setBeneficiaires] = useState([]);
    const [dons, setDons] = useState([]);
    const [collectesPlanifiees, setCollectesPlanifiees] = useState([]);
    const [loading, setLoading] = useState(true);

    // IA scoring par collecte
    const [scoringIA, setScoringIA] = useState({});

    // Formulaire de planification par don : { [idDon]: { ouvert, datePrevue, loading } }
    const [planifForm, setPlanifForm] = useState({});

    // ─────────────────────────────────────────────
    //  CHARGEMENT
    // ─────────────────────────────────────────────

    const chargerDonnees = useCallback(() => {
        if (!user?.idUtilisateur) return;
        setLoading(true);
        const ts = `?t=${new Date().getTime()}`;

        Promise.all([
            api.get(`/beneficiaires/association/${user.idUtilisateur}${ts}`),
            api.get(`/dons/disponibles${ts}`),
            api.get(`/collectes/statut/PLANIFIEE${ts}`)
        ]).then(([b, d, c]) => {
            setBeneficiaires(Array.isArray(b.data) ? b.data : []);
            setDons(Array.isArray(d.data) ? d.data : []);
            const planifiees = Array.isArray(c.data) ? c.data.filter(col => !col.livreur) : [];
            setCollectesPlanifiees(planifiees);
        }).catch(err => {
            console.error('Erreur de chargement Association:', err);
            setBeneficiaires([]);
            setDons([]);
            setCollectesPlanifiees([]);
        }).finally(() => setLoading(false));
    }, [user?.idUtilisateur]);

    useEffect(() => { chargerDonnees(); }, [chargerDonnees]);

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER UN DON DIRECTEMENT (sans collecte)
    // ─────────────────────────────────────────────

    const validerDon = async (idDon) => {
        try {
            const response = await api.post(`/dons/${idDon}/recevoir/${user.idUtilisateur}`);
            alert(response.data.message || 'Ressource récupérée et ajoutée à votre inventaire !');
            chargerDonnees();
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la validation');
        }
    };

    // ─────────────────────────────────────────────
    //  PLANIFIER UNE COLLECTE POUR UN DON
    // ─────────────────────────────────────────────

    const togglePlanifForm = (idDon) => {
        setPlanifForm(prev => ({
            ...prev,
            [idDon]: {
                ...prev[idDon],
                ouvert: !prev[idDon]?.ouvert,
                datePrevue: prev[idDon]?.datePrevue || ''
            }
        }));
    };

    const planifierCollecte = async (idDon) => {
        const datePrevue = planifForm[idDon]?.datePrevue;
        if (!datePrevue) return alert('Veuillez choisir une date et heure.');

        setPlanifForm(prev => ({ ...prev, [idDon]: { ...prev[idDon], loading: true } }));

        try {
            await api.post(`/collectes/planifier/${idDon}`, {
                datePrevue: new Date(datePrevue).toISOString()
            });
            alert(
                `✅ Collecte planifiée pour le ${new Date(datePrevue).toLocaleString('fr-FR')} !\n` +
                `Un livreur peut maintenant l'accepter depuis la page Missions.`
            );
            setPlanifForm(prev => ({ ...prev, [idDon]: { ouvert: false } }));
            chargerDonnees();
        } catch (err) {
            alert(err.response?.data?.erreur || 'Erreur lors de la planification');
        } finally {
            setPlanifForm(prev => ({ ...prev, [idDon]: { ...prev[idDon], loading: false } }));
        }
    };

    // ─────────────────────────────────────────────
    //  ATTRIBUTION IA DU LIVREUR
    // ─────────────────────────────────────────────

    const attribuerLivreurIA = async (idCollecte, idDon) => {
        setScoringIA(prev => ({ ...prev, [idCollecte]: { loading: true } }));
        try {
            let classement = [];
            if (idDon) {
                try {
                    const scoringRes = await api.get(`/collectes/scoring/${idDon}`);
                    classement = scoringRes.data?.slice(0, 3) || [];
                } catch (_) {}
            }
            const res = await api.patch(`/collectes/affecter-ia/${idCollecte}`);
            setScoringIA(prev => ({
                ...prev,
                [idCollecte]: {
                    loading: false,
                    result: { message: res.data.message, classement }
                }
            }));
            chargerDonnees();
        } catch (err) {
            setScoringIA(prev => ({
                ...prev,
                [idCollecte]: {
                    loading: false,
                    error: err.response?.data?.erreur || "Erreur lors de l'attribution IA"
                }
            }));
        }
    };

    // ─────────────────────────────────────────────
    //  RENDER
    // ─────────────────────────────────────────────

    return (
        <div className="assoc-container">
            <Navbar />
            <main className="assoc-content">
                <header className="assoc-header">
                    <h1 className="assoc-title">📊 Tableau de Bord : {user?.nom || 'Association'}</h1>
                    <p className="assoc-subtitle">Suivi des bénéficiaires et gestion des ressources solidaires</p>
                </header>

                {loading ? (
                    <div className="loading-container">
                        <div className="spinner" />
                        <p>Chargement des données...</p>
                    </div>
                ) : (
                    <div className="assoc-grid">

                        {/* ══════════════════════════════
                            SECTION BÉNÉFICIAIRES
                        ══════════════════════════════ */}
                        <section className="assoc-card">
                            <div className="card-header-flex">
                                <h2 className="assoc-card-title">👥 Bénéficiaires Rattachés</h2>
                                <span className="count-badge">{beneficiaires.length}</span>
                            </div>
                            <div className="assoc-list">
                                {beneficiaires.length === 0 ? (
                                    <div className="empty-state-simple">
                                        <p>Aucun bénéficiaire rattaché pour le moment.</p>
                                    </div>
                                ) : beneficiaires.map(b => (
                                    <div key={b.idUtilisateur} className="assoc-item">
                                        <div className="assoc-item-info">
                                            <p className="item-name">{b.nom} {b.prenom}</p>
                                            <p className="item-sub">👨‍👩‍👧 Foyer : {b.nombrePersonnes} pers.</p>
                                        </div>
                                        <span className="priority-tag">Urgence : {b.scorePriorite}</span>
                                    </div>
                                ))}
                            </div>
                        </section>

                        {/* ══════════════════════════════
                            SECTION RESSOURCES DISPONIBLES
                        ══════════════════════════════ */}
                        <section className="assoc-card">
                            <div className="card-header-flex">
                                <h2 className="assoc-card-title">🎁 Ressources Disponibles</h2>
                                <span className="count-badge">{dons.length}</span>
                            </div>
                            <div className="assoc-list">
                                {dons.length === 0 ? (
                                    <div className="empty-state-simple">
                                        <p>Aucun don disponible pour le moment.</p>
                                    </div>
                                ) : dons.map(d => (
                                    <div key={d.idDon} className="assoc-item assoc-item-col">

                                        {/* Ligne info + boutons */}
                                        <div className="assoc-item-row">
                                            <div className="assoc-item-info">
                                                <p className="item-name">
                                                    {d.typeAliment}
                                                    {d.scoreUrgence >= 75 && (
                                                        <span className="urgence-tag">🔴 Urgent</span>
                                                    )}
                                                </p>
                                                <p className="item-sub">
                                                    📦 {d.quantiteKg} kg &nbsp;—&nbsp; 📍 {d.localisation}
                                                </p>
                                                {d.dateExpiration && (() => {
                                                    const date = new Date(d.dateExpiration);
                                                    const estParDefaut = date.getFullYear() >= 2099;
                                                    return !estParDefaut ? (
                                                        <p className="item-sub item-expiry">
                                                            ⏰ Expire le : {date.toLocaleDateString('fr-FR')}
                                                        </p>
                                                    ) : null;
                                                })()}
                                            </div>

                                            <div className="don-actions">
                                                {/* Récupérer directement (sans livreur) */}
                                                <button
                                                    className="btn-validate"
                                                    onClick={() => validerDon(d.idDon)}
                                                >
                                                    ✅ Récupérer
                                                </button>
                                                {/* Planifier une collecte via livreur */}
                                                <button
                                                    className="btn-planifier"
                                                    onClick={() => togglePlanifForm(d.idDon)}
                                                >
                                                    🚚 Planifier collecte
                                                </button>
                                            </div>
                                        </div>

                                        {/* Formulaire de planification (toggle) */}
                                        {planifForm[d.idDon]?.ouvert && (
                                            <div className="planif-form">
                                                <p className="planif-title">
                                                    📅 Planifier la collecte — <em>{d.typeAliment}</em>
                                                </p>
                                                <div className="planif-row">
                                                    <div className="planif-field">
                                                        <label>Date et heure prévues</label>
                                                        <input
                                                            type="datetime-local"
                                                            className="planif-input"
                                                            value={planifForm[d.idDon]?.datePrevue || ''}
                                                            min={new Date().toISOString().slice(0, 16)}
                                                            onChange={e => setPlanifForm(prev => ({
                                                                ...prev,
                                                                [d.idDon]: { ...prev[d.idDon], datePrevue: e.target.value }
                                                            }))}
                                                        />
                                                    </div>
                                                </div>
                                                <p className="planif-hint">
                                                    💡 Une fois planifiée, la collecte apparaîtra dans la liste des missions disponibles pour les livreurs.
                                                </p>
                                                <div className="planif-actions">
                                                    <button
                                                        className="btn-planifier-confirm"
                                                        disabled={planifForm[d.idDon]?.loading}
                                                        onClick={() => planifierCollecte(d.idDon)}
                                                    >
                                                        {planifForm[d.idDon]?.loading
                                                            ? '⏳ Planification...'
                                                            : '✅ Confirmer la planification'}
                                                    </button>
                                                    <button
                                                        className="btn-planifier-cancel"
                                                        onClick={() => setPlanifForm(prev => ({
                                                            ...prev,
                                                            [d.idDon]: { ouvert: false }
                                                        }))}
                                                    >
                                                        Annuler
                                                    </button>
                                                </div>
                                            </div>
                                        )}

                                    </div>
                                ))}
                            </div>
                        </section>

                        {/* ══════════════════════════════
                            SECTION COLLECTES PLANIFIÉES + IA
                        ══════════════════════════════ */}
                        {collectesPlanifiees.length > 0 && (
                            <section className="assoc-card assoc-card-full">
                                <div className="card-header-flex">
                                    <h2 className="assoc-card-title">🚚 Collectes en attente de livreur</h2>
                                    <span className="count-badge">{collectesPlanifiees.length}</span>
                                </div>
                                <div className="assoc-list">
                                    {collectesPlanifiees.map(c => (
                                        <div key={c.idCollecte} className="assoc-item assoc-item-col">
                                            <div className="assoc-item-row">
                                                <div className="assoc-item-info">
                                                    <p className="item-name">
                                                        Collecte #{c.idCollecte}
                                                        {c.don?.scoreUrgence >= 75 && (
                                                            <span className="urgence-tag">🔴 Urgent</span>
                                                        )}
                                                    </p>
                                                    <p className="item-sub">
                                                        🎁 {c.don?.typeAliment || 'Don'} &nbsp;—&nbsp;
                                                        📦 {c.don?.quantiteKg} kg &nbsp;—&nbsp;
                                                        📍 {c.don?.localisation || 'Localisation inconnue'}
                                                    </p>
                                                    {c.datePrevue && (
                                                        <p className="item-sub">
                                                            📅 Prévue le : {new Date(c.datePrevue).toLocaleString('fr-FR')}
                                                        </p>
                                                    )}
                                                </div>
                                                <div className="ia-actions">
                                                    <button
                                                        className="btn-ia"
                                                        onClick={() => attribuerLivreurIA(c.idCollecte, c.don?.idDon)}
                                                        disabled={scoringIA[c.idCollecte]?.loading}
                                                    >
                                                        {scoringIA[c.idCollecte]?.loading
                                                            ? '⏳ Analyse...'
                                                            : '🤖 Attribuer par IA'}
                                                    </button>
                                                </div>
                                            </div>

                                            {/* Résultat scoring IA */}
                                            {scoringIA[c.idCollecte]?.result && (
                                                <div className="ia-result">
                                                    <p className="ia-result-msg">
                                                        ✅ {scoringIA[c.idCollecte].result.message}
                                                    </p>
                                                    {scoringIA[c.idCollecte].result.classement?.length > 0 && (
                                                        <div className="ia-classement">
                                                            <p className="ia-classement-title">Classement analysé :</p>
                                                            {scoringIA[c.idCollecte].result.classement.map((l, i) => (
                                                                <div key={l.idLivreur} className="ia-livreur-row">
                                                                    <span className="ia-rank">#{i + 1}</span>
                                                                    <span className="ia-nom">{l.nom}</span>
                                                                    <span className="ia-vehicule">{l.vehicule || '—'}</span>
                                                                    <span className="ia-score">{l.score}/100</span>
                                                                </div>
                                                            ))}
                                                        </div>
                                                    )}
                                                </div>
                                            )}

                                            {scoringIA[c.idCollecte]?.error && (
                                                <p className="ia-error">⚠️ {scoringIA[c.idCollecte].error}</p>
                                            )}
                                        </div>
                                    ))}
                                </div>
                            </section>
                        )}

                    </div>
                )}
            </main>
        </div>
    );
}