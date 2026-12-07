import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useAuth } from '../../context/AuthContext.jsx'
import { changeEmail, changePassword } from '../../api/accountApi.js'
import { showServerErrors } from '../../utils/formErrors.js'
import AddressBook from '../../components/account/AddressBook.jsx'

export default function ProfilePage() {
  const { user } = useAuth()

  return (
    <section>
      <h1 className="h3 mb-1">My profile</h1>
      <p className="text-muted mb-4">{user.role === 'ROLE_ADMIN' ? 'Admin account' : 'Customer account'}</p>

      <div className="row g-4">
        <div className="col-lg-6"><EmailForm /></div>
        <div className="col-lg-6"><PasswordForm /></div>
      </div>

      {user.role === 'ROLE_USER' && <AddressBook />}
    </section>
  )
}

function EmailForm() {
  const { user, updateUser } = useAuth()
  const [saved, setSaved] = useState(false)
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm({
    defaultValues: { email: user.email },
  })

  async function onSubmit({ email }) {
    setSaved(false)
    try {
      updateUser(await changeEmail(email))
      setSaved(true)
    } catch (error) {
      if (error.response?.status === 409) {
        setError('email', { message: error.response.data.detail })
      } else {
        showServerErrors(error, setError)
      }
    }
  }

  return (
    <div className="card h-100">
      <div className="card-body">
        <h2 className="h5 mb-3">Email</h2>
        {errors.root && <div className="alert alert-danger">{errors.root.message}</div>}
        {saved && <div className="alert alert-success">Email updated.</div>}

        <form onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="mb-3">
            <label htmlFor="profile-email" className="form-label">Email</label>
            <input
              id="profile-email" type="email" autoComplete="email"
              className={`form-control ${errors.email ? 'is-invalid' : ''}`}
              {...register('email', {
                required: 'Email is required',
                pattern: { value: /^\S+@\S+\.\S+$/, message: 'Enter a valid email' },
              })}
            />
            <div className="invalid-feedback">{errors.email?.message}</div>
          </div>
          <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
            {isSubmitting ? 'Saving…' : 'Change email'}
          </button>
        </form>
      </div>
    </div>
  )
}

function PasswordForm() {
  const [saved, setSaved] = useState(false)
  const { register, handleSubmit, setError, reset, getValues, formState: { errors, isSubmitting } } = useForm()

  async function onSubmit({ currentPassword, newPassword }) {
    setSaved(false)
    try {
      await changePassword(currentPassword, newPassword)
      reset()
      setSaved(true)
    } catch (error) {
      const problem = error.response?.data
      if (error.response?.status === 400 && !problem?.errors) {
        setError('currentPassword', { message: problem?.detail ?? 'Current password is wrong' })
      } else {
        showServerErrors(error, setError)
      }
    }
  }

  return (
    <div className="card h-100">
      <div className="card-body">
        <h2 className="h5 mb-3">Password</h2>
        {errors.root && <div className="alert alert-danger">{errors.root.message}</div>}
        {saved && <div className="alert alert-success">Password changed.</div>}

        <form onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="mb-3">
            <label htmlFor="current-password" className="form-label">Current password</label>
            <input
              id="current-password" type="password" autoComplete="current-password"
              className={`form-control ${errors.currentPassword ? 'is-invalid' : ''}`}
              {...register('currentPassword', { required: 'Enter your current password' })}
            />
            <div className="invalid-feedback">{errors.currentPassword?.message}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="new-password" className="form-label">New password</label>
            <input
              id="new-password" type="password" autoComplete="new-password"
              className={`form-control ${errors.newPassword ? 'is-invalid' : ''}`}
              {...register('newPassword', {
                required: 'Enter a new password',
                minLength: { value: 6, message: 'At least 6 characters' },
              })}
            />
            <div className="invalid-feedback">{errors.newPassword?.message}</div>
          </div>
          <div className="mb-3">
            <label htmlFor="confirm-password" className="form-label">Repeat new password</label>
            <input
              id="confirm-password" type="password" autoComplete="new-password"
              className={`form-control ${errors.confirmPassword ? 'is-invalid' : ''}`}
              {...register('confirmPassword', {
                required: 'Please repeat the new password',
                validate: value => value === getValues('newPassword') || 'Passwords do not match',
              })}
            />
            <div className="invalid-feedback">{errors.confirmPassword?.message}</div>
          </div>
          <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
            {isSubmitting ? 'Saving…' : 'Change password'}
          </button>
        </form>
      </div>
    </div>
  )
}
