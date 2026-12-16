import React, { useState, useEffect } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import api from '../../api/client';
import { Droplet, Bell, LogOut, User as UserIcon, CheckCircle2 } from 'lucide-react';

export const Navbar = () => {
  const { user, role, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();

  const [unreadCount, setUnreadCount] = useState(0);
  const [showNotifications, setShowNotifications] = useState(false);
  const [notifications, setNotifications] = useState([]);

  useEffect(() => {
    if (!isAuthenticated) return;

    const fetchUnread = async () => {
      try {
        const { data } = await api.get('/notifications/unread-count');
        if (data.success) {
          setUnreadCount(data.data.unreadCount);
        }
      } catch (err) {
        // Quiet fail on polling
      }
    };

    fetchUnread();
    const interval = setInterval(fetchUnread, 30000);
    return () => clearInterval(interval);
  }, [isAuthenticated]);

  const loadRecentNotifications = async () => {
    try {
      const { data } = await api.get('/notifications?page=0&size=5&unreadOnly=true');
      if (data.data?.content) {
        setNotifications(data.data.content);
      }
    } catch (e) {
      setNotifications([]);
    }
  };

  const toggleNotifications = () => {
    if (!showNotifications) {
      loadRecentNotifications();
    }
    setShowNotifications(!showNotifications);
  };

  const markNotificationRead = async (id) => {
    try {
      await api.patch(`/notifications/${id}/read`);
      setNotifications((prev) => prev.filter((n) => n.id !== id));
      setUnreadCount((prev) => Math.max(0, prev - 1));
    } catch (e) {
      // Ignore
    }
  };

  const markAllRead = async () => {
    try {
      await api.patch('/notifications/read-all');
      setNotifications([]);
      setUnreadCount(0);
    } catch (e) {
      // Ignore
    }
  };

  const isActive = (path) => location.pathname === path;

  return (
    <header style={{ background: '#ffffff', borderBottom: '1px solid var(--border-color)', position: 'sticky', top: 0, zIndex: 100 }}>
      <div className="container" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '0.875rem 1rem' }}>
        
        {/* Brand */}
        <Link to="/" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', textDecoration: 'none' }}>
          <div style={{ background: 'var(--primary-600)', color: '#ffffff', borderRadius: '8px', padding: '0.4rem', display: 'flex' }}>
            <Droplet size={24} fill="#ffffff" />
          </div>
          <span style={{ fontSize: '1.35rem', fontWeight: 800, color: 'var(--primary-700)', letterSpacing: '-0.02em' }}>
            Life<span style={{ color: 'var(--text-main)' }}>Link</span>
          </span>
        </Link>

        {/* Dynamic Navigation Links */}
        <nav style={{ display: 'flex', alignItems: 'center', gap: '1.25rem' }}>
          {isAuthenticated && (
            <Link 
              to="/labinsight/dashboard" 
              style={{ 
                fontWeight: 600, 
                display: 'inline-flex', 
                alignItems: 'center', 
                gap: '0.35rem',
                color: location.pathname.startsWith('/labinsight') ? 'var(--primary-600)' : 'var(--text-muted)' 
              }}
            >
              <span style={{ 
                background: 'linear-gradient(135deg, #e02424, #9b1c1c)', 
                color: '#ffffff', 
                padding: '0.15rem 0.35rem', 
                borderRadius: '4px', 
                fontSize: '0.65rem', 
                fontWeight: 800,
                letterSpacing: '0.04em'
              }}>
                AI
              </span>
              LabInsight
            </Link>
          )}

          {role === 'ADMIN' && (
            <>
              <Link to="/admin/dashboard" style={{ fontWeight: 600, color: isActive('/admin/dashboard') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Dashboard
              </Link>
              <Link to="/admin/inventory" style={{ fontWeight: 600, color: isActive('/admin/inventory') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Inventory
              </Link>
              <Link to="/admin/requests" style={{ fontWeight: 600, color: isActive('/admin/requests') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Requisitions
              </Link>
              <Link to="/admin/donors" style={{ fontWeight: 600, color: isActive('/admin/donors') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Donors
              </Link>
              <Link to="/admin/hospitals" style={{ fontWeight: 600, color: isActive('/admin/hospitals') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Hospitals
              </Link>
              <Link to="/admin/reports" style={{ fontWeight: 600, color: isActive('/admin/reports') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Reports
              </Link>
              <Link to="/labinsight/reviews" style={{ fontWeight: 600, color: isActive('/labinsight/reviews') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Review Queue
              </Link>
            </>
          )}

          {role === 'DONOR' && (
            <>
              <Link to="/donor/dashboard" style={{ fontWeight: 600, color: isActive('/donor/dashboard') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                My Dashboard
              </Link>
              <Link to="/donor/appointments" style={{ fontWeight: 600, color: isActive('/donor/appointments') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Appointments
              </Link>
              <Link to="/donor/donations" style={{ fontWeight: 600, color: isActive('/donor/donations') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Donation History
              </Link>
            </>
          )}

          {role === 'HOSPITAL' && (
            <>
              <Link to="/hospital/dashboard" style={{ fontWeight: 600, color: isActive('/hospital/dashboard') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Hospital Dashboard
              </Link>
              <Link to="/hospital/inventory" style={{ fontWeight: 600, color: isActive('/hospital/inventory') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Blood Stock
              </Link>
              <Link to="/hospital/requests" style={{ fontWeight: 600, color: isActive('/hospital/requests') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Requisitions
              </Link>
            </>
          )}

          {!isAuthenticated && (
            <>
              <Link to="/" style={{ fontWeight: 600, color: isActive('/') ? 'var(--primary-600)' : 'var(--text-muted)' }}>
                Home
              </Link>
              <Link to="/login" className="btn btn-outline btn-sm">
                Sign In
              </Link>
              <Link to="/register/donor" className="btn btn-primary btn-sm">
                Donate Blood
              </Link>
            </>
          )}
        </nav>

        {/* Notification Bell & User Profile */}
        {isAuthenticated && (
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', position: 'relative' }}>
            
            {/* Notification Bell */}
            <div style={{ position: 'relative' }}>
              <button
                onClick={toggleNotifications}
                style={{ background: 'transparent', border: 'none', padding: '0.4rem', color: 'var(--text-muted)', position: 'relative', display: 'flex' }}
                aria-label="Notifications"
              >
                <Bell size={20} />
                {unreadCount > 0 && (
                  <span
                    style={{
                      position: 'absolute',
                      top: '0px',
                      right: '0px',
                      background: 'var(--primary-600)',
                      color: '#ffffff',
                      borderRadius: '50%',
                      fontSize: '0.7rem',
                      fontWeight: 700,
                      width: '18px',
                      height: '18px',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                    }}
                  >
                    {unreadCount > 9 ? '9+' : unreadCount}
                  </span>
                )}
              </button>

              {/* Notification Dropdown */}
              {showNotifications && (
                <div
                  style={{
                    position: 'absolute',
                    right: 0,
                    top: '2.5rem',
                    width: '320px',
                    background: '#ffffff',
                    border: '1px solid var(--border-color)',
                    borderRadius: 'var(--radius-lg)',
                    boxShadow: 'var(--shadow-lg)',
                    padding: '1rem',
                    zIndex: 200,
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
                    <span style={{ fontWeight: 700, fontSize: '0.95rem' }}>Notifications</span>
                    {notifications.length > 0 && (
                      <button onClick={markAllRead} style={{ background: 'transparent', border: 'none', color: 'var(--primary-600)', fontSize: '0.8rem', fontWeight: 600 }}>
                        Mark all read
                      </button>
                    )}
                  </div>

                  {notifications.length === 0 ? (
                    <div style={{ textAlign: 'center', padding: '1.5rem 0', color: 'var(--text-muted)', fontSize: '0.875rem' }}>
                      No new notifications
                    </div>
                  ) : (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                      {notifications.map((n) => (
                        <div
                          key={n.id}
                          style={{
                            padding: '0.625rem',
                            borderRadius: 'var(--radius-md)',
                            background: 'var(--primary-50)',
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'flex-start',
                            gap: '0.5rem',
                          }}
                        >
                          <div>
                            <div style={{ fontWeight: 600, fontSize: '0.85rem' }}>{n.title}</div>
                            <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{n.message}</div>
                          </div>
                          <button
                            onClick={() => markNotificationRead(n.id)}
                            style={{ background: 'transparent', border: 'none', color: 'var(--primary-600)', padding: '2px' }}
                            title="Mark as read"
                          >
                            <CheckCircle2 size={16} />
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Profile & Logout */}
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.625rem', paddingLeft: '0.5rem', borderLeft: '1px solid var(--border-color)' }}>
              <div style={{ display: 'flex', flexDirection: 'column', textAlign: 'right' }}>
                <span style={{ fontSize: '0.875rem', fontWeight: 600, color: 'var(--text-main)' }}>{user?.email}</span>
                <span className="badge badge-info" style={{ alignSelf: 'flex-end', fontSize: '0.65rem' }}>
                  {role}
                </span>
              </div>
              <button
                onClick={logout}
                style={{
                  background: 'transparent',
                  border: '1px solid var(--border-color)',
                  borderRadius: 'var(--radius-md)',
                  padding: '0.4rem',
                  color: 'var(--text-muted)',
                  display: 'flex',
                }}
                title="Sign Out"
              >
                <LogOut size={16} />
              </button>
            </div>
          </div>
        )}
      </div>
    </header>
  );
};
