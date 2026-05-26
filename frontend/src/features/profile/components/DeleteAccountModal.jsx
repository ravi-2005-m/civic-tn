import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';
import Modal from '../../../components/ui/Modal.jsx';
import Button from '../../../components/ui/Button.jsx';
import Input from '../../../components/ui/Input.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import api, { extractErrorMessage } from '../../../lib/axios.js';
import { useAuth } from '../../../context/AuthContext.jsx';

const CONFIRM_KEYWORD = 'DELETE';

export default function DeleteAccountModal({ open, onClose }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const [confirmInput, setConfirmInput] = useState('');
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  const close = () => {
    if (busy) return;
    setConfirmInput('');
    setError(null);
    onClose?.();
  };

  const confirmed = confirmInput.trim() === CONFIRM_KEYWORD;

  const onDelete = async () => {
    if (!confirmed) return;
    setBusy(true);
    setError(null);
    try {
      await api.delete('/users/me');
      // Local-only logout (no server call — the user row is already gone, and the
      // server-side refresh tokens were deleted as part of the cascade).
      try {
        await logout();
      } catch {
        // ignore — logout() also clears local session even on network failure
      }
      navigate('/', { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setBusy(false);
    }
  };

  return (
    <Modal
      open={open}
      onClose={close}
      title={t('profile.deleteConfirmTitle')}
      footer={
        <div className="flex justify-end gap-2">
          <Button type="button" variant="secondary" onClick={close} disabled={busy}>
            {t('profile.cancel')}
          </Button>
          <Button
            type="button"
            variant="danger"
            onClick={onDelete}
            loading={busy}
            disabled={!confirmed || busy}
          >
            {t('profile.deleteAccount')}
          </Button>
        </div>
      }
    >
      <div className="space-y-3">
        <p className="text-sm text-gray-700">{t('profile.deleteConfirmBody')}</p>
        {error && <Alert variant="error">{error}</Alert>}
        <Input
          label={t('profile.deleteConfirmInputLabel')}
          value={confirmInput}
          onChange={(e) => setConfirmInput(e.target.value)}
          placeholder={CONFIRM_KEYWORD}
          autoComplete="off"
        />
      </div>
    </Modal>
  );
}
