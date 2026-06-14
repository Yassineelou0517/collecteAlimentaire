import { useState, useEffect, useCallback } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
import L from 'leaflet';
import Navbar from '../components/Navbar';
import api from '../api';
import './CarteDons.css';

delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
    iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
    iconUrl:       'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
    shadowUrl:     'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
});

const createMarkerIcon = (color) => new L.DivIcon({
    html: `<div style="width:28px;height:28px;background:${color};border:3px solid white;border-radius:50% 50% 50% 0;transform:rotate(-45deg);box-shadow:0 2px 8px rgba(0,0,0,0.3)"></div>`,
    className: '', iconSize: [28, 28], iconAnchor: [14, 28], popupAnchor: [0, -28],
});

const URGENCE = {
    HIGH:   { color: '#ef4444', label: '🔴 Urgent',  min: 75 },
    MEDIUM: { color: '#f59e0b', label: '🟡 Modéré',  min: 40 },
    LOW:    { color: '#10b981', label: '🟢 Normal',   min: 0  },
};

const getUrgence = (score) => {
    if (!score || score < URGENCE.MEDIUM.min) return URGENCE.LOW;
    if (score < URGENCE.HIGH.min) return URGENCE.MEDIUM;
    return URGENCE.HIGH;
};

function LocateButton({ onLocate }) {
    const map = useMap();
    return (
        <button className="leaflet-locate-btn" title="Ma position"
                onClick={() => navigator.geolocation?.getCurrentPosition(
                    ({ coords }) => { map.flyTo([coords.latitude, coords.longitude], 14, { duration: 1.5 }); onLocate([coords.latitude, coords.longitude]); },
                    () => alert('Position indisponible.')
                )}>
            📍
        </button>
    );
}

async function geocoderAdresse(adresse) {
    try {
        const resp = await fetch(
            `https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(adresse + ', Maroc')}&format=json&limit=1`,
            { headers: { 'Accept-Language': 'fr' } }
        );
        const results = await resp.json();
        if (results.length > 0) return { lat: parseFloat(results[0].lat), lng: parseFloat(results[0].lon) };
    } catch (_) {}
    return null;
}

export default function CarteDons() {
    const [donsGeo, setDonsGeo] = useState([]);
    const [loading, setLoading] = useState(true);
    const [progress, setProgress] = useState(0);
    const [filtre, setFiltre] = useState('TOUS');
    const [userPos, setUserPos] = useState(null);
    const [donSel, setDonSel] = useState(null);
    const CENTER = [34.0209, -6.8416];

    const chargerDons = useCallback(async () => {
        setLoading(true);
        try {
            const res = await api.get('/dons/statut/PUBLIE');
            const data = Array.isArray(res.data) ? res.data : [];
            const result = [];
            for (let i = 0; i < data.length; i++) {
                const don = data[i];
                setProgress(Math.round(((i + 1) / data.length) * 100));
                let coords = null;
                if (don.latitude && don.longitude) {
                    coords = { lat: don.latitude, lng: don.longitude };
                } else if (don.localisation) {
                    coords = await geocoderAdresse(don.localisation);
                    await new Promise(r => setTimeout(r, 1100));
                }
                if (coords) result.push({ ...don, lat: coords.lat, lng: coords.lng });
            }
            setDonsGeo(result);
        } catch (err) {
            console.error('Erreur chargement dons:', err);
        } finally { setLoading(false); setProgress(0); }
    }, []);

    useEffect(() => { chargerDons(); }, [chargerDons]);

    const donsFiltres = donsGeo.filter(don => {
        if (filtre === 'TOUS') return true;
        return getUrgence(don.scoreUrgence).label.includes(filtre);
    });

    return (
        <div className="carte-container">
            <Navbar />
            <main className="carte-content">
                <header className="carte-header">
                    <div>
                        <h1>🗺️ Carte des Dons Disponibles</h1>
                        <p>{donsGeo.length} don{donsGeo.length !== 1 ? 's' : ''} géolocalisé{donsGeo.length !== 1 ? 's' : ''}</p>
                    </div>
                    <div className="carte-filtres">
                        {['TOUS', 'Urgent', 'Modéré', 'Normal'].map(f => (
                            <button key={f} className={`filtre-btn ${filtre === f ? 'active' : ''}`} onClick={() => setFiltre(f)}>
                                {f === 'TOUS' ? '📋 Tous' : f === 'Urgent' ? '🔴 Urgent' : f === 'Modéré' ? '🟡 Modéré' : '🟢 Normal'}
                            </button>
                        ))}
                    </div>
                </header>

                {loading && progress > 0 && (
                    <div className="geocoding-progress">
                        <div className="progress-bar" style={{ width: `${progress}%` }} />
                        <span>Géocodage... {progress}%</span>
                    </div>
                )}

                <div className="carte-layout">
                    <div className="map-wrapper">
                        <MapContainer center={CENTER} zoom={12} style={{ height: '100%', width: '100%', borderRadius: '12px' }}>
                            <TileLayer
                                attribution='© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
                                url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                            />
                            <LocateButton onLocate={setUserPos} />
                            {userPos && (
                                <Marker position={userPos} icon={new L.DivIcon({
                                    html: '<div style="width:16px;height:16px;background:#3b82f6;border:3px solid white;border-radius:50%;box-shadow:0 0 0 3px rgba(59,130,246,0.3)"></div>',
                                    className: '', iconSize: [16, 16], iconAnchor: [8, 8],
                                })}>
                                    <Popup><strong>📍 Votre position</strong></Popup>
                                </Marker>
                            )}
                            {donsFiltres.map(don => {
                                const urg = getUrgence(don.scoreUrgence);
                                return (
                                    <Marker key={don.idDon} position={[don.lat, don.lng]}
                                            icon={createMarkerIcon(urg.color)}
                                            eventHandlers={{ click: () => setDonSel(don) }}>
                                        <Popup>
                                            <div className="popup-content">
                                                <strong>{don.typeAliment}</strong>
                                                <span className="popup-urgence" style={{ color: urg.color }}>{urg.label}</span>
                                                <p>📦 {don.quantiteKg} kg</p>
                                                <p>📍 {don.localisation}</p>
                                                {don.dateExpiration && <p>⏰ Expire : {new Date(don.dateExpiration).toLocaleDateString('fr-FR')}</p>}
                                                {don.photo && <img src={don.photo} alt={don.typeAliment} className="popup-photo" />}
                                            </div>
                                        </Popup>
                                    </Marker>
                                );
                            })}
                        </MapContainer>
                    </div>

                    <div className="dons-sidebar">
                        <h2>Dons à proximité</h2>
                        {loading ? <p className="sidebar-loading">Chargement...</p>
                            : donsFiltres.length === 0 ? <p className="sidebar-empty">Aucun don pour ce filtre.</p>
                                : donsFiltres.map(don => {
                                    const urg = getUrgence(don.scoreUrgence);
                                    return (
                                        <div key={don.idDon} className={`don-card ${donSel?.idDon === don.idDon ? 'selected' : ''}`}
                                             onClick={() => setDonSel(don)}>
                                            <div className="don-card-header">
                                                <span className="don-type">{don.typeAliment}</span>
                                                <span className="urgence-badge" style={{ background: urg.color + '22', color: urg.color }}>{urg.label}</span>
                                            </div>
                                            <p className="don-info">📦 {don.quantiteKg} kg</p>
                                            <p className="don-info">📍 {don.localisation}</p>
                                            {don.dateExpiration && <p className="don-info don-expiry">⏰ {new Date(don.dateExpiration).toLocaleDateString('fr-FR')}</p>}
                                        </div>
                                    );
                                })
                        }
                    </div>
                </div>

                <div className="carte-legende">
                    {Object.values(URGENCE).map(u => (
                        <div key={u.label} className="legende-item">
                            <div className="legende-dot" style={{ background: u.color }} />
                            {u.label}
                        </div>
                    ))}
                    <div className="legende-item">
                        <div className="legende-dot" style={{ background: '#3b82f6', borderRadius: '50%' }} />
                        Votre position
                    </div>
                </div>
            </main>
        </div>
    );
}