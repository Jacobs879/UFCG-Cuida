import type {
  AuthResponse,
  CampusCode,
  ForgotPasswordResponse,
  MetadataPayload,
  NotificationItem,
  ReportCategoryCode,
  ReportDetail,
  ReportItem,
  ReportStatusCode,
  ReportSummary,
  SupportToggleResult,
} from '../types';

const API_BASE = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '');
const TOKEN_KEY = 'ufcg_cuida_token';

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setStoredToken(token: string | null): void {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getStoredToken();
  const headers = new Headers(options.headers);
  if (!headers.has('Content-Type') && options.body) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    let message = `Erro na requisição (${response.status}).`;
    try {
      const errBody = await response.json();
      if (errBody?.fieldErrors && Object.keys(errBody.fieldErrors).length > 0) {
        const firstFieldMsg = Object.values(errBody.fieldErrors)[0];
        message = String(firstFieldMsg);
      } else if (errBody?.message) {
        message = errBody.message;
      }
    } catch {
      // Mantem mensagem padrao caso a resposta nao seja JSON.
    }
    throw new Error(message);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') ?? '';
  if (contentType.includes('text/html')) {
    return (await response.text()) as T;
  }
  return (await response.json()) as T;
}

export const api = {
  getMetadata(): Promise<MetadataPayload> {
    return request('/api/metadata');
  },

  register(payload: {
    fullName: string;
    email: string;
    password: string;
    registrationNumber?: string;
  }): Promise<AuthResponse> {
    return request('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  login(payload: { email: string; password: string }): Promise<AuthResponse> {
    return request('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  forgotPassword(email: string): Promise<ForgotPasswordResponse> {
    return request('/api/auth/forgot-password', {
      method: 'POST',
      body: JSON.stringify({ email }),
    });
  },

  resetPassword(token: string, newPassword: string): Promise<{ message: string }> {
    return request('/api/auth/reset-password', {
      method: 'POST',
      body: JSON.stringify({ token, newPassword }),
    });
  },

  listReports(params: {
    campus?: CampusCode | '';
    category?: ReportCategoryCode | '';
    status?: ReportStatusCode | '';
    sortBy?: 'recent' | 'relevance';
  }): Promise<ReportItem[]> {
    const query = new URLSearchParams();
    if (params.campus) query.set('campus', params.campus);
    if (params.category) query.set('category', params.category);
    if (params.status) query.set('status', params.status);
    if (params.sortBy) query.set('sortBy', params.sortBy);
    const qs = query.toString();
    return request(`/api/reports${qs ? `?${qs}` : ''}`);
  },

  getReportsSummary(campus?: CampusCode | ''): Promise<ReportSummary> {
    const qs = campus ? `?${new URLSearchParams({ campus }).toString()}` : '';
    return request(`/api/reports/summary${qs}`);
  },

  findSimilarReports(params: {
    campus: CampusCode;
    category: ReportCategoryCode;
    lat: number;
    lng: number;
  }): Promise<ReportItem[]> {
    const query = new URLSearchParams({
      campus: params.campus,
      category: params.category,
      lat: String(params.lat),
      lng: String(params.lng),
    });
    return request(`/api/reports/similar?${query.toString()}`);
  },

  listMyReports(): Promise<ReportItem[]> {
    return request('/api/reports/mine');
  },

  getReportDetail(id: number): Promise<ReportDetail> {
    return request(`/api/reports/${id}`);
  },

  createReport(payload: {
    title: string;
    description?: string;
    campus: CampusCode;
    category: ReportCategoryCode;
    latitude: number;
    longitude: number;
    locationDetail?: string;
    photoData?: string | null;
    showFirstName: boolean;
  }): Promise<ReportItem> {
    return request('/api/reports', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  updateReportStatus(
    id: number,
    payload: { status: ReportStatusCode; institutionalResponse?: string }
  ): Promise<ReportDetail> {
    return request(`/api/reports/${id}/status`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    });
  },

  toggleSupport(id: number): Promise<SupportToggleResult> {
    return request(`/api/reports/${id}/support`, {
      method: 'POST',
    });
  },

  deleteReport(id: number): Promise<void> {
    return request(`/api/reports/${id}`, {
      method: 'DELETE',
    });
  },

  listNotifications(): Promise<NotificationItem[]> {
    return request('/api/notifications');
  },

  getUnreadNotificationsCount(): Promise<{ count: number }> {
    return request('/api/notifications/unread-count');
  },

  markNotificationAsRead(id: number): Promise<NotificationItem> {
    return request(`/api/notifications/${id}/read`, {
      method: 'PATCH',
    });
  },

  markAllNotificationsAsRead(): Promise<void> {
    return request('/api/notifications/read-all', {
      method: 'PATCH',
    });
  },

   fetchReportsMapHtml(params: {
    campus?: CampusCode | '';
    category?: ReportCategoryCode | '';
    status?: ReportStatusCode | '';
    focusLat?: number;
    focusLng?: number;
  }): Promise<string> {
    const query = new URLSearchParams();
    if (params.campus) query.set('campus', params.campus);
    if (params.category) query.set('category', params.category);
    if (params.status) query.set('status', params.status);
    if (params.focusLat != null && params.focusLng != null) {
      query.set('focusLat', String(params.focusLat));
      query.set('focusLng', String(params.focusLng));
    }
    const qs = query.toString();
    return request(`/api/map/reports${qs ? `?${qs}` : ''}`);
  }, 

  fetchPickerMapHtml(params: {
    campus: CampusCode;
    lat?: number | null;
    lng?: number | null;
  }): Promise<string> {
    const query = new URLSearchParams({ campus: params.campus });
    if (params.lat != null && params.lng != null) {
      query.set('lat', String(params.lat));
      query.set('lng', String(params.lng));
    }
    return request(`/api/map/picker?${query.toString()}`);
  },
};
