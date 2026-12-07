export default function ErrorAlert({ error }) {
  const message = error?.response?.data?.detail ?? 'Something went wrong. Please try again.'
  return <div className="alert alert-danger">{message}</div>
}