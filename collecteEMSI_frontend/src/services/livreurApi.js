import api from './api';

export const inscrireLivreur = (livreur) => api.post('/livreurs/inscription', livreur);
export const updateDisponibilite = (id, dispo) => api.put(`/livreurs/${id}/dispo?disponible=${dispo}`);
export const getMissionsLivreur = (id) => api.get(`/livreurs/${id}/missions`);
export const getLivreursParZone = (zone) => api.get(`/livreurs/zone/${zone}`);
export const getStatsLivreursActifs = () => api.get('/livreurs/stats/actifs');