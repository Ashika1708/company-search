import { Download, SearchX, AlertCircle, LoaderCircle, FileSearch } from 'lucide-react'
import CompanyCard from './CompanyCard'

export default function ResultsPanel({ initial = false, data, loading, error, query, hasFilters, onExport, exporting, onClearFilters }) {
  if (initial) return <div className="state-panel initial-panel" role="status"><span className="empty-icon"><FileSearch size={25} /></span><strong>Your search starts here</strong><span>Enter a company name, former name or company number above to view matching records. Try one of the example searches to get started.</span></div>
  if (loading) return <div className="state-panel loading-panel" role="status" aria-live="polite" aria-busy="true"><LoaderCircle className="spin" size={26} /><strong>Searching company records</strong><span>Checking registered names, former names and identifiers...</span></div>
  if (error) {
    const isInputError = error.includes('200 characters')
    return <div className="state-panel error-panel" role="alert" aria-live="assertive"><AlertCircle size={26} /><strong>{isInputError ? 'Search input needs attention' : 'Company search service is temporarily unavailable'}</strong><span>{isInputError ? error : 'Please try again in a moment. If the problem continues, check that the Java backend is running.'}</span></div>
  }
  const items = data?.items || []
  if (items.length === 0) return <div className="state-panel empty-panel" role="status" aria-live="polite"><span className="empty-icon"><SearchX size={25} /></span><strong>No companies found.</strong><span>{hasFilters ? 'The selected filters may be too restrictive. Clear them to broaden your search.' : 'Try another search to find a matching company record.'}</span><ul><li>Check the spelling.</li><li>Try a shorter company name.</li><li>Search using a former name.</li><li>Try the company number.</li><li>Remove active filters.</li></ul>{hasFilters && <button type="button" className="empty-clear-button" onClick={onClearFilters}>Clear filters</button>}</div>
  return (
    <div className="results-content" aria-live="polite" aria-busy="false" aria-relevant="additions text">
      <div className="results-toolbar"><div className="result-count"><strong>{Number(data.totalRecords).toLocaleString('en-IN')}</strong> matching {data.totalRecords === 1 ? 'company' : 'companies'}<span> · Page {data.page + 1} of {Math.max(data.totalPages, 1)}</span></div>
        <button type="button" className="export-button" onClick={onExport} disabled={exporting}><Download size={16} />{exporting ? 'Preparing...' : 'Export results'}</button>
      </div>
      <div className="company-list">{items.map((item) => <CompanyCard key={item.company?.id || item.id} result={item} />)}</div>
    </div>
  )
}
