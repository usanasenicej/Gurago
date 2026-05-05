import axios from 'axios'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
})

// Request interceptor to add auth token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor to handle token refresh
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config

    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true

      try {
        const refreshToken = localStorage.getItem('refreshToken')
        if (refreshToken) {
          const response = await axios.post(`${API_BASE_URL}/api/users/refresh`, null, {
            params: { refreshToken }
          })
          
          const { accessToken } = response.data
          localStorage.setItem('accessToken', accessToken)
          
          originalRequest.headers.Authorization = `Bearer ${accessToken}`
          return api(originalRequest)
        }
      } catch (refreshError) {
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
        window.location.href = '/login'
      }
    }

    return Promise.reject(error)
  }
)

// Auth API
export const authAPI = {
  login: (credentials) => api.post('/api/users/login', credentials),
  register: (userData) => api.post('/api/users/register', userData),
  getProfile: () => api.get('/api/users/profile'),
  forgotPassword: (email) => api.post('/api/users/forgot-password', null, { params: { email } }),
  resetPassword: (token, newPassword) => api.post('/api/users/reset-password', { token, newPassword }),
  verifyEmail: (token) => api.get('/api/users/verify', { params: { token } })
}

// Products API
export const productsAPI = {
  getProducts: (params) => api.get('/api/products', { params }),
  getProduct: (id) => api.get(`/api/products/${id}`),
  searchProducts: (search, params) => api.get('/api/products/search', { 
    params: { search, ...params } 
  }),
  getProductsByCategory: (categoryId, params) => api.get(`/api/products/category/${categoryId}`, { params }),
  getProductsByPriceRange: (minPrice, maxPrice, params) => api.get('/api/products/price-range', {
    params: { minPrice, maxPrice, ...params }
  })
}

// Categories API
export const categoriesAPI = {
  getCategories: () => api.get('/api/categories'),
  getCategory: (id) => api.get(`/api/categories/${id}`)
}

// Cart API
export const cartAPI = {
  getCart: (userId) => api.get(`/api/cart/${userId}`),
  addToCart: (userId, productId, quantity) => api.post(`/api/cart/${userId}/add`, null, {
    params: { productId, quantity }
  }),
  updateCartItem: (userId, productId, quantity) => api.put(`/api/cart/${userId}/update`, null, {
    params: { productId, quantity }
  }),
  removeFromCart: (userId, productId) => api.delete(`/api/cart/${userId}/remove`, {
    params: { productId }
  }),
  clearCart: (userId) => api.delete(`/api/cart/${userId}/clear`)
}

// Orders API
export const ordersAPI = {
  createOrder: (orderData) => api.post('/api/orders/checkout', orderData),
  getOrder: (id) => api.get(`/api/orders/${id}`),
  getOrderByNumber: (orderNumber) => api.get(`/api/orders/order-number/${orderNumber}`),
  getUserOrders: (userId, params) => api.get(`/api/orders/user/${userId}`, { params }),
  updateOrderStatus: (id, status) => api.put(`/api/orders/${id}/status`, null, {
    params: { status }
  })
}

// Payments API
export const paymentsAPI = {
  createPaymentIntent: (paymentData) => api.post('/api/payments/create-intent', paymentData),
  confirmPayment: (paymentIntentId) => api.post(`/api/payments/confirm/${paymentIntentId}`),
  cancelPayment: (paymentIntentId) => api.post(`/api/payments/cancel/${paymentIntentId}`),
  getPayment: (id) => api.get(`/api/payments/${id}`),
  getPaymentByIntent: (paymentIntentId) => api.get(`/api/payments/intent/${paymentIntentId}`),
  getOrderPayments: (orderId) => api.get(`/api/payments/order/${orderId}`),
  getUserPayments: (userId) => api.get(`/api/payments/user/${userId}`)
}

export default api
