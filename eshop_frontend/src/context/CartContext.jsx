import { createContext, useContext, useEffect, useState } from 'react'
import { useAuth } from './AuthContext.jsx'
import * as cartApi from '../api/cartApi.js'

const CartContext = createContext(null)
const EMPTY_CART = { lines: [], totalAmount: 0, currency: 'EUR', count: 0 }

export function CartProvider({ children }) {
  const { user } = useAuth()
  const userId = user?.role === 'ROLE_USER' ? user.id : null

  const [state, setState] = useState({ userId: null, cart: EMPTY_CART, loadError: null })

  useEffect(() => {
    if (userId === null) return
    const controller = new AbortController()
    cartApi.getCart(controller.signal)
      .then(cart => setState({ userId, cart, loadError: null }))
      .catch(error => {
        if (!controller.signal.aborted) setState({ userId, cart: EMPTY_CART, loadError: error })
      })
    return () => controller.abort()
  }, [userId])

  const loaded = userId !== null && state.userId === userId
  const cart = loaded ? state.cart : EMPTY_CART

  async function replaceWith(request) {
    const updated = await request
    setState({ userId, cart: updated, loadError: null })
    return updated
  }

  const value = {
    cart,
    loaded,
    loadError: loaded ? state.loadError : null,
    addItem: (productId, quantity = 1) => replaceWith(cartApi.addToCart(productId, quantity)),
    updateItem: (productId, quantity) => replaceWith(cartApi.updateCartItem(productId, quantity)),
    removeItem: productId => replaceWith(cartApi.removeCartItem(productId)),
    refresh: () => replaceWith(cartApi.getCart()),   
    clear: async () => {
      await cartApi.clearCart()
      setState({ userId, cart: EMPTY_CART, loadError: null })
    },
  }

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart() {
  return useContext(CartContext)
}