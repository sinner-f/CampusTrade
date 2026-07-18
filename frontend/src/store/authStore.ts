import { useSyncExternalStore } from 'react';
import * as authApi from '@/api/authApi';
import * as userApi from '@/api/userApi';
import type { LoginRequest, RegisterRequest, User } from '@/types/user';
import type { UserUpdateRequest } from '@/types/user';
import { clearToken, getToken, setToken } from '@/utils/token';

interface AuthState {
  token: string | null;
  user: User | null;
  loading: boolean;
}

let state: AuthState = {
  token: getToken(),
  user: null,
  loading: false,
};

const listeners = new Set<() => void>();

function emit() {
  listeners.forEach((listener) => listener());
}

function snapshot(): AuthState {
  return state;
}

function setState(next: Partial<AuthState>) {
  state = { ...state, ...next };
  emit();
}

export const authStore = {
  subscribe(listener: () => void) {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },

  getState: snapshot,

  async login(data: LoginRequest) {
    setState({ loading: true });
    try {
      const response = await authApi.login(data);
      const payload = response.data.data;
      setToken(payload.token);
      setState({ token: payload.token, user: payload.user, loading: false });
      return payload.user;
    } catch (error) {
      setState({ loading: false });
      throw error;
    }
  },

  async register(data: RegisterRequest) {
    return authApi.register(data);
  },

  async loadMe() {
    if (!state.token) {
      setState({ user: null });
      return null;
    }
    setState({ loading: true });
    try {
      const response = await authApi.me();
      const user = response.data.data;
      setState({ user, loading: false });
      return user;
    } catch (error) {
      clearToken();
      setState({ token: null, user: null, loading: false });
      throw error;
    }
  },

  async updateProfile(data: UserUpdateRequest) {
    setState({ loading: true });
    try {
      const response = await userApi.updateCurrentUser(data);
      const user = response.data.data;
      setState({ user, loading: false });
      return user;
    } catch (error) {
      setState({ loading: false });
      throw error;
    }
  },

  async logout() {
    try {
      if (state.token) {
        await authApi.logout();
      }
    } finally {
      clearToken();
      setState({ token: null, user: null, loading: false });
    }
  },
};

export function useAuthStore() {
  return useSyncExternalStore(authStore.subscribe, authStore.getState, authStore.getState);
}
