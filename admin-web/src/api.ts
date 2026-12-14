import type {
  AdminCatalogItemDto,
  AuthResponse,
  Category,
  ErrorResponse,
  LoginRequest,
  RefreshRequest,
} from './types';

const ACCESS_KEY = 'admin_access';
const REFRESH_KEY = 'admin_refresh';

const DELETE_ENDPOINTS: Record<Category, string> = {
  'Гитара': '/api/guitars/admin',
  'Усилитель': '/api/amps/admin',
  'Кабинет': '/api/cabs/admin',
  'Педаль': '/api/pedals/admin',
  'Пресет': '/api/setups/admin',
};

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export function hasToken(): boolean {
  return Boolean(localStorage.getItem(ACCESS_KEY));
}

function saveTokens(auth: AuthResponse): void {
  localStorage.setItem(ACCESS_KEY, auth.accessToken);
  localStorage.setItem(REFRESH_KEY, auth.refreshToken);
}

export function clearTokens(): void {
  localStorage.removeItem(ACCESS_KEY);
  localStorage.removeItem(REFRESH_KEY);
}

async function parseError(res: Response): Promise<string> {
  try {
    const body = (await res.json()) as Partial<ErrorResponse>;
    if (body.message) return body.message;
  } catch {

  }
  if (res.status === 401) return 'Неверный логин или пароль';
  if (res.status === 403) return 'Доступ запрещён: нужны права администратора';
  return `Ошибка сервера (${res.status})`;
}

async function tryRefresh(): Promise<boolean> {
  const refreshToken = localStorage.getItem(REFRESH_KEY);
  if (!refreshToken) return false;
  const body: RefreshRequest = { refreshToken };
  const res = await fetch('/api/auth/refresh', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });

  if (!res.ok) {
    clearTokens();
    return false;
  }

  saveTokens((await res.json()) as AuthResponse);
  return true;
}

async function apiFetch<T>(url: string, init: RequestInit = {}, allowRefresh = true): Promise<T> {
  const token = localStorage.getItem(ACCESS_KEY);
  const headers = new Headers(init.headers);
  if (token) headers.set('Authorization', `Bearer ${token}`);
  if (init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }

  const res = await fetch(url, { ...init, headers });

  if (res.status === 401 && allowRefresh && (await tryRefresh())) {
    return apiFetch<T>(url, init, false);
  }

  if (!res.ok) {
    throw new ApiError(res.status, await parseError(res));
  }

  if (res.status === 204) return undefined as T;
  return (await res.json()) as T;
}

export async function login(body: LoginRequest): Promise<void> {
  const res = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    throw new ApiError(res.status, await parseError(res));
  }
  saveTokens((await res.json()) as AuthResponse);
}

export async function logout(): Promise<void> {
  const refreshToken = localStorage.getItem(REFRESH_KEY);
  clearTokens();
  if (!refreshToken) return;
  try {
    const body: RefreshRequest = { refreshToken };
    await fetch('/api/auth/logout', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    });
  } catch {

  }
}

export async function loadCatalog(): Promise<AdminCatalogItemDto[]> {
  return apiFetch<AdminCatalogItemDto[]>('/api/admin/catalog');
}

export async function deleteCatalogItem(category: Category, id: number): Promise<void> {
  await apiFetch<void>(`${DELETE_ENDPOINTS[category]}/${id}`, { method: 'DELETE' });
}