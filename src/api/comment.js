import { apiClient } from './index'

export const commentApi = {
  getCommentsByBlog(blogId, params = {}) {
    const query = new URLSearchParams(params).toString()
    return apiClient.get(`/comments/blog/${blogId}${query ? `?${query}` : ''}`)
  },
  
  getReplies(commentId) {
    return apiClient.get(`/comments/${commentId}/replies`)
  },
  
  createComment(data) {
    return apiClient.post('/comments', data)
  },
  
  likeComment(id) {
    return apiClient.post(`/comments/${id}/like`)
  },
  
  deleteComment(id) {
    return apiClient.delete(`/comments/${id}`)
  },
  
  getPendingComments(params = {}) {
    const query = new URLSearchParams(params).toString()
    return apiClient.get(`/comments/admin/pending${query ? `?${query}` : ''}`)
  },
  
  approveComment(id) {
    return apiClient.put(`/comments/admin/${id}/approve`)
  }
}

export default commentApi
