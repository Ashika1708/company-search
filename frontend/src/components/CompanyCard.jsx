import { useState } from 'react'
import { Building2, Copy, Check, MapPin, CalendarDays, Wallet, Hash, ArrowUpRight } from 'lucide-react'
import { formatCapital, formatDate, matchLabel } from '../utils/formatters'

function CopyNumber({ value }) {
  const [copied, setCopied] = useState(false)
  async function copy() {
    try {
      await navigator.clipboard.writeText(value)
      setCopied(true)
      window.setTimeout(() => setCopied(false), 1500)
    } catch { setCopied(false) }
  }
  return <button className="copy-number" type="button" onClick={copy} aria-label={`Copy company number ${value}`} title="Copy company number">{copied ? <Check size={14} /> : <Copy size={14} />}{copied ? 'Copied' : 'Copy'}</button>
}

export default function CompanyCard({ result }) {
  const company = result.company || result
  const statusClass = (company.status || '').toLowerCase().replace(/[^a-z]+/g, '-')
  return (
    <article className="company-card">
      <div className="company-card-top">
        <div className="company-avatar"><Building2 size={20} /></div>
        <div className="company-main">
          <div className="company-title-line"><h3>{company.companyName}</h3><span className={`status-pill ${statusClass}`}>{company.status}</span></div>
          {company.previousNames?.length > 0 && <p className="former-name">Formerly known as <strong>{company.previousNames.join(', ')}</strong></p>}
          <div className="company-number-line"><span className="number-label"><Hash size={13} /> Company number</span><code>{company.companyNumber}</code><CopyNumber value={company.companyNumber} /></div>
        </div>
        {result.matchType && result.matchType !== 'BROWSE' && <span className="match-badge"><span />{matchLabel(result.matchType, result.matchedField)}</span>}
      </div>
      <div className="company-details">
        <div className="detail-item"><MapPin size={15} /><span><small>State</small><strong>{company.state}</strong></span></div>
        <div className="detail-item"><CalendarDays size={15} /><span><small>Incorporated</small><strong>{formatDate(company.incorporationDate)}</strong></span></div>
        <div className="detail-item"><Wallet size={15} /><span><small>Paid-up capital</small><strong>{formatCapital(company.paidUpCapitalInr)}</strong></span></div>
      </div>
      <div className="company-card-footer"><span>Sample dataset record</span><span className="record-id">Record details <ArrowUpRight size={13} /></span></div>
    </article>
  )
}
