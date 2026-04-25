const API_BASE_URL = 'http://localhost:8080/api'

class ApiClient {
  constructor() {
    this.baseURL = API_BASE_URL
  }
  
  getToken() {
    return localStorage.getItem('token')
  }
  
  setToken(token) {
    localStorage.setItem('token', token)
  }
  
  removeToken() {
    localStorage.removeItem('token')
  }
  
  async request(endpoint, options = {}) {
    const url = `${this.baseURL}${endpoint}`
    
    const headers = {
      'Content-Type': 'application/json',
      ...options.headers
    }
    
    const token = this.getToken()
    if (token) {
      headers['Authorization'] = `Bearer ${token}`
    }
    
    const config = {
      method: options.method || 'GET',
      headers,
      credentials: 'include',
      ...options
    }
    
    if (options.body && typeof options.body !== 'string') {
      config.body = JSON.stringify(options.body)
    }
    
    try {
      const response = await fetch(url, config)
      
      if (!response.ok) {
        if (response.status === 401) {
          this.removeToken()
        }
        const errorData = await response.json().catch(() => ({}))
        throw new Error(errorData.message || `HTTP error! status: ${response.status}`)
      }
      
      return await response.json()
    } catch (error) {
      console.error('API request failed:', error)
      throw error
    }
  }
  
  get(endpoint, options = {}) {
    return this.request(endpoint, { ...options, method: 'GET' })
  }
  
  post(endpoint, body, options = {}) {
    return this.request(endpoint, { ...options, method: 'POST', body })
  }
  
  put(endpoint, body, options = {}) {
    return this.request(endpoint, { ...options, method: 'PUT', body })
  }
  
  delete(endpoint, options = {}) {
    return this.request(endpoint, { ...options, method: 'DELETE' })
  }
}

export const apiClient = new ApiClient()

export default apiClient
