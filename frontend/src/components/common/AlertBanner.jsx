export default function AlertBanner({ type = 'info', message }) {
  if (!message) return null;
  const className =
    type === 'error'
      ? 'alert alert-error'
      : type === 'success'
        ? 'alert alert-success'
        : 'alert alert-info';

  return (
    <div className={className} role={type === 'error' ? 'alert' : 'status'}>
      {message}
    </div>
  );
}
