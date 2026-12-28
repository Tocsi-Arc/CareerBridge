export default function Loader({ label = 'Loading...' }) {
  return (
    <div className="card" style={{ textAlign: 'center', color: 'var(--color-text-muted)' }}>
      {label}
    </div>
  );
}
