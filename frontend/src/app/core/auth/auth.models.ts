export interface AuthUser {
  id: string;
  email: string;
  fullName: string;
  role: 'INVESTOR' | 'PROJECT_OWNER' | 'ANALYST' | 'COMPLIANCE_OFFICER' | 'FINANCE_OFFICER' | 'SUPPORT_AGENT' | 'ADMIN' | 'SUPER_ADMIN' | 'SHARIA_SCHOLAR' | 'AUDITOR';
}
export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: 'Bearer';
  expiresIn: number;
  user: AuthUser;
}
export type RegistrationResponse = AuthUser;
export interface LoginRequest { email: string; password: string; }
export interface RegisterRequest { email: string; password: string; fullName: string; accountType: 'INVESTOR' | 'PROJECT_OWNER'; }
