import { APPLICATION_STATUSES } from '../../utils/formatters';

export default function StatusSelect({ value, disabled, onChange }) {
  return (
    <select
      className="form-select"
      value={value}
      disabled={disabled}
      onChange={(e) => onChange(e.target.value)}
      aria-label="Application status"
      style={{ minWidth: '140px' }}
    >
      {APPLICATION_STATUSES.map((status) => (
        <option key={status} value={status}>
          {status}
        </option>
      ))}
    </select>
  );
}
