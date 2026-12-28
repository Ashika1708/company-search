import { Building2, ChevronDown, ShieldCheck } from 'lucide-react'

export default function Header({ apiStatus }) {
  return (
    <header className="site-header">
      <div className="header-inner">
        <a className="brand" href="#top" aria-label="Company Search home">
          <span className="brand-mark"><Building2 size={20} strokeWidth={2.1} /></span>
          <span className="brand-name">company<span>search</span></span>
        </a>
        <nav className="main-nav" aria-label="Main navigation">
          <a className="nav-link active" href="#search">Company search</a>
          <a className="nav-link" href="#about">About the data</a>
        </nav>
        <div className="header-right">
          <span role="status" aria-live="polite" className={`service-indicator ${apiStatus === 'online' ? 'online' : apiStatus === 'offline' ? 'offline' : ''}`}>
            <span className="service-dot" /> {apiStatus === 'online' ? 'Service online' : apiStatus === 'offline' ? 'Service unavailable' : 'Checking service'}
          </span>
          <span className="header-divider" />
          <span className="secure-label"><ShieldCheck size={15} /> Public catalogue</span>
          <ChevronDown className="header-chevron" size={15} />
        </div>
      </div>
    </header>
  )
}
