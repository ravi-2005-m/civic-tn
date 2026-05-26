export default function Card({ children, className = '', as: Tag = 'div', ...rest }) {
  return (
    <Tag
      className={`rounded-lg border border-gray-200 bg-white shadow-sm ${className}`}
      {...rest}
    >
      {children}
    </Tag>
  );
}

export function CardHeader({ children, className = '' }) {
  return <div className={`border-b border-gray-100 px-4 py-3 ${className}`}>{children}</div>;
}

export function CardBody({ children, className = '' }) {
  return <div className={`px-4 py-3 ${className}`}>{children}</div>;
}

export function CardFooter({ children, className = '' }) {
  return <div className={`border-t border-gray-100 px-4 py-3 ${className}`}>{children}</div>;
}
