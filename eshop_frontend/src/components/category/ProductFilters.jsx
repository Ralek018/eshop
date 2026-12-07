import { formatSpecLabel } from '../../utils/specifications.js'

function CheckboxGroup({ title, name, options, searchParams, onToggle }) {
  const selected = searchParams.getAll(name)   

  return (
    <div className="mb-4">
      <h3 className="h6">{title}</h3>
      <div className="filter-group">
        {options.map(option => (
          <label key={option.value} className="form-check d-block">
            <input
              type="checkbox"
              className="form-check-input"
              checked={selected.includes(option.value)}
              onChange={() => onToggle(name, option.value)}
            />
            <span className="form-check-label">{option.label}</span>
          </label>
        ))}
      </div>
    </div>
  )
}

function specValueLabel(spec, value) {
  if (spec.kind === 'BOOLEAN') return value === 'true' ? 'Yes' : 'No'
  return spec.unit ? `${value} ${spec.unit}` : value
}

function PriceRange({ searchParams, onApply }) {
  const min = searchParams.get('minPrice') ?? ''
  const max = searchParams.get('maxPrice') ?? ''

  function handleSubmit(event) {
    event.preventDefault()                    
    const form = new FormData(event.target)   
    onApply(form.get('minPrice'), form.get('maxPrice'))
  }

  return (
    <form key={`${min}-${max}`} onSubmit={handleSubmit} className="mb-4">
      <h3 className="h6">Price (€)</h3>
      <div className="d-flex gap-2 mb-2">
        <input
          type="number" name="minPrice" min="0" step="any" placeholder="Min"
          defaultValue={min} className="form-control form-control-sm" aria-label="Minimum price"
        />
        <input
          type="number" name="maxPrice" min="0" step="any" placeholder="Max"
          defaultValue={max} className="form-control form-control-sm" aria-label="Maximum price"
        />
      </div>
      <button type="submit" className="btn btn-outline-primary btn-sm w-100">Apply</button>
    </form>
  )
}

export default function ProductFilters({ filters, searchParams, onToggle, onPriceChange, onClear }) {
  return (
    <aside>
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h2 className="h5 mb-0">Filters</h2>
        <button type="button" className="btn btn-link btn-sm p-0" onClick={onClear}>
          Clear all
        </button>
      </div>

      <label className="form-check d-block mb-4">
        <input
          type="checkbox"
          className="form-check-input"
          checked={searchParams.get('inStock') === 'true'}
          onChange={() => onToggle('inStock', 'true')}
        />
        <span className="form-check-label">In stock only</span>
      </label>

      <PriceRange searchParams={searchParams} onApply={onPriceChange} />

      <CheckboxGroup
        title="Manufacturer"
        name="brand"
        options={filters.manufacturers.map(m => ({ value: m, label: m }))}
        searchParams={searchParams}
        onToggle={onToggle}
      />

      {filters.specs.map(spec => (
        <CheckboxGroup
          key={spec.key}
          title={formatSpecLabel(spec.key)}
          name={`spec.${spec.key}`}
          options={spec.values.map(value => ({ value, label: specValueLabel(spec, value) }))}
          searchParams={searchParams}
          onToggle={onToggle}
        />
      ))}
    </aside>
  )
}