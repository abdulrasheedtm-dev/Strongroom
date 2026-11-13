import {ApiError} from '../../api/ApiError';
import * as authApi from '../../api/auth';
import {refreshSession} from '../../api/http';
import type {LoginResponse} from '../../api/types';
import type {AppThunk} from '../../app/store';
import {decodeJwt, normalizeRole} from '../../lib/jwt';
import {endSession, getRefreshToken, setTokens} from '../../session/tokens';
import {sessionAbsent, sessionStarted} from './authSlice';
import type {SessionUser} from './authSlice';

function toSessionUser(tokens: LoginResponse): SessionUser | null {
    const claims = decodeJwt(tokens.accessToken);
    const role = claims ? normalizeRole(claims.role) : null;
    if (!claims || !role) return null;
    return {id: claims.sub, email: tokens.email, role};
}

export const login =
    (email: string, password: string): AppThunk<Promise<void>> =>
        async (dispatch) => {
            const tokens = await authApi.login(email, password);
            setTokens(tokens.accessToken, tokens.refreshToken);
            const user = toSessionUser(tokens);
            if (!user) {
                endSession('expired');
                throw new ApiError(500, 'Invalid Session', 'We could not start your session. Please try again.');
            }
            dispatch(sessionStarted(user));
        };

export const bootstrapSession = (): AppThunk<Promise<void>> => async (dispatch) => {
    if (!getRefreshToken()) {
        dispatch(sessionAbsent());
        return;
    }
    try {
        const tokens = await refreshSession();
        const user = toSessionUser(tokens);
        if (user) {
            dispatch(sessionStarted(user));
        } else {
            endSession('expired');
        }
    } catch {
        dispatch(sessionAbsent());
    }
};

export const logout = (): AppThunk<Promise<void>> => async () => {
    const refreshToken = getRefreshToken();
    try {
        if (refreshToken) await authApi.logout(refreshToken);
    } catch {
    }
    endSession('signedOut');
};
