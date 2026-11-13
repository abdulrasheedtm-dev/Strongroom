import { useState } from 'react';
import { openAccount } from '../../api/customer';
import { useAppDispatch } from '../../app/hooks';
import { describeError } from '../../lib/errors';
import { toastPushed } from '../live/liveSlice';

export function useOpenAccount(onOpened: () => void) {
  const dispatch = useAppDispatch();
  const [opening, setOpening] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function open() {
    setOpening(true);
    setError(null);
    try {
      const account = await openAccount();
      dispatch(toastPushed({ title: 'Account opened', body: account.accountNumber }));
      onOpened();
    } catch (failure) {
      setError(describeError(failure));
    } finally {
      setOpening(false);
    }
  }

  return { open, opening, error };
}
