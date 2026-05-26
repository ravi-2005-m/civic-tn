export default function Badge({ children, color = 'bg-gray-100 text-gray-800', className = '' }) {
  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${color} ${className}`}
    >
      {children}
    </span>
  );
}
