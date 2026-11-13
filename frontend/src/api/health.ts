import {http} from './http';

export function ping(): Promise<unknown> {
    return http.get<unknown>('/api/health', {auth: false});
}
