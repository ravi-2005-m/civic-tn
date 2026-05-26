import { AlertCircle, CheckCircle, Info, AlertTriangle } from 'lucide-react';

const VARIANTS = {
  info: { cls: 'bg-blue-50 text-blue-800 border-blue-200', Icon: Info },
  success: { cls: 'bg-emerald-50 text-emerald-800 border-emerald-200', Icon: CheckCircle },
  warning: { cls: 'bg-amber-50 text-amber-800 border-amber-200', Icon: AlertTriangle },
  error: { cls: 'bg-red-50 text-red-800 border-red-200', Icon: AlertCircle },
};

export default function Alert({ variant = 'info', children, className = '', title }) {
  const { cls, Icon } = VARIANTS[variant] ?? VARIANTS.info;
  return (
    <div role="alert" className={`flex gap-3 rounded-md border px-4 py-3 text-sm ${cls} ${className}`}>
      <Icon className="mt-0.5 h-4 w-4 flex-shrink-0" />
      <div>
        {title && <p className="font-semibold">{title}</p>}
        <div>{children}</div>
      </div>
    </div>
  );
}
