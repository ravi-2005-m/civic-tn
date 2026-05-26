import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { yupResolver } from '@hookform/resolvers/yup';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, Lock, User, Phone, MapPin } from 'lucide-react';
import Input from '../../../components/ui/Input.jsx';
import Button from '../../../components/ui/Button.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import PasswordStrengthMeter from '../../../components/ui/PasswordStrengthMeter.jsx';
import { registerSchema } from '../../../lib/validators.js';
import { useAuth } from '../../../context/AuthContext.jsx';
import { extractErrorMessage } from '../../../lib/axios.js';

export default function RegisterForm() {
  const { t } = useTranslation();
  const { register: registerUser } = useAuth();
  const navigate = useNavigate();
  const [serverError, setServerError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm({ resolver: yupResolver(registerSchema) });

  const passwordValue = watch('password') || '';

  const onSubmit = async (data) => {
    setServerError(null);
    setSubmitting(true);
    try {
      await registerUser(data);
      navigate('/verify-otp', { state: { email: data.email } });
    } catch (err) {
      setServerError(extractErrorMessage(err, t('common.error')));
    } finally {
      setSubmitting(false);
    }
  };

  const tr = (key) => (key ? t(key) : undefined);

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
      <h1 className="text-xl font-semibold text-gray-900">{t('auth.registerTitle')}</h1>
      {serverError && <Alert variant="error">{serverError}</Alert>}
      <Input
        label={t('auth.name')}
        icon={User}
        autoComplete="name"
        error={tr(errors.name?.message)}
        {...register('name')}
      />
      <Input
        label={t('auth.email')}
        type="email"
        icon={Mail}
        autoComplete="email"
        error={tr(errors.email?.message)}
        {...register('email')}
      />
      <Input
        label={t('auth.phone')}
        icon={Phone}
        inputMode="numeric"
        maxLength={10}
        autoComplete="tel"
        error={tr(errors.phone?.message)}
        {...register('phone')}
      />
      <Input
        label={t('auth.pincode')}
        icon={MapPin}
        inputMode="numeric"
        maxLength={6}
        autoComplete="postal-code"
        error={tr(errors.pincode?.message)}
        {...register('pincode')}
      />
      <div>
        <Input
          label={t('auth.password')}
          type="password"
          icon={Lock}
          autoComplete="new-password"
          error={tr(errors.password?.message)}
          {...register('password')}
        />
        <PasswordStrengthMeter password={passwordValue} />
      </div>
      <Button type="submit" loading={submitting} className="w-full">
        {t('auth.submitRegister')}
      </Button>
      <p className="text-center text-sm text-gray-600">
        {t('auth.haveAccount')}{' '}
        <Link to="/login" className="font-medium text-primary-600 hover:text-primary-700">
          {t('nav.login')}
        </Link>
      </p>
    </form>
  );
}
