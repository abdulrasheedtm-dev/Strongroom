import { createSlice } from '@reduxjs/toolkit';
import type { PayloadAction } from '@reduxjs/toolkit';
import type { Role } from '../../lib/jwt';
import type { SessionEndReason } from '../../session/tokens';

export interface SessionUser {
  id: string;
  email: string;
  role: Role;
}

export interface AuthState {
  status: 'loading' | 'authenticated' | 'anonymous';
  user: SessionUser | null;
  endedReason: Exclude<SessionEndReason, 'signedOut'> | null;
}

const initialState: AuthState = { status: 'loading', user: null, endedReason: null };

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    sessionStarted(state, action: PayloadAction<SessionUser>) {
      state.status = 'authenticated';
      state.user = action.payload;
      state.endedReason = null;
    },
    sessionEnded(state, action: PayloadAction<SessionEndReason>) {
      state.status = 'anonymous';
      state.user = null;
      state.endedReason = action.payload === 'signedOut' ? null : action.payload;
    },
    sessionAbsent(state) {
      state.status = 'anonymous';
      state.user = null;
    },
    endedReasonCleared(state) {
      state.endedReason = null;
    },
  },
});

export const { sessionStarted, sessionEnded, sessionAbsent, endedReasonCleared } = authSlice.actions;
export default authSlice.reducer;
