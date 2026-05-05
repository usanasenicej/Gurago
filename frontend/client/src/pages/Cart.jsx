import React from 'react'
import { Link } from 'react-router-dom'
import { useCart } from '../contexts/CartContext'
import { useQuery } from 'react-query'
import { productsAPI } from '../services/api'
import { Trash2, Plus, Minus, ShoppingBag } from 'lucide-react'
import toast from 'react-hot-toast'

const Cart = () => {
  const { cartItems, updateCartItem, removeFromCart, getCartTotal, getCartItemCount } = useCart()

  const productIds = cartItems.map(item => item.productId)
  const { data: products } = useQuery(
    ['products', productIds],
    () => Promise.all(productIds.map(id => productsAPI.getProduct(id))),
    {
      enabled: productIds.length > 0,
      select: (responses) => responses.map(response => response.data)
    }
  )

  const handleQuantityChange = async (productId, newQuantity) => {
    if (newQuantity <= 0) {
      const result = await removeFromCart(productId)
      if (result.success) {
        toast.success('Item removed from cart')
      } else {
        toast.error(result.error)
      }
    } else {
      const result = await updateCartItem(productId, newQuantity)
      if (result.success) {
        toast.success('Cart updated')
      } else {
        toast.error(result.error)
      }
    }
  }

  const handleRemoveItem = async (productId) => {
    const result = await removeFromCart(productId)
    if (result.success) {
      toast.success('Item removed from cart')
    } else {
      toast.error(result.error)
    }
  }

  if (getCartItemCount() === 0) {
    return (
      <div className="container mx-auto px-4 py-8">
        <div className="text-center">
          <ShoppingBag className="h-24 w-24 text-gray-400 mx-auto mb-4" />
          <h1 className="text-2xl font-bold text-gray-900 mb-4">Your cart is empty</h1>
          <p className="text-gray-600 mb-8">Add some items to get started</p>
          <Link to="/products" className="btn btn-primary btn-lg">
            Continue Shopping
          </Link>
        </div>
      </div>
    )
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <h1 className="text-3xl font-bold text-gray-900 mb-8">Shopping Cart</h1>
      
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Cart Items */}
        <div className="lg:col-span-2">
          <div className="space-y-4">
            {cartItems.map((item) => {
              const product = products?.find(p => p.id === item.productId)
              if (!product) return null

              return (
                <div key={item.id} className="card flex items-center gap-4">
                  <div className="w-24 h-24 flex-shrink-0">
                    {product.imageUrl ? (
                      <img
                        src={product.imageUrl}
                        alt={product.name}
                        className="w-full h-full object-cover rounded-md"
                      />
                    ) : (
                      <div className="w-full h-full bg-gray-200 rounded-md flex items-center justify-center">
                        <span className="text-gray-500 text-xs">No Image</span>
                      </div>
                    )}
                  </div>
                  
                  <div className="flex-1">
                    <h3 className="font-semibold text-lg">{product.name}</h3>
                    <p className="text-gray-600 text-sm line-clamp-2">
                      {product.description}
                    </p>
                    <div className="flex items-center gap-4 mt-2">
                      <span className="text-lg font-bold text-blue-600">
                        ${product.price}
                      </span>
                      {product.stock < item.quantity && (
                        <span className="text-red-600 text-sm">
                          Only {product.stock} available
                        </span>
                      )}
                    </div>
                  </div>
                  
                  <div className="flex items-center gap-4">
                    <div className="flex items-center border rounded-md">
                      <button
                        onClick={() => handleQuantityChange(item.productId, item.quantity - 1)}
                        className="px-3 py-2 hover:bg-gray-100"
                        disabled={item.quantity <= 1}
                      >
                        <Minus className="h-4 w-4" />
                      </button>
                      <span className="px-4 py-2 border-x">{item.quantity}</span>
                      <button
                        onClick={() => handleQuantityChange(item.productId, item.quantity + 1)}
                        className="px-3 py-2 hover:bg-gray-100"
                        disabled={item.quantity >= product.stock}
                      >
                        <Plus className="h-4 w-4" />
                      </button>
                    </div>
                    
                    <button
                      onClick={() => handleRemoveItem(item.productId)}
                      className="p-2 text-red-600 hover:bg-red-50 rounded-md"
                    >
                      <Trash2 className="h-5 w-5" />
                    </button>
                  </div>
                </div>
              )
            })}
          </div>
        </div>

        {/* Order Summary */}
        <div className="lg:col-span-1">
          <div className="card sticky top-4">
            <h2 className="text-xl font-bold mb-4">Order Summary</h2>
            
            <div className="space-y-3 mb-6">
              <div className="flex justify-between">
                <span>Subtotal ({getCartItemCount()} items)</span>
                <span>${getCartTotal().toFixed(2)}</span>
              </div>
              <div className="flex justify-between">
                <span>Shipping</span>
                <span className="text-green-600">Free</span>
              </div>
              <div className="flex justify-between">
                <span>Tax</span>
                <span>$0.00</span>
              </div>
              <div className="border-t pt-3">
                <div className="flex justify-between text-lg font-bold">
                  <span>Total</span>
                  <span>${getCartTotal().toFixed(2)}</span>
                </div>
              </div>
            </div>
            
            <div className="space-y-3">
              <Link
                to="/checkout"
                className="btn btn-primary w-full btn-lg"
              >
                Proceed to Checkout
              </Link>
              <Link
                to="/products"
                className="btn btn-outline w-full"
              >
                Continue Shopping
              </Link>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}

export default Cart
