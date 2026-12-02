const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');
const AUTH_TOKEN_KEY = 'bragboard.authToken';

export class ApiError extends Error {
  readonly status: number;
  readonly fieldErrors: Record<string, string>;

  constructor(message: string, status: number, fieldErrors: Record<string, string> = {}) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

type ApiErrorResponse = {
  message?: string;
  field_errors?: Record<string, string>;
};

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem(AUTH_TOKEN_KEY);
  const headers = new Headers(options.headers);
  headers.set('Accept', 'application/json');
  if (options.body) headers.set('Content-Type', 'application/json');
  if (token) headers.set('Authorization', `Bearer ${token}`);

  const response = await fetch(`${API_BASE_URL}${path}`, { ...options, headers });
  if (response.status === 204) return undefined as T;

  const contentType = response.headers.get('content-type') || '';
  const body: unknown = contentType.includes('application/json')
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const errorBody = typeof body === 'object' && body !== null ? body as ApiErrorResponse : {};
    const fieldErrors = errorBody.field_errors || {};
    const fieldMessage = Object.values(fieldErrors)[0];
    throw new ApiError(fieldMessage || errorBody.message || `Request failed (${response.status}).`,
      response.status, fieldErrors);
  }

  return body as T;
}

export const api = {
  auth: {
    hasSession: () => Boolean(localStorage.getItem(AUTH_TOKEN_KEY)),
    clearSession: () => localStorage.removeItem(AUTH_TOKEN_KEY),
    async login(email: string, password: string) {
      const result = await request<AuthResponse>('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      });
      localStorage.setItem(AUTH_TOKEN_KEY, result.token);
      return result;
    },
    async register(name: string, department: string, email: string, password: string) {
      const result = await request<AuthResponse>('/api/auth/register', {
        method: 'POST',
        body: JSON.stringify({ name, department, email, password }),
      });
      localStorage.setItem(AUTH_TOKEN_KEY, result.token);
      return result;
    },
    me: () => request<Profile>('/api/auth/me'),
    async logout() {
      try {
        await request<void>('/api/auth/logout', { method: 'POST' });
      } finally {
        localStorage.removeItem(AUTH_TOKEN_KEY);
      }
    },
  },
  workspace: (department?: string, search?: string) => {
    const query = new URLSearchParams();
    if (department && department !== 'All departments') query.set('department', department);
    if (search?.trim()) query.set('search', search.trim());
    const suffix = query.size ? `?${query.toString()}` : '';
    return request<Workspace>(`/api/workspace${suffix}`);
  },
  createShoutout: (message: string, recipientIds: string[]) =>
    request<Shoutout>('/api/shoutouts', {
      method: 'POST',
      body: JSON.stringify({ message, recipient_ids: recipientIds }),
    }),
  createComment: (shoutoutId: string, content: string, parentCommentId: string | null) =>
    request<Comment>(`/api/shoutouts/${shoutoutId}/comments`, {
      method: 'POST',
      body: JSON.stringify({ content, parent_comment_id: parentCommentId }),
    }),
  createReaction: (shoutoutId: string, type: Reaction['type']) =>
    request<Reaction>(`/api/shoutouts/${shoutoutId}/reactions`, {
      method: 'POST',
      body: JSON.stringify({ type }),
    }),
  deleteReaction: (shoutoutId: string, type: Reaction['type']) =>
    request<void>(`/api/shoutouts/${shoutoutId}/reactions/${type}`, { method: 'DELETE' }),
  analytics: () => request<Analytics>('/api/analytics'),
  exportAnalytics: () => request<string>('/api/analytics/export'),
};

export type Profile = {
  id: string;
  name: string;
  email: string;
  department: string;
  role: 'employee' | 'admin';
  joined_at: string;
};

export type Comment = {
  id: string;
  shoutout_id: string;
  user_id: string;
  parent_comment_id: string | null;
  content: string;
  created_at: string;
  user?: Profile;
};

export type Reaction = {
  id: string;
  shoutout_id: string;
  user_id: string;
  type: 'like' | 'clap' | 'star';
};

export type Shoutout = {
  id: string;
  sender_id: string;
  message: string;
  created_at: string;
  sender?: Profile;
  recipients: Profile[];
  comments: Comment[];
  reactions: Reaction[];
};

export type Workspace = {
  profile: Profile;
  profiles: Profile[];
  shoutouts: Shoutout[];
};

export type Analytics = {
  total_shoutouts: number;
  shoutouts_last30_days: number;
  active_contributors: number;
  average_reactions_per_shoutout: number;
  top_recognized: { person: Profile; count: number }[];
  department_counts: { department: string; count: number }[];
};

type AuthResponse = { token: string; user: Profile };
