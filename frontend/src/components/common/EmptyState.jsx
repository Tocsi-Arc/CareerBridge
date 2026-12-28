export default function EmptyState({ title, description, action }) {
  return (
    <div className="card" style={{ textAlign: 'center', padding: '2.25rem 1.25rem' }}>
      <h3 style={{ margin: '0 0 0.4rem' }}>{title}</h3>
      {description && (
        <p style={{ margin: '0 0 1rem', color: 'var(--color-text-muted)' }}>{description}</p>
      )}
      {action}
    </div>
  );
}
