import { useState } from 'react'
import { Link } from 'react-router'

export default function CategoryMenu({ categories }) {
  const [openId, setOpenId] = useState(null)
  const open = categories.find(category => category.id === openId)

  return (
    <nav className="category-menu" aria-label="Categories" onMouseLeave={() => setOpenId(null)}>
      <ul className="category-menu-list">
        {categories.map(category => (
          <li key={category.id} onMouseEnter={() => setOpenId(category.id)}>
            <Link
              to={`/categories/${category.id}`}
              className={`category-menu-item${category.id === openId ? ' open' : ''}`}
            >
              <i className={`bi bi-${category.icon ?? 'grid'}`} aria-hidden="true"></i>
              <span>{category.name}</span>
              {category.children.length > 0 && (
                <i className="bi bi-chevron-right category-menu-chevron" aria-hidden="true"></i>
              )}
            </Link>
          </li>
        ))}
      </ul>

      {open && open.children.length > 0 && (
        <div className="category-flyout">
          <h3 className="h6 mb-3">
            <Link to={`/categories/${open.id}`} className="text-decoration-none">{open.name}</Link>
          </h3>
          <div className="row row-cols-2 row-cols-xl-3 g-3">
            {open.children.map(child => (
              <div className="col" key={child.id}>
                <Link to={`/categories/${child.id}`} className="fw-semibold text-body text-decoration-none">
                  {child.name}
                </Link>
                {child.children.length > 0 && (
                  <ul className="list-unstyled small mt-1 mb-0">
                    {child.children.map(grandchild => (
                      <li key={grandchild.id}>
                        <Link to={`/categories/${grandchild.id}`} className="link-secondary text-decoration-none">
                          {grandchild.name}
                        </Link>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            ))}
          </div>
        </div>
      )}
    </nav>
  )
}