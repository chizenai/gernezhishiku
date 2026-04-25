import { apiClient } from './index'

export const blogApi = {
  getAllBlogs(params = {}) {
    const query = new URLSearchParams(params).toString()
    return apiClient.get(`/blogs${query ? `?${query}` : ''}`)
  },
  
  getBlogById(id) {
    return apiClient.get(`/blogs/${id}`)
  },
  
  getCategories() {
    return apiClient.get('/blogs/categories')
  },
  
  getPopularBlogs(limit = 5) {
    return apiClient.get(`/blogs/popular?limit=${limit}`)
  },
  
  likeBlog(id) {
    return apiClient.post(`/blogs/${id}/like`)
  },
  
  getMyBlogs(params = {}) {
    const query = new URLSearchParams(params).toString()
    return apiClient.get(`/blogs/admin${query ? `?${query}` : ''}`)
  },
  
  createBlog(data) {
    return apiClient.post('/blogs/admin', data)
  },
  
  updateBlog(id, data) {
    return apiClient.put(`/blogs/admin/${id}`, data)
  },
  
  deleteBlog(id) {
    return apiClient.delete(`/blogs/admin/${id}`)
  },
  
  togglePublish(id) {
    return apiClient.put(`/blogs/admin/${id}/publish`)
  }
}

export default blogApi
