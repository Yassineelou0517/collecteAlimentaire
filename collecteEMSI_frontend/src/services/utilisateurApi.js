// FIX #8: Routes corrigées pour correspondre au backend Spring Boot
// Ancien : /inscription → Correct : /inscrire
// Ancien : /login       → Correct : /connexion
// Ancien : /{id}/valider → routes non existantes dans ce contrôleur
import api from '../api'

export const sinscrire = (userData) => api.post('/utilisateurs/inscrire', userData)
export const login = (email, motDePasse) => api.post('/utilisateurs/connexion', { email, motDePasse })
export const getTousLesUtilisateurs = () => api.get('/utilisateurs')
export const modifierProfil = (id, data) => api.put(`/utilisateurs/modifier/${id}`, data)
export const changerStatut = (id, statut) => api.patch(`/utilisateurs/statut/${id}`, { statut })
