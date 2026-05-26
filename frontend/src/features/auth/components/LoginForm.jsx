import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { Mail, Lock } from 'lucide-react';
import Input from '../../../components/ui/Input.jsx';
import Button from '../../../components/ui/Button.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import { loginSchema } from '../../../lib/validators.js';
import { useAuth } from '../../../context/AuthContext.jsx';
import { extractErrorMessage } from '../../../lib/axios.js';

export default function LoginForm() {
  const { t } = useTranslation();
  const { login, sendOtp } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [serverError, setServerError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({ resolver: yupResolver(loginSchema), defaultValues: { rememberMe: false } });

  const onSubmit = async (data) => {
    setServerError(null);
    setSubmitting(true);
    try {
      await login(data.email, data.password, data.rememberMe ?? false);
      const from = location.state?.from || '/';
      navigate(from, { replace: true });
    } catch (err) {
      const status = err?.response?.status;
      const msg = extractErrorMessage(err, t('common.error'));
      // Backend returns 403 with message "Email not verified" when an unverified user
      // tries to log in. Fire off a fresh OTP and bounce them to the verify page —
      // no manual click required.
      if (status === 403 && /verif/i.test(msg)) {
        try {
          await sendOtp(data.email);
        } catch {
          // Even if resend fails (rate-limited, transient SMTP error, etc.) we still
          // navigate. VerifyOtpPage has its own "Resend code" button as fallback.
        }
        navigate('/verify-otp', {
          replace: true,
          state: { email: data.email, fromLogin: true },
        });
        return;
      }
      setServerError(msg);
    } finally {
      setSubmitting(false);
    }
  };

  const tr = (key) => (key ? t(key) : undefined);

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
      <h1 className="text-xl font-semibold text-gray-900">{t('auth.loginTitle')}</h1>
      {serverError && <Alert variant="error">{serverError}</Alert>}
      <Input
        label={t('auth.email')}
        type="email"
        icon={Mail}
        autoComplete="email"
        error={tr(errors.email?.message)}
        {...register('email')}
      />
      <Input
        label={t('auth.password')}
        type="password"
        icon={Lock}
        autoComplete="current-password"
        error={tr(errors.password?.message)}
        {...register('password')}
      />
      <label className="flex items-center gap-2 text-sm text-gray-700">
        <input
          type="checkbox"
          className="h-4 w-4 rounded border-gray-300 text-primary-600 focus:ring-primary-500"
          {...register('rememberMe')}
        />
        {t('auth.rememberMe')}
      </label>
      <Button type="submit" loading={submitting} className="w-full">
        {t('auth.submitLogin')}
      </Button>
      <p className="text-center text-sm text-gray-600">
        {t('auth.noAccount')}{' '}
        <Link to="/register" className="font-medium text-primary-600 hover:text-primary-700">
          {t('nav.register')}
        </Link>
      </p>
    </form>
  );
}
