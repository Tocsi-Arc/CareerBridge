import { getStatusVariant } from '../../utils/formatters';

export default function StatusBadge({ status }) {
  const variant = getStatusVariant(status);
  return <span className={`badge badge-${variant}`}>{status}</span>;
}
