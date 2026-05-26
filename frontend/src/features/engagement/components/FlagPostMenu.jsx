import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Flag } from 'lucide-react';
import Modal from '../../../components/ui/Modal.jsx';
import Button from '../../../components/ui/Button.jsx';
import Select from '../../../components/ui/Select.jsx';
import Alert from '../../../components/ui/Alert.jsx';
import { FLAG_REASONS } from '../../../lib/constants.js';
import { useLanguage } from '../../../context/LanguageContext.jsx';
import api, { extractErrorMessage } from '../../../lib/axios.js';

export default function FlagPostMenu({ postId }) {
  const { t } = useTranslation();
  const { language } = useLanguage();
  const [open, setOpen] = useState(false);
  const [reason, setReason] = useState(FLAG_REASONS[0].value);
  const [detail, setDetail] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);
  const [done, setDone] = useState(false);

  const close = () => {
    setOpen(false);
    setError(null);
    setDone(false);
    setDetail('');
  };

  const submit = async () => {
    setError(null);
    setSubmitting(true);
    try {
      await api.post(`/posts/${postId}/flag`, { reason, detail });
      setDone(true);
    } catch (err) {
      setError(extractErrorMessage(err, t('common.error')));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <>
      <button
        type="button"
        onClick={() => setOpen(true)}
        className="inline-flex items-center gap-1 text-sm text-gray-500 hover:text-red-600"
      >
        <Flag className="h-4 w-4" />
        {t('post.flag')}
      </button>
      <Modal
        open={open}
        onClose={close}
        title={t('post.flag')}
        footer={
          done ? (
            <Button onClick={close} className="w-full">
              {t('common.close')}
            </Button>
          ) : (
            <div className="flex justify-end gap-2">
              <Button variant="secondary" onClick={close}>
                {t('common.close')}
              </Button>
              <Button onClick={submit} loading={submitting} variant="danger">
                {t('post.flagSubmit')}
              </Button>
            </div>
          )
        }
      >
        {done ? (
          <Alert variant="success">{t('admin.actionSuccess')}</Alert>
        ) : (
          <div className="space-y-3">
            {error && <Alert variant="error">{error}</Alert>}
            <Select
              label={t('post.flagReason')}
              value={reason}
              onChange={(e) => setReason(e.target.value)}
            >
              {FLAG_REASONS.map((r) => (
                <option key={r.value} value={r.value}>
                  {language === 'ta' ? r.label_ta : r.label_en}
                </option>
              ))}
            </Select>
            <textarea
              rows={3}
              value={detail}
              onChange={(e) => setDetail(e.target.value)}
              className="block w-full rounded-md border border-gray-300 px-3 py-2 text-sm shadow-sm focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
              placeholder={t('post.flagReason')}
            />
          </div>
        )}
      </Modal>
    </>
  );
}
