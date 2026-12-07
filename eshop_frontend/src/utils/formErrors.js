export function showServerErrors(error, setError) {
  const problem = error.response?.data
  if (problem?.errors) {
    Object.entries(problem.errors).forEach(([field, message]) => setError(field, { message }))
  } else {
    setError('root', { message: problem?.detail ?? 'Something went wrong. Please try again.' })
  }
}
