import Navbar from '../components/Navbar'
import { useAuth } from '../AuthContext'
import './NotificationPage.css'
import { useState, useEffect, useCallback } from 'react'
import api from '../api'

export default function NotificationPage() {
    const { user } = useAuth()
    const [notifications, setNotifications] = useState([])
    const [loading, setLoading] = useState(true)

    const charger = useCallback(() => {
        if (!user?.idUtilisateur) return
        setLoading(true)
        api.get(`/notifications/destinataire/${user.idUtilisateur}`)
            .then(res => setNotifications(Array.isArray(res.data) ? res.data : []))
            .catch(err => console.error('Erreur de chargement des notifications:', err))
            .finally(() => setLoading(false))
    }, [user?.idUtilisateur])

    useEffect(() => { charger() }, [charger])

    const marquerLue = async (id) => {
        try {
            await api.patch(`/notifications/lire/${id}`)
            setNotifications(prev =>
                prev.map(n => n.idNotification === id ? { ...n, lue: true } : n)
            )
        } catch (err) {
            console.error('Erreur marquage lue:', err)
        }
    }

    const marquerToutesLues = async () => {
        try {
            await api.patch(`/notifications/lireTout/${user.idUtilisateur}`)
            setNotifications(prev => prev.map(n => ({ ...n, lue: true })))
        } catch (err) {
            console.error('Erreur marquage global:', err)
        }
    }

    const nonLuesCount = notifications.filter(n => !n.lue).length

    return (
        <div className="notif-container">
            <Navbar />
            <main className="notif-content">
                <header className="notif-header">
                    <h1 className="notif-title">
                        🔔 Notifications
                        {nonLuesCount > 0 && <span className="notif-badge-count">{nonLuesCount}</span>}
                    </h1>
                    {nonLuesCount > 0 && (
                        <button onClick={marquerToutesLues} className="btn-mark-all">
                            Tout marquer comme lu
                        </button>
                    )}
                </header>

                {loading ? (
                    <div className="loading-spinner">Mise à jour de vos alertes...</div>
                ) : notifications.length === 0 ? (
                    <div className="empty-state"><p>Aucune notification pour le moment.</p></div>
                ) : (
                    <div className="notif-stack">
                        {notifications.map(n => (
                            <div key={n.idNotification}
                                className={`notif-card ${n.lue ? 'notif-read' : 'notif-unread'}`}>
                                <div className="notif-body">
                                    <p className="notif-message">{n.message}</p>
                                    <div className="notif-meta">
                                        {/* FIX #29: Protection null sur typeNotif */}
                                        <span className="notif-type">[{n.typeNotif || 'INFO'}]</span>
                                        <span className="notif-date">📅 {n.dateEnvoi?.slice(0, 10) || '—'}</span>
                                    </div>
                                </div>
                                {!n.lue && (
                                    <button onClick={() => marquerLue(n.idNotification)} className="btn-mark-single">
                                        Marquer comme lu
                                    </button>
                                )}
                            </div>
                        ))}
                    </div>
                )}
            </main>
        </div>
    )
}
