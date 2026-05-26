import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';

const SEGMENT_COLORS = [
  'bg-red-500',     // 0-1
  'bg-red-500',     // 0-1
  'bg-amber-500',   // 2
  'bg-emerald-500', // 3
  'bg-green-700',   // 4
];

function computeScore(password) {
  if (!password) return 0;
  let score = 0;
  if (password.length >= 8) score += 1;
  if (/\d/.test(password)) score += 1;
  if (/[A-Z]/.test(password)) score += 1;
  if (/[^A-Za-z0-9]/.test(password)) score += 1;
  return Math.min(score, 4);
}

const LABEL_KEYS = [
  'auth.strengthWeak',       // 0
  'auth.strengthWeak',       // 1
  'auth.strengthFair',       // 2
  'auth.strengthStrong',     // 3
  'auth.strengthVeryStrong', // 4
];

export default function PasswordStrengthMeter({ password = '' }) {
  const { t } = useTranslation();
  const score = useMemo(() => computeScore(password), [password]);
  const labelKey = LABEL_KEYS[score] || 'auth.strengthWeak';
  const color = SEGMENT_COLORS[score] || SEGMENT_COLORS[0];

  return (
    <div aria-live="polite">
      <div className="mt-2 flex gap-1" role="progressbar" aria-valuemin={0} aria-valuemax={4} aria-valuenow={score}>
        {[0, 1, 2, 3].map((i) => (
          <div
            key={i}
            className={`h-1.5 flex-1 rounded-full transition-colors ${
              i < score ? color : 'bg-gray-200'
            }`}
          />
        ))}
      </div>
      <p className="mt-1 text-xs text-gray-500">{password ? t(labelKey) : ' '}</p>
    </div>
  );
}
