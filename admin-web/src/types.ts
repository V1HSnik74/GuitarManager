export interface LoginRequest {
  login: string;
  password: string;
}

export interface RefreshRequest {
  refreshToken: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
}

export interface ErrorResponse {
  status: number;
  message: string;
  code?: string;
}

export type Category = 'Гитара' | 'Усилитель' | 'Кабинет' | 'Педаль' | 'Пресет';
export type FilterTab = 'Все' | Category;

export interface AdminCatalogItemDto {
  id: number;
  category: Category;
  title: string;
  subtitle: string;
  imageUrl: string | null;
  ownerId: number;
  ownerUsername: string
}