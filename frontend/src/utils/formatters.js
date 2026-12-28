export const EMPLOYMENT_TYPES = [
  { value: 'FULL_TIME', label: 'Full Time' },
  { value: 'PART_TIME', label: 'Part Time' },
  { value: 'CONTRACT', label: 'Contract' },
  { value: 'INTERNSHIP', label: 'Internship' },
  { value: 'REMOTE', label: 'Remote' },
];

export const APPLICATION_STATUSES = [
  'APPLIED',
  'REVIEWING',
  'INTERVIEW',
  'OFFERED',
  'REJECTED',
];

export function formatEmploymentType(type) {
  const match = EMPLOYMENT_TYPES.find((item) => item.value === type);
  return match ? match.label : type;
}

export function formatDate(dateString) {
  if (!dateString) return '—';
  const parsed = new Date(dateString);
  if (Number.isNaN(parsed.getTime())) return dateString;
  return parsed.toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  });
}

export function getStatusVariant(status) {
  switch (status) {
    case 'APPLIED':
      return 'primary';
    case 'REVIEWING':
      return 'info';
    case 'INTERVIEW':
      return 'warning';
    case 'OFFERED':
      return 'success';
    case 'REJECTED':
      return 'danger';
    default:
      return 'neutral';
  }
}
