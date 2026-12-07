import { formatSpecLabel, formatSpecValue } from '../../utils/specifications.js'

export default function SpecificationsTable({ specifications }) {
  const rows = Object.entries(specifications ?? {})
  if (rows.length === 0) return null

  return (
    <section className="mt-5">
      <h2 className="h5 mb-3">Specifications</h2>
      <table className="table table-sm table-striped spec-table">
        <tbody>
          {rows.map(([key, value]) => (
            <tr key={key}>
              <th scope="row" className="fw-normal text-muted">{formatSpecLabel(key)}</th>
              <td>{formatSpecValue(value)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
