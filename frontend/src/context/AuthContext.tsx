import React, { createContext, useContext, useEffect, useState } from 'react';
import { api, getStoredToken, setStoredToken } from '../services/api';
import type { AuthResponse, MetadataPayload, UserProfile } from '../types';

interface AuthContextValue {
  user: UserProfile | null;
  metadata: MetadataPayload | null;
  unreadNotifications: number;
  loginWithResponse: (auth: AuthResponse) => void;
  logout: () => void;
  refreshUnreadCount: () => Promise<void>;
}

const USER_STORAGE_KEY = 'ufcg_cuida_user';

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(() => {
    const token = getStoredToken();
    const rawUser = localStorage.getItem(USER_STORAGE_KEY);
    if (!token || !rawUser) return null;
    try {
      return JSON.parse(rawUser) as UserProfile;
    } catch {
      return null;
    }
  });
  const [metadata, setMetadata] = useState<MetadataPayload | null>(null);
  const [unreadNotifications, setUnreadNotifications] = useState(0);

  useEffect(() => {
    if (metadata) return;

    let cancelled = false;
    let retryTimer: ReturnType<typeof setTimeout> | undefined;

    const loadMetadata = () => {
      api
        .getMetadata()
        .then((data) => {
          if (!cancelled) {
            setMetadata(data);
          }
        })
        .catch(() => {
          if (!cancelled) {
            retryTimer = setTimeout(loadMetadata, 3000);
          }
        });
    };

    loadMetadata();
    return () => {
      cancelled = true;
      if (retryTimer) {
        clearTimeout(retryTimer);
      }
    };
  }, [metadata, user]);

  const refreshUnreadCount = async () => {
    if (!getStoredToken()) {
      setUnreadNotifications(0);
      return;
    }
    try {
      const res = await api.getUnreadNotificationsCount();
      setUnreadNotifications(res.count);
    } catch {
      setUnreadNotifications(0);
    }
  };

  useEffect(() => {
    if (user) {
      void refreshUnreadCount();
    } else {
      setUnreadNotifications(0);
    }
  }, [user]);

  const loginWithResponse = (auth: AuthResponse) => {
    setStoredToken(auth.token);
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(auth.user));
    setUser(auth.user);
  };

  const logout = () => {
    setStoredToken(null);
    localStorage.removeItem(USER_STORAGE_KEY);
    setUser(null);
    setUnreadNotifications(0);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        metadata,
        unreadNotifications,
        loginWithResponse,
        logout,
        refreshUnreadCount,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth deve ser utilizado dentro de AuthProvider');
  }
  return ctx;
}
