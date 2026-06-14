import api from './api';

export const getCollectesEnCours = () => api.get('/collectes/en-cours');
export const getCollectesRetard = () => api.get('/collectes/retards');
export const verifierCodeCollecte = (code) => api.get(`/collectes/verifier/${code}`);
export const getStatsCollecte = (statut) => api.get(`/collectes/stats/compte?statut=${statut}`);