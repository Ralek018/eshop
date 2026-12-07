import { useCallback, useState } from 'react'
import { useForm } from 'react-hook-form'
import { Link, useNavigate, useParams } from 'react-router'
import { useFetch } from '../../hooks/useFetch.js'
import { getCategories } from '../../api/catalogApi.js'
import {
  getAdminProduct, createProduct, updateProduct, changePrice, addStock, getSpecificationDefinitions,
} from '../../api/adminApi.js'
import { formatSpecLabel } from '../../utils/specifications.js'
import { formatPrice } from '../../utils/format.js'
import Loading from '../../components/common/Loading.jsx'
import ErrorAlert from '../../components/common/ErrorAlert.jsx'

const PLACEHOLDER_IMAGE = 'http://localhost:8080/images/product-placeholder.svg'

function buildSpecifications(specValues = {}, definitions = []) {
  const result = {}
  for (const definition of definitions) {
    const value = specValues[definition.key]
    if (definition.kind === 'BOOLEAN') {
      result[definition.key] = Boolean(value)
    } else if (value !== undefined && value !== null && String(value).trim() !== '') {
      result[definition.key] = definition.kind === 'NUMBER' ? Number(value) : String(value).trim()
    }
  }
  return result
}

function showServerErrors(error, setError) {
  const problem = error.response?.data
  if (problem?.errors) {
    Object.entries(problem.errors).forEach(([field, message]) => setError(field, { message }))
  }
  setError('root', { message: problem?.detail ?? 'Saving failed. Please try again.' })
}

export default function AdminProductFormPage() {
  const { id } = useParams()                
  const isEdit = id !== undefined
  const navigate = useNavigate()

  const categories = useFetch(getCategories)
  const fetchProduct = useCallback(
    signal => (isEdit ? getAdminProduct(id, signal) : Promise.resolve(null)),
    [id, isEdit],
  )
  const product = useFetch(fetchProduct)

  if (categories.loading || product.loading) return <Loading />
  if (categories.error || product.error) return <ErrorAlert error={categories.error ?? product.error} />

  const leafCategories = categories.data
    .filter(c => !categories.data.some(other => other.parentId === c.id))
    .sort((a, b) => a.name.localeCompare(b.name))

  return (
    <section>
      <Link to="/admin/products" className="d-inline-block mb-3">← Back to products</Link>
      <h1 className="h3 mb-4">{isEdit ? `Edit: ${product.data.name}` : 'New product'}</h1>

      <div className="row g-4">
        <div className="col-lg-8">
          <ProductForm
            product={product.data}
            categories={leafCategories}
            onSaved={() => navigate('/admin/products')}
          />
        </div>

        {isEdit && (
          <div className="col-lg-4">
            <PriceAndStock product={product.data} onChanged={product.reload} />
          </div>
        )}
      </div>
    </section>
  )
}

function ProductForm({ product, categories, onSaved }) {
  const isEdit = product !== null
  const { register, handleSubmit, watch, setError, formState: { errors, isSubmitting } } = useForm({
    defaultValues: isEdit
      ? {
          name: product.name,
          manufacturer: product.manufacturer,
          categoryId: String(product.categoryId),
          description: product.description ?? '',
          imageUrl: product.imageUrl ?? '',
          specs: product.specifications ?? {},
        }
      : {
          name: '', manufacturer: '', categoryId: '', price: '', stockQuantity: 0,
          description: '', imageUrl: PLACEHOLDER_IMAGE, specs: {},
        },
  })

  const categoryId = watch('categoryId')
  const fetchDefinitions = useCallback(
    signal => (categoryId ? getSpecificationDefinitions(categoryId, signal) : Promise.resolve([])),
    [categoryId],
  )
  const definitions = useFetch(fetchDefinitions)

  async function onSubmit(values) {
    const payload = {
      name: values.name,
      manufacturer: values.manufacturer,
      categoryId: Number(values.categoryId),
      description: values.description || null,
      imageUrl: values.imageUrl || null,
      specifications: buildSpecifications(values.specs, definitions.data ?? []),
    }

    try {
      if (isEdit) {
        await updateProduct(product.id, payload)
      } else {
        await createProduct({ ...payload, price: Number(values.price), stockQuantity: Number(values.stockQuantity) })
      }
      onSaved()
    } catch (error) {
      showServerErrors(error, setError)
    }
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate>
      {errors.root && <div className="alert alert-danger">{errors.root.message}</div>}

      <div className="row g-3">
        <div className="col-md-6">
          <label htmlFor="name" className="form-label">Name</label>
          <input id="name" className={`form-control ${errors.name ? 'is-invalid' : ''}`}
            {...register('name', { required: 'Name is required' })} />
          <div className="invalid-feedback">{errors.name?.message}</div>
        </div>

        <div className="col-md-6">
          <label htmlFor="manufacturer" className="form-label">Manufacturer</label>
          <input id="manufacturer" className={`form-control ${errors.manufacturer ? 'is-invalid' : ''}`}
            {...register('manufacturer', { required: 'Manufacturer is required' })} />
          <div className="invalid-feedback">{errors.manufacturer?.message}</div>
        </div>

        <div className="col-md-6">
          <label htmlFor="categoryId" className="form-label">Category</label>
          <select id="categoryId" className={`form-select ${errors.categoryId ? 'is-invalid' : ''}`}
            {...register('categoryId', { required: 'Pick a category' })}>
            <option value="">Choose a category…</option>
            {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <div className="invalid-feedback">{errors.categoryId?.message}</div>
        </div>

        {!isEdit && (
          <>
            <div className="col-md-3">
              <label htmlFor="price" className="form-label">Price (€)</label>
              <input id="price" type="number" min="0.01" step="0.01"
                className={`form-control ${errors.price ? 'is-invalid' : ''}`}
                {...register('price', {
                  required: 'Price is required',
                  min: { value: 0.01, message: 'Must be above 0' },
                })} />
              <div className="invalid-feedback">{errors.price?.message}</div>
            </div>

            <div className="col-md-3">
              <label htmlFor="stockQuantity" className="form-label">Stock</label>
              <input id="stockQuantity" type="number" min="0" step="1"
                className={`form-control ${errors.stockQuantity ? 'is-invalid' : ''}`}
                {...register('stockQuantity', {
                  required: 'Stock is required',
                  min: { value: 0, message: 'Cannot be negative' },
                })} />
              <div className="invalid-feedback">{errors.stockQuantity?.message}</div>
            </div>
          </>
        )}

        <div className="col-12">
          <label htmlFor="description" className="form-label">Description</label>
          <textarea id="description" rows="3" className="form-control" {...register('description')} />
        </div>

        <div className="col-12">
          <label htmlFor="imageUrl" className="form-label">Image URL</label>
          <input id="imageUrl" className="form-control" {...register('imageUrl')} />
        </div>
      </div>

      <h2 className="h5 mt-4 mb-3">Specifications</h2>
      {!categoryId && <p className="text-muted small">Pick a category to see its specifications.</p>}
      {definitions.loading && <Loading />}
      {definitions.error && <ErrorAlert error={definitions.error} />}
      {categoryId && definitions.data?.length === 0 && (
        <p className="text-muted small">This category has no specifications.</p>
      )}

      <div className="row g-3">
        {(definitions.data ?? []).map(definition => (
          <SpecField key={definition.key} definition={definition} register={register} />
        ))}
      </div>

      <button type="submit" className="btn btn-primary mt-4" disabled={isSubmitting}>
        {isSubmitting ? 'Saving…' : isEdit ? 'Save changes' : 'Create product'}
      </button>
    </form>
  )
}

function SpecField({ definition, register }) {
  const id = `spec-${definition.key}`
  const label = formatSpecLabel(definition.key)

  if (definition.kind === 'BOOLEAN') {
    return (
      <div className="col-md-6 d-flex align-items-end">
        <div className="form-check">
          <input id={id} type="checkbox" className="form-check-input" {...register(`specs.${definition.key}`)} />
          <label htmlFor={id} className="form-check-label">{label}</label>
        </div>
      </div>
    )
  }

  return (
    <div className="col-md-6">
      <label htmlFor={id} className="form-label">
        {label} {definition.unit && <span className="text-muted">({definition.unit})</span>}
      </label>
      <input
        id={id}
        type={definition.kind === 'NUMBER' ? 'number' : 'text'}
        step="any"
        className="form-control"
        {...register(`specs.${definition.key}`)}
      />
    </div>
  )
}

function PriceAndStock({ product, onChanged }) {
  const [price, setPrice] = useState(String(product.price))
  const [quantity, setQuantity] = useState('')
  const [message, setMessage] = useState(null)   

  async function run(action, successText) {
    try {
      await action()
      setMessage({ type: 'success', text: successText })
      onChanged()                                  
    } catch (error) {
      setMessage({ type: 'danger', text: error.response?.data?.detail ?? 'Something went wrong.' })
    }
  }

  function savePrice(event) {
    event.preventDefault()
    run(() => changePrice(product.id, Number(price)), 'Price updated.')
  }

  function saveStock(event) {
    event.preventDefault()
    const amount = Number(quantity)
    run(() => addStock(product.id, amount), `Added ${amount} to stock.`)
    setQuantity('')
  }

  return (
    <div className="card">
      <div className="card-body">
        <h2 className="h6">Price and stock</h2>
        <p className="small text-muted">
          Now: {formatPrice(product.price)} · {product.stockQuantity} in stock
        </p>

        {message && <div className={`alert alert-${message.type} py-2 small`}>{message.text}</div>}

        <form onSubmit={savePrice} className="mb-3">
          <label htmlFor="newPrice" className="form-label small">New price (€)</label>
          <div className="input-group input-group-sm">
            <input id="newPrice" type="number" min="0.01" step="0.01" required className="form-control"
              value={price} onChange={e => setPrice(e.target.value)} />
            <button type="submit" className="btn btn-outline-primary">Save</button>
          </div>
        </form>

        <form onSubmit={saveStock}>
          <label htmlFor="addQuantity" className="form-label small">Add to stock</label>
          <div className="input-group input-group-sm">
            <input id="addQuantity" type="number" min="1" step="1" required className="form-control"
              value={quantity} onChange={e => setQuantity(e.target.value)} />
            <button type="submit" className="btn btn-outline-primary">Add</button>
          </div>
        </form>
      </div>
    </div>
  )
}