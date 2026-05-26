export default function SkeletonCard({ className = '' }) {
  return (
    <div
      role="status"
      aria-label="Loading"
      className={`animate-pulse rounded-md bg-gray-200 ${className || 'h-32'}`}
    />
  );
}
