import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useLocation, useNavigate } from 'react-router-dom';
import Card from '../../../components/ui/Card.jsx';
import Button from '../../../components/ui/Button.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import OtpInput from '../components/OtpInput.jsx';
import { useAuth } from '../../../context/AuthContext.jsx';
import { extractErrorMessage } from '../../../lib/axios.js';

export default function VerifyOtpPage() {
  const { t } = useTranslation();
  const { verifyOtp, sendOtp } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const email = location.state?.email || '';
  const [code, setCode] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [resending, setResending] = useState(false);
  const [error, setError] = useState(null);
  const [info, setInfo] = useState(t('auth.otpSent'));

  const onSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    if (code.length !== 6) {
      setError(t('validation.otpInvalid'));
      return;
    }
    setSubmitting(true);
    try {
      await verifyOtp(email, code);
      navigate('/login', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setSubmitting(false);
    }
  };

  const onResend = async () => {
    if (!email) return;
    setError(null);
    setResending(true);
    try {
      await sendOtp(email);
      setInfo(t('auth.otpSent'));
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setResending(false);
    }
  };

  return (
    <div className="mx-auto max-w-md px-4 py-12">
      <Card className="p-6">
        <form onSubmit={onSubmit} className="space-y-4">
          <h1 className="text-xl font-semibold text-gray-900">{t('auth.verifyTitle')}</h1>
          {info && !error && <Alert variant="info">{info}</Alert>}
          {error && <Alert variant="error">{error}</Alert>}
          {email && <p className="text-sm text-gray-600">{email}</p>}
          <div>
            <p className="mb-2 text-sm font-medium text-gray-700">{t('auth.otpEnter')}</p>
            <OtpInput value={code} onChange={setCode} />
          </div>
          <Button type="submit" loading={submitting} className="w-full">
            {t('auth.submitVerify')}
          </Button>
          <button
            type="button"
            onClick={onResend}
            disabled={resending || !email}
            className="w-full text-sm font-medium text-primary-600 hover:text-primary-700 disabled:opacity-50"
          >
            {t('auth.resendOtp')}
          </button>
        </form>
      </Card>
    </div>
  );
}
