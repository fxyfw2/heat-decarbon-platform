import { http } from '@/api/request'
import type { LoginRequest, LoginResult, UserInfo } from '@/types/auth'

export function login(data: LoginRequest): Promise<LoginResult> {
  return http.post<LoginResult>('/auth/login', data)
}

export function logout(): Promise<void> {
  return http.post<void>('/auth/logout')
}

export function getUserInfo(): Promise<UserInfo> {
  return http.get<UserInfo>('/auth/info')
}
