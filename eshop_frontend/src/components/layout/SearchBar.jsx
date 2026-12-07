import { useState } from 'react'
import { useNavigate } from 'react-router'

export default function SearchBar() {
  const [query, setQuery] = useState('')
  const navigate = useNavigate()

  function handleSubmit(event) {
    event.preventDefault()               
    const trimmed = query.trim()
    if (!trimmed) return
    navigate(`/search?q=${encodeURIComponent(trimmed)}`)
  }

  return (
    <form role="search" onSubmit={handleSubmit}>
      <div className="input-group search-group">
        <span className="input-group-text bg-body border-end-0">
          <i className="bi bi-search" aria-hidden="true"></i>
        </span>
        <input
          type="search"
          className="form-control border-start-0"
          placeholder="Search products"
          aria-label="Search products"
          value={query}
          onChange={e => setQuery(e.target.value)}
        />
      </div>
    </form>
  )
}

