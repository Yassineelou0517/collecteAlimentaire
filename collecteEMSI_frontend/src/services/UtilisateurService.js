// FIX #8 (suite): Routes synchronisées avec UtilisateurController.java
import api from '../api'

const utilisateurService = {
    register:      (userData)          => api.post('/utilisateurs/inscrire', userData),
    login:         (email, motDePasse) => api.post('/utilisateurs/connexion', { email, motDePasse }),
    updateProfil:  (id, userData)      => api.put(`/utilisateurs/modifier/${id}`, userData),
    changerStatut: (id, statut)        => api.patch(`/utilisateurs/statut/${id}`, { statut }),
}

export default utilisateurService
