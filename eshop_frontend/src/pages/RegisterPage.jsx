import { useForm } from 'react-hook-form'
import { Link, Navigate } from 'react-router'
import { useAuth } from '../context/AuthContext.jsx'

export default function RegisterPage() {
  const { user, registerAccount } = useAuth()
  const { register, handleSubmit, setError, getValues, formState: { errors, isSubmitting } } = useForm()

  if (user) return <Navigate to="/" replace />

  async function onSubmit({ email, password }) {
    try {
      await registerAccount({ email, password })
    } catch (error) {
      const problem = error.response?.data
      if (error.response?.status === 409) {
        setError('email', { message: problem.detail })      
      } else if (problem?.errors) {
        Object.entries(problem.errors).forEach(([field, message]) => setError(field, { message }))
      } else {
        setError('root', { message: problem?.detail ?? 'Registration failed. Please try again.' })
      }
    }
  }

  return (
    <div className="row justify-content-center">
      <div className="col-sm-10 col-md-6 col-lg-4">
        <h1 className="h3 mb-4">Create an account</h1>

        {errors.root && <div className="alert alert-danger">{errors.root.message}</div>}

        <form onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="mb-3">
            <label htmlFor="email" className="form-label">Email</label>
            <input
              id="email" type="email" autoComplete="email"
              className={`form-control ${errors.email ? 'is-invalid' : ''}`}
              {...register('email', {
                required: 'Email is required',
                pattern: { value: /^\S+@\S+\.\S+$/, message: 'Enter a valid email' },
              })}
            />
            <div className="invalid-feedback">{errors.email?.message}</div>
          </div>

          <div className="mb-3">
            <label htmlFor="password" className="form-label">Password</label>
            <input
              id="password" type="password" autoComplete="new-password"
              className={`form-control ${errors.password ? 'is-invalid' : ''}`}
              {...register('password', {
                required: 'Password is required',
                minLength: { value: 6, message: 'At least 6 characters' },   
              })}
            />
            <div className="invalid-feedback">{errors.password?.message}</div>
          </div>

          <div className="mb-4">
            <label htmlFor="confirmPassword" className="form-label">Confirm password</label>
            <input
              id="confirmPassword" type="password" autoComplete="new-password"
              className={`form-control ${errors.confirmPassword ? 'is-invalid' : ''}`}
              {...register('confirmPassword', {
                required: 'Please repeat the password',
                validate: value => value === getValues('password') || 'Passwords do not match',
              })}
            />
            <div className="invalid-feedback">{errors.confirmPassword?.message}</div>
          </div>

          <button type="submit" className="btn btn-primary w-100" disabled={isSubmitting}>
            {isSubmitting ? 'Creating account…' : 'Register'}
          </button>
        </form>

        <p className="text-muted text-center mt-3">
          Already have an account? <Link to="/login">Log in</Link>
        </p>
      </div>
    </div>
  )
}