import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { commentApi } from '../api/comment'

export const useCommentStore = defineStore('comment', () => {
  const comments = ref([])
  const isLoading = ref(false)
  const error = ref(null)
  const pagination = ref({
    page: 0,
    size: 10,
    totalElements: 0,
    totalPages: 0
  })
  
  const getComments = computed(() => comments.value)
  
  async function fetchCommentsByBlog(blogId, params = {}) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await commentApi.getCommentsByBlog(blogId, {
        page: pagination.value.page,
        size: pagination.value.size,
        ...params
      })
      comments.value = response.content || []
      pagination.value = {
        page: response.number || 0,
        size: response.size || 10,
        totalElements: response.totalElements || 0,
        totalPages: response.totalPages || 0
      }
    } catch (e) {
      error.value = e.message || '获取评论失败'
      console.error('Failed to fetch comments:', e)
    } finally {
      isLoading.value = false
    }
  }
  
  async function createComment(data) {
    isLoading.value = true
    error.value = null
    
    try {
      const response = await commentApi.createComment(data)
      if (data.parentId) {
        const parentComment = comments.value.find(c => c.id === data.parentId)
        if (parentComment) {
          if (!parentComment.replies) {
            parentComment.replies = []
          }
          parentComment.replies.push(response)
        }
      } else {
        comments.value.unshift(response)
      }
      return response
    } catch (e) {
      error.value = e.message || '发表评论失败'
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  async function likeComment(id) {
    try {
      await commentApi.likeComment(id)
      const comment = findCommentById(id)
      if (comment) {
        comment.likeCount++
      }
    } catch (e) {
      console.error('Failed to like comment:', e)
    }
  }
  
  async function deleteComment(id) {
    try {
      await commentApi.deleteComment(id)
      comments.value = comments.value.filter(c => c.id !== id)
      comments.value.forEach(comment => {
        if (comment.replies) {
          comment.replies = comment.replies.filter(r => r.id !== id)
        }
      })
      return true
    } catch (e) {
      error.value = e.message || '删除评论失败'
      return false
    }
  }
  
  function findCommentById(id) {
    for (const comment of comments.value) {
      if (comment.id === id) return comment
      if (comment.replies) {
        for (const reply of comment.replies) {
          if (reply.id === id) return reply
        }
      }
    }
    return null
  }
  
  function clearComments() {
    comments.value = []
  }
  
  return {
    comments,
    isLoading,
    error,
    pagination,
    getComments,
    fetchCommentsByBlog,
    createComment,
    likeComment,
    deleteComment,
    findCommentById,
    clearComments
  }
})
