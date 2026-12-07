export default function Footer() {
  return (
    <footer className="bg-light border-top py-3">
      <div className="container text-muted small">
        © {new Date().getFullYear()} E-shop
      </div>
    </footer>
  )
}