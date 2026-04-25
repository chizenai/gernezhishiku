import { apiClient } from './index'

export const authApi = {
  register(data) {
    return apiClient.post('/auth/register', data)
  },
  
  login(data) {
    return apiClient.post('/auth/login', data).then(response => {
      if (response.token) {
        apiClient.setToken(response.token)
      }
      return response
    })
  },
  
  logout() {
    apiClient.removeToken()
  },
  
  getCurrentUser() {
    return apiClient.get('/auth/me')
  }
}

export default authApi
