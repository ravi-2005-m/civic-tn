import { useTranslation } from 'react-i18next';
import Badge from '../../../components/ui/Badge.jsx';
import { POST_CATEGORIES } from '../../../lib/constants.js';

export default function CategoryBadge({ category }) {
  const { t } = useTranslation();
  if (!category) return null;
  const meta = POST_CATEGORIES.find((c) => c.value === category);
  return <Badge color={meta?.color}>{t(`category.${category}`)}</Badge>;
}
