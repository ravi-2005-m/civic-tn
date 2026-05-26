export default function SkeletonLine({ className = '' }) {
  return (
    <div
      role="status"
      aria-label="Loading"
      className={`h-3 animate-pulse rounded bg-gray-200 ${className || 'w-full'}`}
    />
  );
}
