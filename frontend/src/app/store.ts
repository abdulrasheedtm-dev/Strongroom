import { configureStore } from '@reduxjs/toolkit';
import type { ThunkAction, UnknownAction } from '@reduxjs/toolkit';
import authReducer from '../features/auth/authSlice';
import liveReducer from '../features/live/liveSlice';

export const store = configureStore({
  reducer: {
    auth: authReducer,
    live: liveReducer,
  },
});

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;
export type AppThunk<R = void> = ThunkAction<R, RootState, unknown, UnknownAction>;
