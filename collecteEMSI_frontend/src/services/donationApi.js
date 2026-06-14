import api from './api';
export const getDonsDisponibles = () => api.get('/donations/disponibles');
export const publierNouveauDon = (id, don) => api.post(`/donations/publier/${id}`, don);