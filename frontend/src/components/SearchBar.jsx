import { Search, X, ArrowRight } from 'lucide-react'

const examples = ['Chandika Textiles', 'Everline Foods', 'U63241UP2023PTC100000']

export default function SearchBar({ value, onChange, onSubmit, onExample, queryError }) {
  return (
    <div className="search-block">
      <form className="search-form" onSubmit={onSubmit} role="search">
        <Search className="search-leading" size={21} aria-hidden="true" />
        <label className="sr-only" htmlFor="company-query">Search company name or company number</label>
        <input
          id="company-query"
          value={value}
          onChange={(event) => onChange(event.target.value)}
          placeholder="Search company name, former name or company number..."
          autoComplete="off"
          maxLength={200}
          aria-controls="company-search-results"
          aria-invalid={Boolean(queryError)}
          aria-describedby="search-hint query-error"
        />
        {value && <button type="button" className="clear-search" onClick={() => onChange('')} aria-label="Clear search"><X size={17} /></button>}
        <button className="search-submit" type="submit">Search <ArrowRight size={16} /></button>
      </form>
      <div className="search-meta">
        <span id="search-hint">Search across registered names, former names and company numbers</span>
        <span id="query-error" className="query-error" role="alert">{queryError}</span>
      </div>
      <div className="example-row">
        <span>Try:</span>
        {examples.map((example) => <button type="button" key={example} onClick={() => onExample(example)}>{example}</button>)}
      </div>
    </div>
  )
}
