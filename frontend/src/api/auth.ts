import {http} from './http';
import type {LoginResponse} from './types';

export function login(email: string, password: string): Promise<LoginResponse> {
    return http.post<LoginResponse>('/api/auth/v1/login', {email, password}, {auth: false});
}

export function register(email: string, password: string): Promise<null> {
    return http.post<null>('/api/auth/v1/register', {email, password}, {auth: false});
}

export function logout(refreshToken: string): Promise<boolean> {
    return http.post<boolean>('/api/auth/v1/logout', {refreshToken}, {auth: false});
}

export function bootstrapAdmin(strongRoomSecretKey: string, email: string, password: string): Promise<null> {
    return http.post<null>('/api/auth/v1/bootstrap', {strongRoomSecretKey, email, password}, {auth: false});
}
