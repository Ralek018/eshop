import { Link } from 'react-router'

export default function CategoryChips({ categories, activeId }) {
  if (categories.length === 0) return null

  return (
    <div className="d-flex flex-wrap gap-2 mb-4">
      {categories.map(category => {
        const isActive = category.id === activeId
        return (
          <Link
            key={category.id}
            to={`/categories/${category.id}`}
            className={`btn btn-sm rounded-pill ${isActive ? 'btn-primary' : 'btn-outline-secondary'}`}
            aria-current={isActive ? 'page' : undefined}
          >
            {category.name}
          </Link>
        )
      })}
    </div>
  )
}