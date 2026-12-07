import { Routes, Route } from 'react-router'
import Layout from './components/layout/Layout.jsx'
import AdminRoute from './components/auth/AdminRoute.jsx'
import PrivateRoute from './components/auth/PrivateRoute.jsx'
import HomePage from './pages/HomePage.jsx'
import CategoryPage from './pages/CategoryPage.jsx'
import ProductPage from './pages/ProductPage.jsx'
import CartPage from './pages/CartPage.jsx'
import CheckoutPage from './pages/CheckoutPage.jsx'
import SearchPage from './pages/SearchPage.jsx'
import LoginPage from './pages/LoginPage.jsx'
import RegisterPage from './pages/RegisterPage.jsx'
import ProfilePage from './pages/account/ProfilePage.jsx'
import OrdersPage from './pages/account/OrdersPage.jsx'
import OrderPage from './pages/account/OrderPage.jsx'
import AdminProductsPage from './pages/admin/AdminProductsPage.jsx'
import AdminProductFormPage from './pages/admin/AdminProductFormPage.jsx'
import NotFoundPage from './pages/NotFoundPage.jsx'

export default function App() {
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route index element={<HomePage />} />
        <Route path="categories/:id" element={<CategoryPage />} />
        <Route path="products/:id" element={<ProductPage />} />
        <Route path="search" element={<SearchPage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />

        <Route element={<PrivateRoute />}>
          <Route path="account" element={<ProfilePage />} />
        </Route>

        <Route element={<PrivateRoute role="ROLE_USER" />}>
          <Route path="cart" element={<CartPage />} />
          <Route path="checkout" element={<CheckoutPage />} />
          <Route path="account/orders" element={<OrdersPage />} />
          <Route path="account/orders/:id" element={<OrderPage />} />
        </Route>

        <Route path="admin" element={<AdminRoute />}>
          <Route path="products" element={<AdminProductsPage />} />
          <Route path="products/new" element={<AdminProductFormPage />} />
          <Route path="products/:id" element={<AdminProductFormPage />} />
        </Route>

        <Route path="*" element={<NotFoundPage />} />
      </Route>
    </Routes>
  )
}
