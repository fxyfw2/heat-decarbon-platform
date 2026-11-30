import { TOKEN_KEY } from '@/config'

export function getToken(): string {
  return window.localStorage.getItem(TOKEN_KEY) ?? ''
}

export function setToken(token: string): void {
  window.localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken(): void {
  window.localStorage.removeItem(TOKEN_KEY)
}
