export function buildCategoryTree(categories) {
  const byId = new Map()
  categories.forEach(category => byId.set(category.id, { ...category, children: [] }))

  const roots = []
  byId.forEach(node => {
    if (node.parentId == null) roots.push(node)
    else byId.get(node.parentId)?.children.push(node)
  })
  return roots
}

export function getCategoryPath(categories, categoryId) {
  const byId = new Map(categories.map(category => [category.id, category]))
  const path = []
  let current = byId.get(categoryId)
  while (current) {
    path.unshift(current)                  
    current = byId.get(current.parentId)   
  }
  return path
}

export function getNavigationCategories(categories, category) {
  const children = categories.filter(c => c.parentId === category.id)
  if (children.length > 0) return children
  return categories.filter(c => c.parentId === category.parentId)
}