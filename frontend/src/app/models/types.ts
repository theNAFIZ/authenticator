export interface User {
  email: string;
  userId: number;
  token: string;
}

export interface Account {
  id: number;
  accountName: string;
}

export interface TOTPCode {
  accountName: string;
  code: string;
  validFor: number;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}
