import { useCallback, useEffect, useMemo, useState } from 'react'
import { ArrowDown, ArrowRight, BadgeCheck, FileSpreadsheet, Search, Sparkles } from 'lucide-react'
import Header from '../components/Header'
import SearchBar from '../components/SearchBar'
import FilterPanel from '../components/FilterPanel'
import ResultsPanel from '../components/ResultsPanel'
import Pagination from '../components/Pagination'
import { downloadCompanies, getFilters, getHealth, searchCompanies } from '../services/companyApi'
import { useDebouncedValue } from '../hooks/useDebouncedValue'

const PAGE_SIZE = 20

export default function CompanySearchPage() {
  const [query, setQuery] = useState('')
  const [state, setState] = useState('')
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [data, setData] = useState(null)
  const [states, setStates] = useState([])
  const [statuses, setStatuses] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [apiStatus, setApiStatus] = useState('checking')
  const [exporting, setExporting] = useState(false)
  const [exportError, setExportError] = useState('')
  const debouncedQuery = useDebouncedValue(query, 300)
  const hasFilters = Boolean(state || status)
  const hasSearched = Boolean(query.trim())
  const waitingForDebounce = hasSearched && query.trim() !== debouncedQuery.trim()
  const queryError = query.length > 200 ? 'Search must be 200 characters or fewer.' : ''

  useEffect(() => {
    const controller = new AbortController()
    Promise.all([getFilters(controller.signal), getHealth(controller.signal)])
      .then(([filterData, health]) => {
        setStates(filterData.states || [])
        setStatuses(filterData.statuses || [])
        setApiStatus(health.status === 'UP' ? 'online' : 'offline')
      })
      .catch((err) => { if (err.name !== 'AbortError') setApiStatus('offline') })
    return () => controller.abort()
  }, [])

  useEffect(() => {
    const searchTerm = debouncedQuery.trim()
    // Keep the landing screen focused: do not request or display the catalogue
    // until the user has entered a non-whitespace search term.
    if (!searchTerm) {
      setData(null)
      setLoading(false)
      setError('')
      return undefined
    }
    if (searchTerm.length > 200) { setLoading(false); setError(''); return undefined }
    const controller = new AbortController()
    setLoading(true)
    setError('')
    searchCompanies({ query: searchTerm, state, status, page, size: PAGE_SIZE }, controller.signal)
      .then(setData)
      .catch((err) => { if (err.name !== 'AbortError') setError(err.message) })
      .finally(() => { if (!controller.signal.aborted) setLoading(false) })
    return () => controller.abort()
  }, [debouncedQuery, state, status, page])

  const handleQueryChange = useCallback((value) => {
    setQuery(value)
    setPage(0)
    if (!value.trim()) { setState(''); setStatus('') }
  }, [])
  const handleStateChange = (value) => { setState(value); setPage(0) }
  const handleStatusChange = (value) => { setStatus(value); setPage(0) }
  const clearFilters = () => { setState(''); setStatus(''); setPage(0) }
  const handleSubmit = (event) => { event.preventDefault(); setPage(0) }
  const handleExport = async () => {
    setExporting(true); setExportError('')
    try { await downloadCompanies({ scope: 'filtered', query: debouncedQuery.trim(), state, status }) }
    catch (err) { setExportError(err.message) }
    finally { setExporting(false) }
  }
  const handleAllExport = async () => {
    setExporting(true); setExportError('')
    try { await downloadCompanies({ scope: 'all' }) }
    catch (err) { setExportError(err.message) }
    finally { setExporting(false) }
  }
  const resultDescription = useMemo(() => query.trim() ? `Results for “${query.trim()}”` : 'Enter a company name or number to begin', [query])

  return <>
    <Header apiStatus={apiStatus} />
    <main id="top">
      <section className="hero-section" id="search">
        <div className="hero-grid">
          <div className="hero-copy">
            <div className="eyebrow"><span className="eyebrow-line" /> COMPANY INTELLIGENCE, SIMPLIFIED</div>
            <h1>Find the right<br /><em>company.</em></h1>
            <p className="hero-description">Search a curated catalogue of company records with confidence. Look up registered names, former names and company numbers in one place.</p>
            <div className="hero-proof"><span><BadgeCheck size={16} /> Fast, focused search</span><span><Sparkles size={15} /> Spelling-tolerant matching</span></div>
          </div>
          <div className="hero-side-note"><div className="note-mark"><Search size={18} /></div><strong>One search.<br />Clearer answers.</strong><span>Built for professionals who need to identify the right company record.</span></div>
        </div>
        <div className="search-area"><SearchBar value={query} onChange={handleQueryChange} onSubmit={handleSubmit} onExample={handleQueryChange} queryError={queryError} /></div>
      </section>

      <section className="workspace-section" aria-labelledby="results-heading">
        <div className="content-wrap">
          <div className="section-intro"><div><div className="section-kicker">COMPANY DIRECTORY</div><h2 id="results-heading">Search results</h2><p>{resultDescription}</p></div>
            {hasSearched && <button type="button" className="all-export-button" onClick={handleAllExport} disabled={exporting}><FileSpreadsheet size={16} /> Download all companies</button>}
          </div>
          {hasSearched && <FilterPanel states={states} statuses={statuses} state={state} status={status} onStateChange={handleStateChange} onStatusChange={handleStatusChange} onClear={clearFilters} hasFilters={hasFilters} />}
          {hasSearched && exportError && <div className="inline-error" role="alert">{exportError}</div>}
          <div id="company-search-results"><ResultsPanel initial={!hasSearched} data={data} loading={loading || waitingForDebounce} error={queryError || error} query={query} hasFilters={hasFilters} onExport={handleExport} exporting={exporting} onClearFilters={clearFilters} /></div>
          {hasSearched && !loading && !waitingForDebounce && !error && data?.items?.length > 0 && <Pagination page={data.page} totalPages={data.totalPages} onPageChange={setPage} />}
        </div>
      </section>
      <section className="about-strip" id="about"><div className="about-inner"><div className="about-icon"><FileSpreadsheet size={20} /></div><div><strong>About this dataset</strong><p>This application uses a fictional sample dataset supplied for this project. It is not official MCA data and is not an authoritative company registry.</p></div><a href="#search">Back to search <ArrowRight size={14} /></a></div></section>
    </main>
    <footer className="site-footer"><span>© 2026 Company Search</span><span>Independent sample-data search tool</span></footer>
  </>
}
