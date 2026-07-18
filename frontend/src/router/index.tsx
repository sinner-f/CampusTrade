import { useEffect } from 'react';
import { createBrowserRouter, Navigate, Outlet, useLocation } from 'react-router-dom';
import { AppLayout } from '@/components/layout/AppLayout';
import { authStore, useAuthStore } from '@/store/authStore';
import Home from '@/pages/Home';
import ProductList from '@/pages/ProductList';
import ProductDetail from '@/pages/ProductDetail';
import ProductEdit from '@/pages/ProductEdit';
import Publish from '@/pages/Publish';
import Messages from '@/pages/Messages';
import Orders from '@/pages/Orders';
import Favorites from '@/pages/Favorites';
import Profile from '@/pages/Profile';
import Admin from '@/pages/Admin';
import Login from '@/pages/Login';
import Register from '@/pages/Register';

function RequireAuth({ adminOnly = false }: { adminOnly?: boolean }) {
  const location = useLocation();
  const { token, user, loading } = useAuthStore();

  useEffect(() => {
    if (token && !user && !loading) {
      authStore.loadMe().catch(() => undefined);
    }
  }, [loading, token, user]);

  if (!token) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }
  if (loading || !user) {
    return <div className="py-16 text-center text-on-surface-variant">加载中...</div>;
  }
  if (adminOnly && user.role !== 'ADMIN') {
    return <Navigate to="/" replace />;
  }
  return <Outlet />;
}

export const router = createBrowserRouter([
  {
    path: '/',
    element: <AppLayout />,
    children: [
      { index: true, element: <Home /> },
      { path: 'category', element: <ProductList /> },
      { path: 'products/:id', element: <ProductDetail /> },
      { path: 'login', element: <Login /> },
      { path: 'register', element: <Register /> },
      {
        element: <RequireAuth />,
        children: [
          { path: 'publish', element: <Publish /> },
          { path: 'products/:id/edit', element: <ProductEdit /> },
          { path: 'messages', element: <Messages /> },
          { path: 'orders', element: <Orders /> },
          { path: 'favorites', element: <Favorites /> },
          { path: 'profile', element: <Profile /> },
        ],
      },
      {
        element: <RequireAuth adminOnly />,
        children: [
          { path: 'admin', element: <Admin /> },
        ],
      },
    ],
  },
]);
