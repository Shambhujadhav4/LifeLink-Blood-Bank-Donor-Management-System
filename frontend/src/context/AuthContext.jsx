import React, { createContext, useContext, useState, useEffect } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [role, setRole] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initAuth = async () => {
      const token = localStorage.getItem('accessToken');
      if (!token) {
        setLoading(false);
        return;
      }

      try {
        const { data } = await api.get('/auth/me');
        if (data.success && data.data) {
          setUser(data.data);
          setRole(data.data.role);
        } else {
          localStorage.clear();
        }
      } catch (err) {
        localStorage.clear();
        setUser(null);
        setRole(null);
      } finally {
        setLoading(false);
      }
    };

    initAuth();
  }, []);

  const login = async (email, password) => {
    const { data } = await api.post('/auth/login', { email, password });
    if (data.success && data.data) {
      const { accessToken, refreshToken, user: authUser } = data.data;
      localStorage.setItem('accessToken', accessToken);
      localStorage.setItem('refreshToken', refreshToken);
      setUser(authUser);
      setRole(authUser.role);
      return authUser;
    }
    throw new Error(data.message || 'Login failed');
  };

  const registerDonor = async (formData) => {
    const { data } = await api.post('/auth/register/donor', formData);
    return data;
  };

  const registerHospital = async (formData) => {
    const { data } = await api.post('/auth/register/hospital', formData);
    return data;
  };

  const logout = async () => {
    try {
      const refreshToken = localStorage.getItem('refreshToken');
      if (refreshToken) {
        await api.post('/auth/logout', { refreshToken });
      }
    } catch (e) {
      // Ignore network errors on logout
    } finally {
      localStorage.clear();
      setUser(null);
      setRole(null);
      window.location.href = '/login';
    }
  };

  const value = {
    user,
    role,
    loading,
    isAuthenticated: !!user,
    login,
    registerDonor,
    registerHospital,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
