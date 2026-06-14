import Navbar from '../components/Navbar';
import { useAuth } from '../AuthContext';
import './PublierDon.css';
import { useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';

export default function PublierDon() {
    const { user } = useAuth();
    const navigate = useNavigate();

    const [form, setForm] = useState({
        typeAliment: '',
        description: '',
        quantiteKg: '',
        dateExpiration: '',
        localisation: '',
        photo: ''
    });

    // Pour l'upload de fichier local
    const [photoFile, setPhotoFile] = useState(null);
    const [photoPreview, setPhotoPreview] = useState('');
    const fileInputRef = useRef(null);

    const [erreur, setErreur] = useState('');
    const [loading, setLoading] = useState(false);

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

    // Gestion du fichier photo local
    const handlePhotoFile = (e) => {
        const file = e.target.files[0];
        if (!file) return;

        // Validation : image seulement, max 5MB
        if (!file.type.startsWith('image/')) {
            setErreur('Seules les images sont acceptées (jpg, png, gif...)');
            return;
        }
        if (file.size > 5 * 1024 * 1024) {
            setErreur('La photo ne doit pas dépasser 5MB.');
            return;
        }

        setErreur('');
        setPhotoFile(file);

        // Prévisualisation locale
        const reader = new FileReader();
        reader.onloadend = () => setPhotoPreview(reader.result);
        reader.readAsDataURL(file);

        // Effacer l'URL manuelle si un fichier est choisi
        setForm(prev => ({ ...prev, photo: '' }));
    };

    const handlePhotoUrl = (e) => {
        setForm({ ...form, photo: e.target.value });
        // Effacer le fichier si une URL est saisie
        setPhotoFile(null);
        setPhotoPreview('');
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setLoading(true);
        setErreur('');

        try {
            let photoUrl = form.photo;

            // Si un fichier local est sélectionné, on l'envoie en base64 au backend
            if (photoFile) {
                photoUrl = await new Promise((resolve, reject) => {
                    const reader = new FileReader();
                    reader.onloadend = () => resolve(reader.result); // data:image/...;base64,...
                    reader.onerror = reject;
                    reader.readAsDataURL(photoFile);
                });
            }

            const payload = { ...form, photo: photoUrl };
            await api.post(`/dons/publier/${user.idUtilisateur}`, payload);

            // Notifier TOUS les utilisateurs du nouveau don (best-effort)
            try {
                await api.post('/notifications/envoyerATous', null, {
                    params: {
                        message: `🎁 Nouveau don : "${form.typeAliment}" (${form.quantiteKg} unités) disponible à ${form.localisation}.`,
                        typeNotif: 'NOUVEAU_DON'
                    }
                })
            } catch (_) { /* best-effort, ne bloque pas la publication */ }

            // Rediriger vers Mes Dons après succès
            navigate('/mes-dons', {
                state: { successMessage: `✅ Votre don "${form.typeAliment}" a été publié avec succès !` }
            });

        } catch (err) {
            setErreur(err.response?.data?.erreur || 'Une erreur est survenue lors de la publication.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="publish-container">
            <Navbar />
            <main className="publish-content">
                <header className="publish-header">
                    <h1 className="publish-title">📤 Publier une Ressource</h1>
                    <p className="publish-subtitle">Soutenez la communauté en partageant vos surplus (alimentaire, hygiène, textile, etc.).</p>
                </header>

                {erreur && <div className="alert-error">⚠️ {erreur}</div>}

                <div className="publish-card">
                    <form onSubmit={handleSubmit} className="publish-form">
                        <div className="form-row">
                            <div className="form-group">
                                <label>Désignation de la ressource</label>
                                <input
                                    name="typeAliment"
                                    value={form.typeAliment}
                                    onChange={handleChange}
                                    required
                                    className="publish-input"
                                    placeholder="Ex: Vêtements hiver, Riz, Kits hygiène..."
                                />
                            </div>
                            <div className="form-group">
                                <label>Quantité / Unités</label>
                                <input
                                    type="number"
                                    name="quantiteKg"
                                    value={form.quantiteKg}
                                    onChange={handleChange}
                                    required
                                    className="publish-input"
                                    placeholder="Ex: 10"
                                    min="0"
                                    step="any"
                                />
                            </div>
                        </div>

                        <div className="form-group">
                            <label>Détails et état du don</label>
                            <textarea
                                name="description"
                                value={form.description}
                                onChange={handleChange}
                                className="publish-textarea"
                                rows={3}
                                placeholder="Précisez l'état (neuf/occasion), le type de conditionnement ou toute information utile..."
                            />
                        </div>

                        <div className="form-row">
                            <div className="form-group">
                                <label>Date limite d'utilisation (si applicable)</label>
                                <input
                                    type="date"
                                    name="dateExpiration"
                                    value={form.dateExpiration}
                                    onChange={handleChange}
                                    className="publish-input"
                                />
                            </div>
                            <div className="form-group">
                                <label>Point de collecte (Ville, Quartier)</label>
                                <input
                                    name="localisation"
                                    value={form.localisation}
                                    onChange={handleChange}
                                    required
                                    className="publish-input"
                                    placeholder="Ex: Hassan, Rabat"
                                />
                            </div>
                        </div>

                        {/* ── SECTION PHOTO ── */}
                        <div className="form-group">
                            <label>Photo du don (Optionnel)</label>

                            {/* Upload fichier local */}
                            <div className="photo-upload-zone" onClick={() => fileInputRef.current.click()}>
                                {photoPreview ? (
                                    <img src={photoPreview} alt="Aperçu" className="photo-preview-img" />
                                ) : (
                                    <div className="photo-upload-placeholder">
                                        <span className="photo-upload-icon">📷</span>
                                        <p>Cliquez pour uploader une photo depuis votre appareil</p>
                                        <small>JPG, PNG, GIF — max 5MB</small>
                                    </div>
                                )}
                            </div>
                            <input
                                ref={fileInputRef}
                                type="file"
                                accept="image/*"
                                onChange={handlePhotoFile}
                                style={{ display: 'none' }}
                            />

                            {photoFile && (
                                <div className="photo-file-info">
                                    ✅ Fichier sélectionné : <strong>{photoFile.name}</strong>
                                    <button type="button" className="btn-clear-photo"
                                        onClick={() => { setPhotoFile(null); setPhotoPreview(''); }}>
                                        ✕ Retirer
                                    </button>
                                </div>
                            )}

                            {/* OU saisir une URL */}
                            <div className="photo-separator"><span>ou</span></div>
                            <input
                                name="photo"
                                value={form.photo}
                                onChange={handlePhotoUrl}
                                className="publish-input"
                                placeholder="https://lien-image.com/aperçu.jpg"
                                disabled={!!photoFile}
                            />
                        </div>

                        <button type="submit" disabled={loading} className="btn-publish">
                            {loading ? 'Publication en cours...' : 'Confirmer la publication'}
                        </button>
                    </form>
                </div>
            </main>
        </div>
    );
}
