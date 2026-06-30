import { useEffect } from 'react';
import { RouterProvider } from 'react-router-dom';
import { router } from './router';
import { authStore } from './store/authStore';

export default function App() {
  useEffect(() => {
    if (authStore.getState().token) {
      authStore.loadMe().catch(() => undefined);
    }
  }, []);

  return <RouterProvider router={router} />;
}
