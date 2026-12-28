export function validateApplicationForm(values) {
  const errors = {};
  if (!values.applicantName?.trim()) {
    errors.applicantName = 'Full name is required.';
  }
  if (!values.applicantEmail?.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(values.applicantEmail)) {
    errors.applicantEmail = 'Please enter a valid email address.';
  }
  if (!values.coverLetter?.trim() || values.coverLetter.trim().length < 20) {
    errors.coverLetter = 'Cover letter must be at least 20 characters.';
  }
  return errors;
}

export function validateJobForm(values) {
  const errors = {};
  if (!values.title?.trim()) errors.title = 'Job title is required.';
  if (!values.company?.trim()) errors.company = 'Company name is required.';
  if (!values.location?.trim()) errors.location = 'Location is required.';
  if (!values.employmentType) errors.employmentType = 'Employment type is required.';
  if (!values.description?.trim()) errors.description = 'Description is required.';
  return errors;
}
