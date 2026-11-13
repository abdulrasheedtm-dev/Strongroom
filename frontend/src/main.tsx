import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { Provider } from 'react-redux';
import { RouterProvider } from 'react-router-dom';
import './styles/index.css';
import { startLiveBridge } from './app/liveBridge';
import { router } from './app/router';
import { store } from './app/store';
import { sessionEnded } from './features/auth/authSlice';
import { bootstrapSession } from './features/auth/authThunks';
import { startRefreshScheduler } from './session/refreshScheduler';
import { onSessionEnded } from './session/tokens';

onSessionEnded((reason) => {
  store.dispatch(sessionEnded(reason));
});
startRefreshScheduler();
startLiveBridge(store);
void store.dispatch(bootstrapSession());

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <Provider store={store}>
      <RouterProvider router={router} />
    </Provider>
  </StrictMode>,
);
