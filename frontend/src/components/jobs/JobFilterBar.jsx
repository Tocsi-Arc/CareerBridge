import { useState } from 'react';
import { EMPLOYMENT_TYPES } from '../../utils/formatters';

export default function JobFilterBar({ initialFilters, onApply }) {
  const [keyword, setKeyword] = useState(initialFilters.keyword || '');
  const [location, setLocation] = useState(initialFilters.location || '');
  const [type, setType] = useState(initialFilters.type || '');

  const handleSubmit = (event) => {
    event.preventDefault();
    onApply({ keyword, location, type });
  };

  const handleReset = () => {
    setKeyword('');
    setLocation('');
    setType('');
    onApply({ keyword: '', location: '', type: '' });
  };

  return (
    <form className="card filter-bar" onSubmit={handleSubmit}>
      <div className="form-group">
        <label className="form-label" htmlFor="filter-keyword">
          Keyword
        </label>
        <input
          id="filter-keyword"
          className="form-input"
          type="text"
          placeholder="Title, skill, or company..."
          value={keyword}
          onChange={(e) => setKeyword(e.target.value)}
        />
      </div>

      <div className="form-group">
        <label className="form-label" htmlFor="filter-location">
          Location
        </label>
        <input
          id="filter-location"
          className="form-input"
          type="text"
          placeholder="City or Remote"
          value={location}
          onChange={(e) => setLocation(e.target.value)}
        />
      </div>

      <div className="form-group">
        <label className="form-label" htmlFor="filter-type">
          Job Type
        </label>
        <select
          id="filter-type"
          className="form-select"
          value={type}
          onChange={(e) => setType(e.target.value)}
        >
          <option value="">All Types</option>
          {EMPLOYMENT_TYPES.map((item) => (
            <option key={item.value} value={item.value}>
              {item.label}
            </option>
          ))}
        </select>
      </div>

      <div style={{ display: 'flex', gap: '0.5rem' }}>
        <button type="submit" className="btn btn-primary">
          Search
        </button>
        <button type="button" className="btn btn-secondary" onClick={handleReset}>
          Reset
        </button>
      </div>
    </form>
  );
}
