import { useState } from 'react'
import { useFetch } from '../../hooks/useFetch.js'
import {
  getAddresses, createAddress, updateAddress, makeDefaultAddress, deleteAddress,
} from '../../api/accountApi.js'
import { ADDRESS_LABELS } from '../../utils/labels.js'
import AddressForm from './AddressForm.jsx'
import AddressText from './AddressText.jsx'
import Loading from '../common/Loading.jsx'
import ErrorAlert from '../common/ErrorAlert.jsx'

export default function AddressBook() {
  const { data: addresses, error, loading, reload } = useFetch(getAddresses)
  const [editing, setEditing] = useState(null)
  const [actionError, setActionError] = useState(null)

  if (loading) return <Loading />
  if (error) return <ErrorAlert error={error} />

  async function save(values) {
    if (editing === 'new') await createAddress(values)
    else await updateAddress(editing.id, values)
    setEditing(null)
    reload()
  }

  async function run(action) {
    setActionError(null)
    try {
      await action()
      reload()
    } catch (e) {
      setActionError(e)
    }
  }

  function remove(address) {
    if (window.confirm('Delete this address?')) run(() => deleteAddress(address.id))
  }

  return (
    <section className="mt-5">
      <h2 className="h4 mb-3">My addresses</h2>
      {editing === null && (
        <button type="button" className="btn btn-primary mb-3" onClick={() => setEditing('new')}>
          <i className="bi bi-plus-lg me-1" aria-hidden="true"></i>Add address
        </button>
      )}

      {actionError && <ErrorAlert error={actionError} />}

      {editing !== null && (
        <div className="card mb-4">
          <div className="card-body">
            <h3 className="h5 mb-3">{editing === 'new' ? 'New address' : 'Edit address'}</h3>
            <AddressForm
              key={editing === 'new' ? 'new' : editing.id}
              address={editing === 'new' ? null : editing}
              onSave={save}
              onCancel={() => setEditing(null)}
            />
          </div>
        </div>
      )}

      {addresses.length === 0 && editing === null && (
        <p className="text-muted">You have no saved addresses yet. You can add one here or at checkout.</p>
      )}

      <div className="row g-3">
        {addresses.map(address => (
          <div key={address.id} className="col-md-6 col-lg-4">
            <div className={`card h-100 ${address.defaultAddress ? 'border-primary' : ''}`}>
              <div className="card-body">
                <div className="d-flex justify-content-between mb-2">
                  <span className="badge text-bg-light">{ADDRESS_LABELS[address.label]}</span>
                  {address.defaultAddress && <span className="badge text-bg-primary">Default</span>}
                </div>
                <AddressText address={address} />
              </div>
              <div className="card-footer bg-transparent d-flex gap-2">
                <button type="button" className="btn btn-sm btn-outline-secondary" onClick={() => setEditing(address)}>
                  Edit
                </button>
                {!address.defaultAddress && (
                  <button
                    type="button" className="btn btn-sm btn-outline-secondary"
                    onClick={() => run(() => makeDefaultAddress(address.id))}
                  >
                    Make default
                  </button>
                )}
                <button type="button" className="btn btn-sm btn-outline-danger ms-auto" onClick={() => remove(address)}>
                  Delete
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>
    </section>
  )
}
