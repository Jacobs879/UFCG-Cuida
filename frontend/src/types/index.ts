export type UserRole = 'USER' | 'TRIAGE';

export type CampusCode =
  | 'CAMPINA_GRANDE'
  | 'CAMPINA_GRANDE_CCBS'
  | 'CAJAZEIRAS'
  | 'SOUSA'
  | 'SOUSA_CENTRO'
  | 'PATOS'
  | 'CUITE'
  | 'SUME'
  | 'POMBAL';

export type ReportCategoryCode =
  | 'BANHEIROS_HIGIENE'
  | 'ILUMINACAO'
  | 'AGUA_INSTALACOES'
  | 'EQUIPAMENTOS'
  | 'ACESSIBILIDADE'
  | 'ESTRUTURA_MOBILIARIO';

export type ReportStatusCode =
  | 'RECEBIDO'
  | 'EM_ANALISE'
  | 'ENCAMINHADO'
  | 'RESOLVIDO'
  | 'REJEITADO';

export interface UserProfile {
  id: number;
  firstName: string;
  fullName: string;
  email: string;
  role: UserRole;
  roleLabel: string;
}

export interface AuthResponse {
  token: string;
  user: UserProfile;
}

export interface ForgotPasswordResponse {
  message: string;
  demoMode: boolean;
  resetToken: string | null;
  resetUrl: string | null;
}

export interface ReportItem {
  id: number;
  title: string;
  description: string | null;
  campus: CampusCode;
  campusLabel: string;
  category: ReportCategoryCode;
  categoryLabel: string;
  status: ReportStatusCode;
  statusLabel: string;
  statusColor: string;
  latitude: number;
  longitude: number;
  locationDetail: string | null;
  photoData: string | null;
  authorDisplayName: string;
  authoredByCurrentUser: boolean;
  supportCount: number;
  supportedByCurrentUser: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface StatusHistoryItem {
  id: number;
  previousStatus: ReportStatusCode;
  previousStatusLabel: string;
  newStatus: ReportStatusCode;
  newStatusLabel: string;
  institutionalResponse: string | null;
  changedAt: string;
}

export interface ReportDetail {
  report: ReportItem;
  history: StatusHistoryItem[];
}

export interface SupportToggleResult {
  reportId: number;
  supportCount: number;
  supportedByCurrentUser: boolean;
}

export interface ReportSummary {
  total: number;
  recebido: number;
  emAnalise: number;
  encaminhado: number;
  resolvido: number;
  rejeitado: number;
}

export interface NotificationItem {
  id: number;
  reportId: number;
  reportTitle: string;
  newStatus: ReportStatusCode;
  newStatusLabel: string;
  institutionalResponse: string | null;
  message: string;
  read: boolean;
  createdAt: string;
}

export interface CampusOption {
  value: CampusCode;
  label: string;
  latitude: number;
  longitude: number;
  defaultZoom: number;
}

export interface OptionItem<T extends string = string> {
  value: T;
  label: string;
}

export interface StatusOption extends OptionItem<ReportStatusCode> {
  colorHex: string;
}

export interface MetadataPayload {
  campuses: CampusOption[];
  categories: OptionItem<ReportCategoryCode>[];
  statuses: StatusOption[];
}
