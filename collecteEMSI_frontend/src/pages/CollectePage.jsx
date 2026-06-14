import './CollectePage.css';
import Navbar from '../components/Navbar';
import { useAuth } from '../AuthContext';
import { useState, useEffect, useCallback, useRef } from 'react';
import api from '../api';

const POLLING_INTERVAL = 15_000;

const STATUT_LABELS = {
    PLANIFIEE: { label: 'Planifiée', emoji: '📅', color: '#6366f1' },
    ASSIGNEE:  { label: 'Assignée',  emoji: '👤', color: '#f59e0b' },
    EN_COURS:  { label: 'En cours',  emoji: '🚚', color: '#3b82f6' },
    TERMINEE:  { label: 'Terminée',  emoji: '✅', color: '#10b981' },
    ANNULEE:   { label: 'Annulée',   emoji: '❌', color: '#ef4444' },
};

export default function CollectePage() {
    const { user } = useAuth();
    const [mesMissions, setMesMissions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [lastRefresh, setLastRefresh] = useState(null);
    const [countdown, setCountdown] = useState(POLLING_INTERVAL / 1000);
    const [geoStatus, setGeoStatus] = useState('');
    const pollingTimer = useRef(null);
    const countdownTimer = useRef(null);

    const chargerMissions = useCallback(async () => {
        if (!user?.idUtilisateur) return;
        try {
            const res = await api.get(`/collectes/livreur/${user.idUtilisateur}`);
            setMesMissions(Array.isArray(res.data) ? res.data : []);
            setLastRefresh(new Date());
            setCountdown(POLLING_INTERVAL / 1000);
        } catch (err) {
            console.error('Erreur chargement missions:', err);
        } finally {
            setLoading(false);
        }
    }, [user?.idUtilisateur]);

    useEffect(() => {
        chargerMissions();
        pollingTimer.current = setInterval(chargerMissions, POLLING_INTERVAL);
        countdownTimer.current = setInterval(() => {
            setCountdown(prev => (prev <= 1 ? POLLING_INTERVAL / 1000 : prev - 1));
        }, 1000);
        return () => {
            clearInterval(pollingTimer.current);
            clearInterval(countdownTimer.current);
        };
    }, [chargerMissions]);

    const handleAction = async (action, id) => {
        try {
            await api.patch(`/collectes/${action}/${id}`);
            await chargerMissions();
        } catch (err) {
            alert(err.response?.data?.erreur || "Erreur lors de l'action");
        }
    };

    const partagerPosition = useCallback(async () => {
        if (!navigator.geolocation) { setGeoStatus('❌ Géolocalisation non disponible'); return; }
        setGeoStatus('📍 Détection...');
        navigator.geolocation.getCurrentPosition(
            async (pos) => {
                const { latitude, longitude } = pos.coords;
                try {
                    const resp = await fetch(
                        `https://nominatim.openstreetmap.org/reverse?lat=${latitude}&lon=${longitude}&format=json`,
                        { headers: { 'Accept-Language': 'fr' } }
                    );
                    const data = await resp.json();
                    const addr = data.address || {};
                    const adresse = [addr.suburb || addr.neighbourhood, addr.city || addr.town]
                        .filter(Boolean).join(', ') || data.display_name?.split(',')[0];
                    await api.patch(`/livreurs/position/${user.idUtilisateur}`, null, { params: { position: adresse } });
                    setGeoStatus(`✅ Position partagée : ${adresse}`);
                } catch (_) {
                    await api.patch(`/livreurs/position/${user.idUtilisateur}`, null,
                        { params: { position: `${latitude.toFixed(4)}, ${longitude.toFixed(4)}` } });
                    setGeoStatus('✅ Position GPS partagée');
                }
            },
            () => setGeoStatus('⚠️ Accès à la position refusé'),
            { enableHighAccuracy: true, timeout: 6000 }
        );
    }, [user?.idUtilisateur]);

    const formatTime = (date) => date
        ? date.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit', second: '2-digit' })
        : '--:--';

    const getStatutInfo = (statut) => STATUT_LABELS[statut] || { label: statut, emoji: '❓', color: '#6b7280' };

    const ETAPES = ['PLANIFIEE', 'ASSIGNEE', 'EN_COURS', 'TERMINEE'];
    const missionEnCours = mesMissions.filter(c => c.statut === 'EN_COURS').length;
    const missionTerminee = mesMissions.filter(c => c.statut === 'TERMINEE').length;

    return (
        <div className="collecte-container">
            <Navbar />
            <main className="collecte-content">
                <header className="collecte-header">
                    <div>
                        <h1>📋 Suivi de mes Collectes</h1>
                        <p>Mettez à jour vos livraisons en temps réel.</p>
                    </div>
                    <div className="refresh-indicator">
                        <div className="refresh-dot" />
                        <span>Mise à jour dans <strong>{countdown}s</strong></span>
                        {lastRefresh && <span className="last-refresh">Sync : {formatTime(lastRefresh)}</span>}
                        <button className="btn-refresh-manual" onClick={chargerMissions} title="Rafraîchir">🔄</button>
                    </div>
                </header>

                <div className="missions-stats">
                    <div className="stat-pill"><span>{mesMissions.length}</span> mission{mesMissions.length !== 1 ? 's' : ''}</div>
                    {missionEnCours > 0 && <div className="stat-pill active">🚚 <span>{missionEnCours}</span> en cours</div>}
                    {missionTerminee > 0 && <div className="stat-pill done">✅ <span>{missionTerminee}</span> terminée{missionTerminee !== 1 ? 's' : ''}</div>}
                </div>

                <div className="geo-bar">
                    <button className="btn-geo-share" onClick={partagerPosition}>📡 Partager ma position GPS</button>
                    {geoStatus && <span className="geo-status-text">{geoStatus}</span>}
                </div>

                {loading ? (
                    <div className="loading-state">
                        <div className="spinner" />
                        <p>Chargement de vos missions...</p>
                    </div>
                ) : (
                    <div className="collecte-stack">
                        {mesMissions.length === 0 ? (
                            <div className="empty-state">
                                <p>🎉 Aucune mission pour le moment.</p>
                                <small>Consultez les missions disponibles pour en accepter une.</small>
                            </div>
                        ) : mesMissions.map(c => {
                            const statutInfo = getStatutInfo(c.statut);
                            return (
                                <div key={c.idCollecte} className={`collecte-card statut-${c.statut}`}>
                                    <div className="card-top">
                                        <h3>Mission #{c.idCollecte}</h3>
                                        <span className="badge-statut" style={{
                                            background: statutInfo.color + '22',
                                            color: statutInfo.color,
                                            border: `1px solid ${statutInfo.color}44`
                                        }}>
                                            {statutInfo.emoji} {statutInfo.label}
                                        </span>
                                    </div>
                                    <div className="card-details">
                                        <p><strong>🎁 Don :</strong> {c.don?.typeAliment || 'Non précisé'} {c.don?.quantiteKg && `(${c.don.quantiteKg} kg)`}</p>
                                        <p><strong>📍 Récupérer à :</strong> {c.don?.localisation || 'Localisation inconnue'}</p>
                                        {c.datePrevue && <p><strong>📅 Date prévue :</strong> {new Date(c.datePrevue).toLocaleString('fr-FR')}</p>}
                                        {c.dateReelle && c.statut === 'TERMINEE' && <p><strong>🏁 Terminée le :</strong> {new Date(c.dateReelle).toLocaleString('fr-FR')}</p>}
                                    </div>
                                    <div className="progress-track">
                                        {ETAPES.map((s, i) => (
                                            <div key={s} className={`progress-step ${ETAPES.indexOf(c.statut) >= i ? 'active' : ''}`}>
                                                <div className="step-dot" />
                                                <span>{getStatutInfo(s).emoji}</span>
                                            </div>
                                        ))}
                                    </div>
                                    <div className="actions">
                                        {c.statut === 'ASSIGNEE' && (
                                            <button className="btn-start" onClick={() => handleAction('demarrer', c.idCollecte)}>
                                                🚀 Démarrer la collecte
                                            </button>
                                        )}
                                        {c.statut === 'EN_COURS' && (
                                            <button className="btn-finish" onClick={() => handleAction('terminer', c.idCollecte)}>
                                                🏁 Marquer comme terminée
                                            </button>
                                        )}
                                    </div>
                                </div>
                            );
                        })}
                    </div>
                )}
            </main>
        </div>
    );
}