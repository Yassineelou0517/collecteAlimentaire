import './Sidebar.css'
import React from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../AuthContext'

const Sidebar = () => {
    // FIX #2 (suite): logoutUser est maintenant bien exporté par AuthContext
    const { user, logoutUser } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()

    if (!user) return null

    const handleLogout = () => {
        logoutUser()
        navigate('/login')
    }

    const getLinkClass = (path) =>
        location.pathname === path ? 'sidebar-link active' : 'sidebar-link inactive'

    // FIX #9: Sidebar utilisait user.role ('ADMIN', 'DONATEUR'...) mais le backend
    // retourne user.typeUtilisateur ('ADMINISTRATEUR', 'DONATEUR'...).
    // On unifie sur typeUtilisateur partout.
    const type = user.typeUtilisateur

    return (
        <aside className="sidebar-main">
            <div className="sidebar-header">
                <h2 className="sidebar-logo">NT3AWNOU</h2>
                <p className="sidebar-tagline">Plateforme Solidaire</p>
            </div>

            <nav className="sidebar-nav">
                <p className="sidebar-category-title">Général</p>
                {/* FIX #10: /dons n'existe pas dans App.jsx → remplacé par /consulter-dons */}
                <Link to="/consulter-dons" className={getLinkClass('/consulter-dons')}>
                    <span>📋</span> Liste des Dons
                </Link>

                {/* ADMIN */}
                {type === 'ADMINISTRATEUR' && (
                    <>
                        <p className="sidebar-category-title">Administration</p>
                        <Link to="/admin" className={getLinkClass('/admin')}>
                            <span>🛡️</span> Utilisateurs
                        </Link>
                        <Link to="/rapports" className={getLinkClass('/rapports')}>
                            <span>📊</span> Rapports
                        </Link>
                        {/* FIX #10: /admin/zones n'existe pas → supprimé */}
                    </>
                )}

                {/* DONATEUR */}
                {type === 'DONATEUR' && (
                    <>
                        <p className="sidebar-category-title">Donations</p>
                        {/* FIX #10: /donateur/ajouter → /publier-don */}
                        <Link to="/publier-don" className={getLinkClass('/publier-don')}>
                            <span>➕</span> Publier un Don
                        </Link>
                        <Link to="/mes-dons" className={getLinkClass('/mes-dons')}>
                            <span>📦</span> Mes Dons
                        </Link>
                    </>
                )}

                {/* LIVREUR */}
                {type === 'LIVREUR' && (
                    <>
                        <p className="sidebar-category-title">Logistique</p>
                        {/* FIX #10: /livreur/missions → /missions */}
                        <Link to="/missions" className={getLinkClass('/missions')}>
                            <span>🚚</span> Mes Missions
                        </Link>
                        <Link to="/collectes" className={getLinkClass('/collectes')}>
                            <span>📋</span> Collectes
                        </Link>
                    </>
                )}

                {/* ASSOCIATION */}
                {type === 'ASSOCIATION' && (
                    <>
                        <p className="sidebar-category-title">Social</p>
                        {/* FIX #10: /association/beneficiaires → /association */}
                        <Link to="/association" className={getLinkClass('/association')}>
                            <span>👥</span> Bénéficiaires
                        </Link>
                        <Link to="/stock" className={getLinkClass('/stock')}>
                            <span>🏭</span> Inventaire
                        </Link>
                        <Link to="/distributions" className={getLinkClass('/distributions')}>
                            <span>🤝</span> Distributions
                        </Link>
                    </>
                )}

                {/* BENEFICIAIRE */}
                {type === 'BENEFICIAIRE' && (
                    <>
                        <p className="sidebar-category-title">Mes Aides</p>
                        <Link to="/beneficiaire" className={getLinkClass('/beneficiaire')}>
                            <span>🎁</span> Mes Aides
                        </Link>
                        <Link to="/besoins" className={getLinkClass('/besoins')}>
                            <span>📝</span> Mes Besoins
                        </Link>
                    </>
                )}
            </nav>

            <div className="sidebar-footer">
                <div className="user-profile-small">
                    <div className="avatar-circle">
                        {user.nom?.charAt(0) || 'U'}
                    </div>
                    <div className="user-info-text">
                        <p className="user-info-name">{user.nom} {user.prenom}</p>
                        <p className="user-info-email">{user.email}</p>
                    </div>
                </div>
                <button onClick={handleLogout} className="btn-logout-sidebar">
                    <span>🚪</span> Déconnexion
                </button>
            </div>
        </aside>
    )
}

export default Sidebar
