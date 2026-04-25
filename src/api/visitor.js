import { apiClient } from './index'

export const visitorApi = {
  register(data) {
    return apiClient.post('/visitors/register', data)
  },
  
  login(data) {
    return apiClient.post('/visitors/login', data)
  },
  
  logout() {
    return apiClient.post('/visitors/logout')
  },
  
  getCurrentVisitor() {
    return apiClient.get('/visitors/me')
  },
  
  updateProfile(data) {
    return apiClient.put('/visitors/me', data)
  },
  
  changePassword(oldPassword, newPassword) {
    return apiClient.put('/visitors/me/password', { oldPassword, newPassword })
  }
}

export default visitorApi
