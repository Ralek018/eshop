import { useForm } from 'react-hook-form'
import { Link, Navigate } from 'react-router'
import { useAuth } from '../context/AuthContext.jsx'

export default function LoginPage() {
  const { user, login } = useAuth()
  const { register, handleSubmit, setError, formState: { errors, isSubmitting } } = useForm()

  if (user) return <Navigate to="/" replace />

  async function onSubmit(values) {
    try {
      await login(values)
    } catch (error) {
      setError('root', { message: error.response?.data?.detail ?? 'Login failed. Please try again.' })
    }
  }

  return (
    <div className="row justify-content-center">
      <div className="col-sm-10 col-md-6 col-lg-4">
        <h1 className="h3 mb-4">Log in</h1>

        {errors.root && <div className="alert alert-danger">{errors.root.message}</div>}

        <form onSubmit={handleSubmit(onSubmit)} noValidate>
          <div className="mb-3">
            <label htmlFor="email" className="form-label">Email</label>
            <input
              id="email" type="email" autoComplete="email"
              className={`form-control ${errors.email ? 'is-invalid' : ''}`}
              {...register('email', { required: 'Email is required' })}
            />
            <div className="invalid-feedback">{errors.email?.message}</div>
          </div>

          <div className="mb-4">
            <label htmlFor="password" className="form-label">Password</label>
            <input
              id="password" type="password" autoComplete="current-password"
              className={`form-control ${errors.password ? 'is-invalid' : ''}`}
              {...register('password', { required: 'Password is required' })}
            />
            <div className="invalid-feedback">{errors.password?.message}</div>
          </div>

          <button type="submit" className="btn btn-primary w-100" disabled={isSubmitting}>
            {isSubmitting ? 'Logging in…' : 'Log in'}
          </button>
        </form>

        <p className="text-muted text-center mt-3">
          No account yet? <Link to="/register">Register</Link>
        </p>
      </div>
    </div>
  )
}