import React, { createContext, useContext, useState, useEffect } from 'react'
import { cartAPI } from '../services/api'
import { useAuth } from './AuthContext'

const CartContext = createContext()

export const useCart = () => {
  const context = useContext(CartContext)
  if (!context) {
    throw new Error('useCart must be used within a CartProvider')
  }
  return context
}

export const CartProvider = ({ children }) => {
  const [cart, setCart] = useState(null)
  const [cartItems, setCartItems] = useState([])
  const [loading, setLoading] = useState(false)
  const { user, isAuthenticated } = useAuth()

  useEffect(() => {
    if (isAuthenticated && user) {
      fetchCart()
    } else {
      setCart(null)
      setCartItems([])
    }
  }, [isAuthenticated, user])

  const fetchCart = async () => {
    if (!user) return
    
    try {
      setLoading(true)
      const response = await cartAPI.getCart(user.id)
      setCart(response.data)
      setCartItems(response.data.cartItems || [])
    } catch (error) {
      console.error('Failed to fetch cart:', error)
    } finally {
      setLoading(false)
    }
  }

  const addToCart = async (productId, quantity = 1) => {
    if (!user) return { success: false, error: 'Please login to add items to cart' }
    
    try {
      setLoading(true)
      await cartAPI.addToCart(user.id, productId, quantity)
      await fetchCart()
      return { success: true }
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Failed to add item to cart' 
      }
    } finally {
      setLoading(false)
    }
  }

  const updateCartItem = async (productId, quantity) => {
    if (!user) return { success: false, error: 'Please login to update cart' }
    
    try {
      setLoading(true)
      await cartAPI.updateCartItem(user.id, productId, quantity)
      await fetchCart()
      return { success: true }
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Failed to update cart item' 
      }
    } finally {
      setLoading(false)
    }
  }

  const removeFromCart = async (productId) => {
    if (!user) return { success: false, error: 'Please login to remove items from cart' }
    
    try {
      setLoading(true)
      await cartAPI.removeFromCart(user.id, productId)
      await fetchCart()
      return { success: true }
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Failed to remove item from cart' 
      }
    } finally {
      setLoading(false)
    }
  }

  const clearCart = async () => {
    if (!user) return { success: false, error: 'Please login to clear cart' }
    
    try {
      setLoading(true)
      await cartAPI.clearCart(user.id)
      await fetchCart()
      return { success: true }
    } catch (error) {
      return { 
        success: false, 
        error: error.response?.data?.message || 'Failed to clear cart' 
      }
    } finally {
      setLoading(false)
    }
  }

  const getCartTotal = () => {
    return cartItems.reduce((total, item) => {
      return total + (item.quantity * (item.product?.price || 0))
    }, 0)
  }

  const getCartItemCount = () => {
    return cartItems.reduce((total, item) => total + item.quantity, 0)
  }

  const value = {
    cart,
    cartItems,
    loading,
    addToCart,
    updateCartItem,
    removeFromCart,
    clearCart,
    fetchCart,
    getCartTotal,
    getCartItemCount
  }

  return (
    <CartContext.Provider value={value}>
      {children}
    </CartContext.Provider>
  )
}
