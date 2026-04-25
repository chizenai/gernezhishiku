import { apiClient } from './index'

export const tagApi = {
  getAllTags() {
    return apiClient.get('/tags')
  },
  
  getTagById(id) {
    return apiClient.get(`/tags/${id}`)
  },
  
  createTag(data) {
    return apiClient.post('/tags', data)
  },
  
  updateTag(id, data) {
    return apiClient.put(`/tags/${id}`, data)
  },
  
  deleteTag(id) {
    return apiClient.delete(`/tags/${id}`)
  }
}

export default tagApi
