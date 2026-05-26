import { createContext, useContext, useEffect, useReducer, useCallback } from 'react';
import api from '../lib/axios.js';

const ACCESS_KEY = 'civic_access';
const REFRESH_KEY = 'civic_refresh';
const USER_KEY = 'civic_user';

const initialState = {
  user: null,
  accessToken: null,
  refreshToken: null,
  loading: true,
};

function reducer(state, action) {
  switch (action.type) {
    case 'SET_LOADING':
      return { ...state, loading: action.payload };
    case 'LOGIN_SUCCESS':
      return {
        ...state,
        user: action.payload.user,
        accessToken: action.payload.accessToken,
        refreshToken: action.payload.refreshToken,
        loading: false,
      };
    case 'SET_USER':
      return { ...state, user: action.payload };
    case 'LOGOUT':
      return { user: null, accessToken: null, refreshToken: null, loading: false };
    default:
      return state;
  }
}

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [state, dispatch] = useReducer(reducer, initialState);

  // Restore session on mount
  useEffect(() => {
    const accessToken = localStorage.getItem(ACCESS_KEY);
    const refreshToken = localStorage.getItem(REFRESH_KEY);
    const userJson = localStorage.getItem(USER_KEY);
    if (accessToken && refreshToken && userJson) {
      try {
        const user = JSON.parse(userJson);
        dispatch({
          type: 'LOGIN_SUCCESS',
          payload: { user, accessToken, refreshToken },
        });
      } catch {
        dispatch({ type: 'SET_LOADING', payload: false });
      }
    } else {
      dispatch({ type: 'SET_LOADING', payload: false });
    }
  }, []);

  const persistSession = (user, accessToken, refreshToken) => {
    localStorage.setItem(ACCESS_KEY, accessToken);
    localStorage.setItem(REFRESH_KEY, refreshToken);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
  };

  const clearSession = () => {
    localStorage.removeItem(ACCESS_KEY);
    localStorage.removeItem(REFRESH_KEY);
    localStorage.removeItem(USER_KEY);
  };

  const login = useCallback(async (email, password, rememberMe = false) => {
    const res = await api.post('/auth/login', { email, password, rememberMe });
    const payload = res.data?.data ?? res.data;
    const { user, accessToken, refreshToken } = payload;
    persistSession(user, accessToken, refreshToken);
    dispatch({
      type: 'LOGIN_SUCCESS',
      payload: { user, accessToken, refreshToken },
    });
    return user;
  }, []);

  const register = useCallback(async (data) => {
    const res = await api.post('/auth/register', data);
    return res.data?.data ?? res.data;
  }, []);

  const verifyOtp = useCallback(async (email, code) => {
    // Backend's OtpVerifyRequest DTO expects field name `otp`, not `code`.
    const res = await api.post('/auth/verify-otp', { email, otp: code });
    return res.data?.data ?? res.data;
  }, []);

  const sendOtp = useCallback(async (email) => {
    const res = await api.post('/auth/send-otp', { email });
    return res.data?.data ?? res.data;
  }, []);

  const refresh = useCallback(async () => {
    const refreshToken = localStorage.getItem(REFRESH_KEY);
    if (!refreshToken) throw new Error('No refresh token');
    const res = await api.post('/auth/refresh', { refreshToken });
    const payload = res.data?.data ?? res.data;
    const user = payload.user ?? state.user;
    persistSession(user, payload.accessToken, payload.refreshToken);
    dispatch({
      type: 'LOGIN_SUCCESS',
      payload: {
        user,
        accessToken: payload.accessToken,
        refreshToken: payload.refreshToken,
      },
    });
    return payload.accessToken;
  }, [state.user]);

  const logout = useCallback(async () => {
    try {
      await api.post('/auth/logout');
    } catch {
      // ignore network failure on logout
    }
    clearSession();
    dispatch({ type: 'LOGOUT' });
  }, []);

  const updateUser = useCallback((user) => {
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    dispatch({ type: 'SET_USER', payload: user });
  }, []);

  const value = {
    ...state,
    isAuthenticated: !!state.accessToken,
    login,
    logout,
    register,
    verifyOtp,
    sendOtp,
    refresh,
    updateUser,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
}
