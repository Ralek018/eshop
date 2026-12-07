import { useForm } from 'react-hook-form'
import { showServerErrors } from '../../utils/formErrors.js'
import { ADDRESS_LABELS } from '../../utils/labels.js'

const EMPTY = {
  label: 'HOME', firstName: '', lastName: '', phoneNumber: '',
  addressLine: '', city: '', postalCode: '', country: '', defaultAddress: false,
}

export default function AddressForm({ address, onSave, onCancel }) {
  const isNew = !address
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm({
    defaultValues: address ?? EMPTY,
  })

  async function onSubmit(values) {
    try {
      await onSave(values)
    } catch (error) {
      showServerErrors(error, setError)
    }
  }

  function input(name, label, rules, { col = 'col-md-6', ...props } = {}) {
    return (
      <div className={col}>
        <label htmlFor={`address-${name}`} className="form-label">{label}</label>
        <input
          id={`address-${name}`} type="text"
          className={`form-control ${errors[name] ? 'is-invalid' : ''}`}
          {...props}
          {...register(name, { required: 'Required', ...rules })}
        />
        <div className="invalid-feedback">{errors[name]?.message}</div>
      </div>
    )
  }

  return (
    <form onSubmit={handleSubmit(onSubmit)} noValidate>
      {errors.root && <div className="alert alert-danger">{errors.root.message}</div>}

      <div className="row g-3">
        <div className="col-md-4">
          <label htmlFor="address-label" className="form-label">Type</label>
          <select id="address-label" className="form-select" {...register('label')}>
            {Object.entries(ADDRESS_LABELS).map(([value, text]) => (
              <option key={value} value={value}>{text}</option>
            ))}
          </select>
        </div>
        <div className="col-md-8" />

        {input('firstName', 'First name', { maxLength: { value: 70, message: 'Too long' } }, { autoComplete: 'given-name' })}
        {input('lastName', 'Last name', { maxLength: { value: 70, message: 'Too long' } }, { autoComplete: 'family-name' })}
        {input('addressLine', 'Street and number', { maxLength: { value: 255, message: 'Too long' } },
          { col: 'col-12', autoComplete: 'street-address' })}
        {input('city', 'City', { maxLength: { value: 100, message: 'Too long' } }, { autoComplete: 'address-level2' })}
        {input('postalCode', 'Postal code', {
          minLength: { value: 3, message: 'At least 3 characters' },
          maxLength: { value: 20, message: 'Too long' },
        }, { autoComplete: 'postal-code' })}
        {input('country', 'Country', { maxLength: { value: 100, message: 'Too long' } }, { autoComplete: 'country-name' })}
        {input('phoneNumber', 'Phone', {
          pattern: { value: /^\+?[0-9]{7,15}$/, message: 'Digits only, e.g. +381601234567' },
        }, { type: 'tel', autoComplete: 'tel' })}

        {isNew && (
          <div className="col-12 form-check ms-2">
            <input id="address-default" type="checkbox" className="form-check-input" {...register('defaultAddress')} />
            <label htmlFor="address-default" className="form-check-label">Use as my default address</label>
          </div>
        )}
      </div>

      <div className="d-flex gap-2 mt-4">
        <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
          {isSubmitting ? 'Saving…' : 'Save address'}
        </button>
        {onCancel && (
          <button type="button" className="btn btn-outline-secondary" onClick={onCancel}>Cancel</button>
        )}
      </div>
    </form>
  )
}
