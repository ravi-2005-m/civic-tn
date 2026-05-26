import { useState, useRef, useEffect } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { useTranslation } from 'react-i18next';
import { Menu, X, ChevronDown, MapPin, BarChart3, PlusCircle, LogOut, User } from 'lucide-react';
import { useAuth } from '../../context/AuthContext.jsx';
import LanguageToggle from '../common/LanguageToggle.jsx';
import NotificationBell from './NotificationBell.jsx';
import api from '../../lib/axios.js';

function resolveAvatarUrl(url) {
  if (typeof url !== 'string' || !url) return null;
  if (url.startsWith('http://') || url.startsWith('https://')) return url;
  if (!url.startsWith('/')) return url;
  const base = (api.defaults.baseURL || '/api').replace(/\/$/, '');
  return url.startsWith(base) ? url : `${base}${url}`;
}

function AvatarBadge({ user }) {
  const url = resolveAvatarUrl(user?.avatarUrl);
  const initial = (user?.name || user?.email || '?').trim().charAt(0).toUpperCase();
  if (url) {
    return <img src={url} alt="" className="h-6 w-6 rounded-full object-cover" />;
  }
  return (
    <span className="flex h-6 w-6 items-center justify-center rounded-full bg-primary-100 text-xs font-semibold text-primary-700">
      {initial}
    </span>
  );
}

export default function Navbar() {
  const { t } = useTranslation();
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileOpen, setMobileOpen] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);
  const menuRef = useRef(null);

  useEffect(() => {
    const onClick = (e) => {
      if (menuRef.current && !menuRef.current.contains(e.target)) setMenuOpen(false);
    };
    document.addEventListener('mousedown', onClick);
    return () => document.removeEventListener('mousedown', onClick);
  }, []);

  const handleLogout = async () => {
    setMenuOpen(false);
    await logout();
    navigate('/');
  };

  const linkClass = ({ isActive }) =>
    `inline-flex items-center gap-1 rounded-md px-3 py-2 text-sm font-medium ${
      isActive ? 'bg-primary-50 text-primary-700' : 'text-gray-700 hover:bg-gray-100'
    }`;

  const isModerator = user?.role === 'MODERATOR' || user?.role === 'ADMIN';
  const isAdmin = user?.role === 'ADMIN';

  return (
    <header className="sticky top-0 z-40 border-b border-gray-200 bg-white shadow-sm">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-4 py-3 sm:px-6">
        <div className="flex items-center gap-2">
          <Link to="/" className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-md bg-primary-600 text-white font-bold">
              T
            </div>
            <span className="text-lg font-bold text-gray-900">{t('app.name')}</span>
          </Link>
        </div>

        {/* Desktop nav */}
        <nav className="hidden items-center gap-1 md:flex">
          <NavLink to="/" className={linkClass} end>
            <MapPin className="h-4 w-4" />
            {t('nav.map')}
          </NavLink>
          <NavLink to="/dashboard" className={linkClass}>
            <BarChart3 className="h-4 w-4" />
            {t('nav.dashboard')}
          </NavLink>
          {isAuthenticated && (
            <NavLink to="/posts/new" className={linkClass}>
              <PlusCircle className="h-4 w-4" />
              {t('nav.createPost')}
            </NavLink>
          )}
          {isModerator && (
            <NavLink to="/admin/moderation" className={linkClass}>
              {t('nav.moderation')}
            </NavLink>
          )}
          {isAdmin && (
            <NavLink to="/admin/users" className={linkClass}>
              {t('nav.users')}
            </NavLink>
          )}
        </nav>

        <div className="flex items-center gap-2">
          <LanguageToggle className="hidden sm:inline-flex" />
          {isAuthenticated && <NotificationBell />}
          {isAuthenticated ? (
            <div className="relative" ref={menuRef}>
              <button
                type="button"
                onClick={() => setMenuOpen((v) => !v)}
                className="inline-flex items-center gap-2 rounded-md border border-gray-300 bg-white px-2 py-1 text-sm font-medium text-gray-700 hover:bg-gray-50"
              >
                <AvatarBadge user={user} />
                <span className="hidden sm:inline">{user?.name || user?.email}</span>
                <ChevronDown className="h-4 w-4" />
              </button>
              {menuOpen && (
                <div className="absolute right-0 mt-2 w-48 rounded-md border border-gray-200 bg-white py-1 shadow-lg">
                  <Link
                    to="/profile"
                    onClick={() => setMenuOpen(false)}
                    className="flex items-center gap-2 px-3 py-2 text-sm text-gray-700 hover:bg-gray-50"
                  >
                    <User className="h-4 w-4" />
                    {t('nav.profile')}
                  </Link>
                  <button
                    type="button"
                    onClick={handleLogout}
                    className="flex w-full items-center gap-2 px-3 py-2 text-sm text-gray-700 hover:bg-gray-50"
                  >
                    <LogOut className="h-4 w-4" />
                    {t('nav.logout')}
                  </button>
                </div>
              )}
            </div>
          ) : (
            <div className="hidden items-center gap-2 md:flex">
              <Link
                to="/login"
                className="rounded-md px-3 py-1.5 text-sm font-medium text-gray-700 hover:bg-gray-100"
              >
                {t('nav.login')}
              </Link>
              <Link
                to="/register"
                className="rounded-md bg-primary-600 px-3 py-1.5 text-sm font-medium text-white hover:bg-primary-700"
              >
                {t('nav.register')}
              </Link>
            </div>
          )}

          <button
            type="button"
            onClick={() => setMobileOpen((v) => !v)}
            className="rounded-md p-2 text-gray-700 hover:bg-gray-100 md:hidden"
            aria-label="Menu"
          >
            {mobileOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
          </button>
        </div>
      </div>

      {mobileOpen && (
        <div className="border-t border-gray-200 bg-white px-4 py-3 md:hidden">
          <nav className="flex flex-col gap-1">
            <NavLink to="/" className={linkClass} onClick={() => setMobileOpen(false)} end>
              {t('nav.map')}
            </NavLink>
            <NavLink to="/dashboard" className={linkClass} onClick={() => setMobileOpen(false)}>
              {t('nav.dashboard')}
            </NavLink>
            {isAuthenticated && (
              <NavLink to="/posts/new" className={linkClass} onClick={() => setMobileOpen(false)}>
                {t('nav.createPost')}
              </NavLink>
            )}
            {isModerator && (
              <NavLink to="/admin/moderation" className={linkClass} onClick={() => setMobileOpen(false)}>
                {t('nav.moderation')}
              </NavLink>
            )}
            {isAdmin && (
              <NavLink to="/admin/users" className={linkClass} onClick={() => setMobileOpen(false)}>
                {t('nav.users')}
              </NavLink>
            )}
            {!isAuthenticated && (
              <>
                <NavLink to="/login" className={linkClass} onClick={() => setMobileOpen(false)}>
                  {t('nav.login')}
                </NavLink>
                <NavLink to="/register" className={linkClass} onClick={() => setMobileOpen(false)}>
                  {t('nav.register')}
                </NavLink>
              </>
            )}
            <div className="pt-2">
              <LanguageToggle />
            </div>
          </nav>
        </div>
      )}
    </header>
  );
}
