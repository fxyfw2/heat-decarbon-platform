export interface LoginRequest {
  username: string
  password: string
}

export interface UserInfo {
  userId: number
  username: string
  realName: string
  roles: string[]
  roleNames: string[]
  permissions: string[]
}

export interface LoginResult {
  token: string
  tokenType: string
  expiresIn: number
  userInfo: UserInfo
}
