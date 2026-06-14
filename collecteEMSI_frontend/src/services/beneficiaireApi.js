import api from './api';

export const getProfilBeneficiaire = (id) => api.get(`/beneficiaires/${id}`);
export const listerParAssociation = (assocId) => api.get(`/beneficiaires/association/${assocId}`);
export const listerPrioritaires = (assocId) => api.get(`/beneficiaires/association/${assocId}/prioritaires`);
export const rechercherSituation = (motCle) => api.get(`/beneficiaires/recherche?motCle=${motCle}`);
export const updateBesoins = (id, besoins) => api.patch(`/beneficiaires/${id}/besoins`, besoins);