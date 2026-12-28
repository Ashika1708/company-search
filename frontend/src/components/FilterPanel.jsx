import { ListFilter, RotateCcw, MapPin, Activity } from 'lucide-react'

export default function FilterPanel({ states, statuses, state, status, onStateChange, onStatusChange, onClear, hasFilters }) {
  return (
    <section className="filter-panel" aria-label="Filter companies">
      <div className="filter-heading"><span className="filter-icon"><ListFilter size={17} /></span><div><strong>Refine your search</strong><small>Narrow results by company details</small></div></div>
      <div className="filter-controls">
        <label className="filter-field"><span><MapPin size={14} /> State</span>
          <select value={state} onChange={(event) => onStateChange(event.target.value)} aria-label="Filter by state">
            <option value="">All states</option>
            {states.map((item) => <option value={item} key={item}>{item}</option>)}
          </select>
        </label>
        <label className="filter-field"><span><Activity size={14} /> Company status</span>
          <select value={status} onChange={(event) => onStatusChange(event.target.value)} aria-label="Filter by company status">
            <option value="">All statuses</option>
            {statuses.map((item) => <option value={item} key={item}>{item}</option>)}
          </select>
        </label>
        <button type="button" className="clear-filters" onClick={onClear} disabled={!hasFilters}><RotateCcw size={15} /> Clear filters</button>
      </div>
    </section>
  )
}
