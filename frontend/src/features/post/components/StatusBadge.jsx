import { useTranslation } from 'react-i18next';
import Badge from '../../../components/ui/Badge.jsx';
import { POST_STATUSES } from '../../../lib/constants.js';

export default function StatusBadge({ status }) {
  const { t } = useTranslation();
  if (!status) return null;
  const meta = POST_STATUSES.find((s) => s.value === status);
  return <Badge color={meta?.color}>{t(`status.${status}`)}</Badge>;
}
