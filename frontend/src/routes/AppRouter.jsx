import { Routes, Route, Link } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import ProtectedRoute from './ProtectedRoute.jsx';

import MapPage from '../features/map/pages/MapPage.jsx';
import LoginPage from '../features/auth/pages/LoginPage.jsx';
import RegisterPage from '../features/auth/pages/RegisterPage.jsx';
import VerifyOtpPage from '../features/auth/pages/VerifyOtpPage.jsx';
import ConstituencyFeedPage from '../features/constituency/pages/ConstituencyFeedPage.jsx';
import MlaProfilePage from '../features/constituency/pages/MlaProfilePage.jsx';
import PostDetailPage from '../features/post/pages/PostDetailPage.jsx';
import CreatePostPage from '../features/post/pages/CreatePostPage.jsx';
import EditPostPage from '../features/post/pages/EditPostPage.jsx';
import MyPostsPage from '../features/post/pages/MyPostsPage.jsx';
import ProfilePage from '../features/profile/pages/ProfilePage.jsx';
import BookmarksPage from '../features/profile/pages/BookmarksPage.jsx';
import DashboardPage from '../features/analytics/pages/DashboardPage.jsx';
import ModerationQueuePage from '../features/admin/pages/ModerationQueuePage.jsx';
import AdminUsersPage from '../features/admin/pages/AdminUsersPage.jsx';

function NotFound() {
  const { t } = useTranslation();
  return (
    <div className="mx-auto flex max-w-md flex-col items-center px-4 py-20 text-center">
      <h1 className="text-3xl font-bold text-gray-900">{t('common.notFound')}</h1>
      <p className="mt-2 text-gray-600">{t('common.notFoundDetail')}</p>
      <Link
        to="/"
        className="mt-6 inline-flex rounded-md bg-primary-600 px-4 py-2 text-sm font-medium text-white hover:bg-primary-700"
      >
        {t('common.goHome')}
      </Link>
    </div>
  );
}

export default function AppRouter() {
  return (
    <Routes>
      <Route path="/" element={<MapPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/verify-otp" element={<VerifyOtpPage />} />
      <Route path="/constituencies/:id" element={<ConstituencyFeedPage />} />
      <Route path="/constituencies/:id/mla" element={<MlaProfilePage />} />
      <Route path="/posts/:id" element={<PostDetailPage />} />
      <Route
        path="/posts/new"
        element={
          <ProtectedRoute>
            <CreatePostPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/posts/:id/edit"
        element={
          <ProtectedRoute>
            <EditPostPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/profile"
        element={
          <ProtectedRoute>
            <ProfilePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/profile/posts"
        element={
          <ProtectedRoute>
            <MyPostsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/profile/bookmarks"
        element={
          <ProtectedRoute>
            <BookmarksPage />
          </ProtectedRoute>
        }
      />
      <Route path="/dashboard" element={<DashboardPage />} />
      <Route
        path="/admin/moderation"
        element={
          <ProtectedRoute roles={['MODERATOR', 'ADMIN']}>
            <ModerationQueuePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/admin/users"
        element={
          <ProtectedRoute roles={['ADMIN']}>
            <AdminUsersPage />
          </ProtectedRoute>
        }
      />
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}
