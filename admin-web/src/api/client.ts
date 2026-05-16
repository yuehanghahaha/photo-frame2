import axios from 'axios';

const devAdminId = import.meta.env.DEV ? (import.meta.env.VITE_DEV_ADMIN_ID ?? '1') : import.meta.env.VITE_DEV_ADMIN_ID;
const ACCESS_TOKEN_KEY = 'rjlp_admin_access_token';
const REFRESH_TOKEN_KEY = 'rjlp_admin_refresh_token';

export const apiClient = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: devAdminId ? { 'X-Dev-Admin-Id': devAdminId } : undefined,
});

apiClient.interceptors.request.use((config) => {
  const token = getAdminAccessToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export type ApiEnvelope<T> = {
  success: boolean;
  code: string;
  message: string;
  traceId: string;
  data: T;
  details?: unknown;
};

export type PageResult<T> = {
  records: T[];
  total: number;
  size: number;
  current: number;
};

export async function apiGet<T>(url: string, params?: Record<string, unknown>): Promise<T> {
  const response = await apiClient.get<ApiEnvelope<T>>(url, { params });
  return response.data.data;
}

export async function apiPost<T>(url: string, body?: unknown): Promise<T> {
  const response = await apiClient.post<ApiEnvelope<T>>(url, body);
  return response.data.data;
}

export async function apiPut<T>(url: string, body?: unknown): Promise<T> {
  const response = await apiClient.put<ApiEnvelope<T>>(url, body);
  return response.data.data;
}

export function getAdminAccessToken() {
  return localStorage.getItem(ACCESS_TOKEN_KEY) ?? '';
}

export function setAdminTokens(accessToken: string, refreshToken: string) {
  localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
  localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
}

export function clearAdminTokens() {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(REFRESH_TOKEN_KEY);
}

export function hasDevAdminIdentity() {
  return Boolean(devAdminId);
}
